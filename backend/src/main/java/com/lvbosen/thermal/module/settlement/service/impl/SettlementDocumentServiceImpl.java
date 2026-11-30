package com.lvbosen.thermal.module.settlement.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lvbosen.thermal.common.accounting.EnergyTier;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.common.security.SecurityUtils;
import com.lvbosen.thermal.module.settlement.dto.SettlementMonthQuery;
import com.lvbosen.thermal.module.settlement.entity.BizSettlement;
import com.lvbosen.thermal.module.settlement.entity.BizSettlementDetail;
import com.lvbosen.thermal.module.settlement.enums.SettlementStatus;
import com.lvbosen.thermal.module.settlement.enums.SettlementType;
import com.lvbosen.thermal.module.settlement.mapper.BizSettlementDetailMapper;
import com.lvbosen.thermal.module.settlement.mapper.BizSettlementMapper;
import com.lvbosen.thermal.module.settlement.service.SettlementDocumentService;
import com.lvbosen.thermal.module.settlement.service.SettlementService;
import com.lvbosen.thermal.module.settlement.support.SettlementConstants;
import com.lvbosen.thermal.module.settlement.support.SettlementDocumentLookup;
import com.lvbosen.thermal.module.settlement.support.SettlementSnapshotCodec;
import com.lvbosen.thermal.module.settlement.vo.SettlementBoilerTierVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementBoilerVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementDocumentVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementHeatPumpTierVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementHeatPumpVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementListItemVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementPipeVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementPreviewVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementSummaryVO;
import com.lvbosen.thermal.module.system.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 正式结算单生成与历史回查。
 *
 * <p>生成复用对账试算的取数与三系统公式，成功后把整份版面写入快照并落三行系统明细。
 * 同月幂等由唯一键 {@code (settlement_type, period_month)} 兜底：先查已有单据，并发冲突时
 * 捕获重复键后回查返回，不产生第二张单据。金额只在生成时写入，发送邮件仅更新状态与发送
 * 时间，因此后续改数或参数调整不会覆盖历史单据。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SettlementDocumentServiceImpl implements SettlementDocumentService {

    private static final String LOG_MODULE = "账单结算";

    private static final String ACTION_GENERATE = "生成正式结算单";

    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");

    private static final DateTimeFormatter MONTH_NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMM");

    private static final DateTimeFormatter PERIOD_FORMAT = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    private static final String TOTAL_TIER = EnergyTier.TOTAL.name();

    private final BizSettlementMapper settlementMapper;

    private final BizSettlementDetailMapper settlementDetailMapper;

    private final SettlementService settlementService;

    private final SettlementSnapshotCodec snapshotCodec;

    private final SettlementDocumentLookup documentLookup;

    private final OperationLogService operationLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SettlementDocumentVO generate(String month) {
        YearMonth yearMonth = parseMonth(month);
        if (yearMonth.isAfter(YearMonth.now(SettlementConstants.ZONE))) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "不能生成未来月份的结算单");
        }

        BizSettlement existing = documentLookup.findByMonth(yearMonth.toString());
        if (existing != null) {
            operationLogService.recordSuccess(LOG_MODULE, ACTION_GENERATE,
                    "月份=" + yearMonth + ", 命中已有单据=" + existing.getSettlementNo()
                            + ", 未重复生成");
            log.info("结算单已存在，返回已有单据：month={}, no={}",
                    yearMonth, existing.getSettlementNo());
            return snapshotCodec.toDocument(existing);
        }

        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();
        SettlementPreviewVO sheet;
        try {
            sheet = settlementService.preview(start, end);
        } catch (BusinessException ex) {
            operationLogService.recordFailure(LOG_MODULE, ACTION_GENERATE,
                    "月份=" + yearMonth, ex.getMessage());
            throw ex;
        }
        sheet.setSettlementType(SettlementType.MONTH.name());
        sheet.setSettlementNo("NO." + yearMonth.format(MONTH_NO_FORMAT));
        sheet.setPeriodLabel(start.format(PERIOD_FORMAT) + "-" + end.format(PERIOD_FORMAT));

        BizSettlement entity = buildEntity(yearMonth, sheet);
        try {
            settlementMapper.insert(entity);
        } catch (DuplicateKeyException ex) {
            // 并发提交时唯一键先命中：用独立事务回查已提交单据，避免读视图看不到对方写入。
            BizSettlement concurrent = documentLookup.findCommittedByMonth(yearMonth.toString());
            if (concurrent == null) {
                throw new BusinessException(ErrorCode.BUSINESS_ERROR, "结算单生成冲突，请稍后重试");
            }
            operationLogService.recordSuccess(LOG_MODULE, ACTION_GENERATE,
                    "月份=" + yearMonth + ", 并发命中已有单据=" + concurrent.getSettlementNo()
                            + ", 未重复生成");
            log.warn("结算单并发生成命中唯一键，返回已落库单据：month={}", yearMonth);
            return snapshotCodec.toDocument(concurrent);
        }
        insertDetails(entity.getId(), sheet);
        operationLogService.recordSuccess(LOG_MODULE, ACTION_GENERATE,
                "月份=" + yearMonth + ", 单据编号=" + sheet.getSettlementNo()
                        + ", 总收益=" + sheet.getSummary().getTotalIncome());
        log.info("正式结算单生成完成：month={}, id={}, no={}",
                yearMonth, entity.getId(), sheet.getSettlementNo());
        return snapshotCodec.toDocument(entity);
    }

    @Override
    public PageResult<SettlementListItemVO> list(SettlementMonthQuery query) {
        String month = null;
        if (query.getMonth() != null && !query.getMonth().isBlank()) {
            month = parseMonth(query.getMonth()).toString();
        }
        Page<BizSettlement> page = settlementMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()),
                Wrappers.<BizSettlement>lambdaQuery()
                        .eq(BizSettlement::getSettlementType, SettlementType.MONTH.name())
                        .eq(month != null, BizSettlement::getPeriodMonth, month)
                        .orderByDesc(BizSettlement::getPeriodMonth)
                        .orderByDesc(BizSettlement::getId));
        return PageResult.of(page.convert(this::toListItem));
    }

    @Override
    public SettlementDocumentVO detail(Long id) {
        BizSettlement entity = settlementMapper.selectById(id);
        if (entity == null || !SettlementType.MONTH.name().equals(entity.getSettlementType())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "结算单不存在或已删除");
        }
        return snapshotCodec.toDocument(entity);
    }

    private BizSettlement buildEntity(YearMonth yearMonth, SettlementPreviewVO sheet) {
        SettlementSummaryVO summary = sheet.getSummary();
        BizSettlement entity = new BizSettlement();
        entity.setSettlementNo(sheet.getSettlementNo());
        entity.setSettlementType(SettlementType.MONTH.name());
        entity.setPeriodMonth(yearMonth.toString());
        entity.setPeriodStart(sheet.getPeriodStart());
        entity.setPeriodEnd(sheet.getPeriodEnd());
        entity.setProjectName(sheet.getProjectName());
        entity.setTotalIncome(amount(summary.getTotalIncome()));
        entity.setOwnerShare(amount(summary.getOwnerShare()));
        entity.setInvestorShare(amount(summary.getInvestorShare()));
        entity.setTotalSavingTce(amount(summary.getTotalSavingTce()));
        entity.setTotalReductionTco2(amount(summary.getTotalReductionTco2()));
        entity.setStatus(SettlementStatus.OFFICIAL.name());
        entity.setSnapshotJson(snapshotCodec.write(sheet));
        entity.setGeneratedBy(SecurityUtils.getUserId());
        entity.setGeneratedTime(LocalDateTime.now());
        entity.setRemark("按月生成，金额与明细已固化");
        return entity;
    }

    private void insertDetails(Long settlementId, SettlementPreviewVO sheet) {
        settlementDetailMapper.insert(buildHeatPumpDetail(settlementId, sheet.getHeatPump()));
        settlementDetailMapper.insert(buildBoilerDetail(settlementId, sheet.getBoiler()));
        settlementDetailMapper.insert(buildPipeDetail(settlementId, sheet.getPipe()));
    }

    private BizSettlementDetail buildHeatPumpDetail(Long settlementId, SettlementHeatPumpVO heatPump) {
        BizSettlementDetail detail = baseDetail(settlementId, "HEAT_PUMP", heatPump.getAreaScope(), 1);
        detail.setHeatSupplyGj(amount(heatPump.getHeatSupplyGj()));
        Map<String, SettlementHeatPumpTierVO> rows = heatPump.getRows().stream()
                .collect(Collectors.toMap(SettlementHeatPumpTierVO::getTier,
                        Function.identity(), (left, right) -> left));
        detail.setSharpEnergy(tierValue(rows, EnergyTier.SHARP, SettlementHeatPumpTierVO::getHeatPumpEnergy));
        detail.setPeakEnergy(tierValue(rows, EnergyTier.PEAK, SettlementHeatPumpTierVO::getHeatPumpEnergy));
        detail.setFlatEnergy(tierValue(rows, EnergyTier.FLAT, SettlementHeatPumpTierVO::getHeatPumpEnergy));
        detail.setValleyEnergy(tierValue(rows, EnergyTier.VALLEY, SettlementHeatPumpTierVO::getHeatPumpEnergy));
        detail.setDeepValleyEnergy(tierValue(rows, EnergyTier.DEEP_VALLEY, SettlementHeatPumpTierVO::getHeatPumpEnergy));
        detail.setSharpFee(tierValue(rows, EnergyTier.SHARP, SettlementHeatPumpTierVO::getFee));
        detail.setPeakFee(tierValue(rows, EnergyTier.PEAK, SettlementHeatPumpTierVO::getFee));
        detail.setFlatFee(tierValue(rows, EnergyTier.FLAT, SettlementHeatPumpTierVO::getFee));
        detail.setValleyFee(tierValue(rows, EnergyTier.VALLEY, SettlementHeatPumpTierVO::getFee));
        detail.setDeepValleyFee(tierValue(rows, EnergyTier.DEEP_VALLEY, SettlementHeatPumpTierVO::getFee));
        detail.setPumpEnergy(amount(total(rows, SettlementHeatPumpTierVO::getPumpEnergy)));
        detail.setPumpFee(amount(heatPump.getPumpFee()));
        detail.setElectricityFee(amount(total(rows, SettlementHeatPumpTierVO::getFee)));
        detail.setSavingIncome(amount(heatPump.getSavingIncome()));
        detail.setFormulaDesc(heatPump.getFormulaDesc());
        detail.setDetailJson(snapshotCodec.write(heatPump));
        return detail;
    }

    private BizSettlementDetail buildBoilerDetail(Long settlementId, SettlementBoilerVO boiler) {
        BizSettlementDetail detail = baseDetail(settlementId, "BOILER", boiler.getAreaScope(), 2);
        detail.setSteamOutputT(amount(boiler.getSteamOutputT()));
        Map<String, SettlementBoilerTierVO> rows = boiler.getRows().stream()
                .collect(Collectors.toMap(SettlementBoilerTierVO::getTier,
                        Function.identity(), (left, right) -> left));
        detail.setSharpEnergy(tierValue(rows, EnergyTier.SHARP, SettlementBoilerTierVO::getEnergy));
        detail.setPeakEnergy(tierValue(rows, EnergyTier.PEAK, SettlementBoilerTierVO::getEnergy));
        detail.setFlatEnergy(tierValue(rows, EnergyTier.FLAT, SettlementBoilerTierVO::getEnergy));
        detail.setValleyEnergy(tierValue(rows, EnergyTier.VALLEY, SettlementBoilerTierVO::getEnergy));
        detail.setDeepValleyEnergy(tierValue(rows, EnergyTier.DEEP_VALLEY, SettlementBoilerTierVO::getEnergy));
        detail.setSharpFee(tierValue(rows, EnergyTier.SHARP, SettlementBoilerTierVO::getFee));
        detail.setPeakFee(tierValue(rows, EnergyTier.PEAK, SettlementBoilerTierVO::getFee));
        detail.setFlatFee(tierValue(rows, EnergyTier.FLAT, SettlementBoilerTierVO::getFee));
        detail.setValleyFee(tierValue(rows, EnergyTier.VALLEY, SettlementBoilerTierVO::getFee));
        detail.setDeepValleyFee(tierValue(rows, EnergyTier.DEEP_VALLEY, SettlementBoilerTierVO::getFee));
        detail.setElectricityFee(amount(total(rows, SettlementBoilerTierVO::getFee)));
        detail.setSavingIncome(amount(boiler.getSavingIncome()));
        detail.setFormulaDesc(boiler.getFormulaDesc());
        detail.setCoefficientDesc(boiler.getCoefficientDesc());
        detail.setDetailJson(snapshotCodec.write(boiler));
        return detail;
    }

    private BizSettlementDetail buildPipeDetail(Long settlementId, SettlementPipeVO pipe) {
        BizSettlementDetail detail = baseDetail(settlementId, "PIPE", pipe.getAreaScope(), 3);
        detail.setSteamOutputT(amount(pipe.getProducedSteamT()));
        detail.setSavingIncome(amount(pipe.getSavingIncome()));
        detail.setFormulaDesc(pipe.getFormulaDesc());
        detail.setCoefficientDesc("使用蒸汽量 " + plain(pipe.getUsedSteamT())
                + " t；改造前损耗 " + percent(pipe.getLossBefore())
                + "；改造后损耗 " + percent(pipe.getLossAfter())
                + "；蒸汽单价 " + plain(pipe.getSteamPrice()) + " 元/t");
        detail.setDetailJson(snapshotCodec.write(pipe));
        return detail;
    }

    private BizSettlementDetail baseDetail(Long settlementId, String systemType,
                                           String areaScope, int sortNo) {
        BizSettlementDetail detail = new BizSettlementDetail();
        detail.setSettlementId(settlementId);
        detail.setSystemType(systemType);
        detail.setAreaScope(areaScope);
        detail.setSortNo(sortNo);
        return detail;
    }

    private SettlementListItemVO toListItem(BizSettlement entity) {
        SettlementListItemVO vo = new SettlementListItemVO();
        vo.setId(entity.getId());
        vo.setSettlementNo(entity.getSettlementNo());
        vo.setPeriodMonth(entity.getPeriodMonth());
        vo.setPeriodStart(entity.getPeriodStart());
        vo.setPeriodEnd(entity.getPeriodEnd());
        vo.setProjectName(entity.getProjectName());
        vo.setTotalIncome(entity.getTotalIncome());
        vo.setOwnerShare(entity.getOwnerShare());
        vo.setInvestorShare(entity.getInvestorShare());
        vo.setTotalSavingTce(entity.getTotalSavingTce());
        vo.setTotalReductionTco2(entity.getTotalReductionTco2());
        vo.setStatus(entity.getStatus());
        vo.setStatusLabel(SettlementStatus.labelOf(entity.getStatus()));
        vo.setGeneratedTime(entity.getGeneratedTime());
        vo.setEmailSentTime(entity.getEmailSentTime());
        vo.setRemark(entity.getRemark());
        return vo;
    }

    private static YearMonth parseMonth(String month) {
        if (month == null || month.isBlank()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "请选择结算月份");
        }
        try {
            return YearMonth.parse(month.trim(), MONTH_FORMAT);
        } catch (DateTimeParseException ex) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "月份格式应为 yyyy-MM");
        }
    }

    private static BigDecimal amount(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private static <T> BigDecimal total(Map<String, T> rows, Function<T, BigDecimal> getter) {
        T row = rows.get(TOTAL_TIER);
        return row == null ? BigDecimal.ZERO : amount(getter.apply(row));
    }

    private static <T> BigDecimal tierValue(Map<String, T> rows, EnergyTier tier,
                                            Function<T, BigDecimal> getter) {
        T row = rows.get(tier.name());
        return row == null ? BigDecimal.ZERO : amount(getter.apply(row));
    }

    private static String plain(BigDecimal value) {
        return amount(value).toPlainString();
    }

    private static String percent(BigDecimal ratio) {
        return amount(ratio).movePointRight(2).stripTrailingZeros().toPlainString() + "%";
    }
}
