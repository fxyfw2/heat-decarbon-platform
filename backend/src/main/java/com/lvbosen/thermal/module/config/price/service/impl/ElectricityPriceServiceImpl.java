package com.lvbosen.thermal.module.config.price.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.module.config.price.converter.ElectricityPriceConverter;
import com.lvbosen.thermal.module.config.price.dto.ElectricityPriceSaveRequest;
import com.lvbosen.thermal.module.config.price.entity.CfgElectricityPrice;
import com.lvbosen.thermal.module.config.price.mapper.CfgElectricityPriceMapper;
import com.lvbosen.thermal.module.config.price.service.ElectricityPriceService;
import com.lvbosen.thermal.module.config.price.vo.ElectricityPriceVO;
import com.lvbosen.thermal.module.system.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * 分时电价档案服务实现。
 * <p>同一月份允许多个版本，以生效日期区分；计算侧取生效日期不晚于当日的最近一版。</p>
 */
@Service
@RequiredArgsConstructor
public class ElectricityPriceServiceImpl implements ElectricityPriceService {

    private static final String LOG_MODULE = "电价配置";
    private static final String ACTION_CREATE = "新增";
    private static final String ACTION_UPDATE = "编辑";
    private static final String ACTION_DELETE = "删除";

    private final CfgElectricityPriceMapper electricityPriceMapper;
    private final ElectricityPriceConverter electricityPriceConverter;
    private final OperationLogService operationLogService;

    @Override
    public PageResult<ElectricityPriceVO> pageByMonth(String month, long pageNum, long pageSize) {
        Page<CfgElectricityPrice> page = new Page<>(pageNum, pageSize);
        Page<CfgElectricityPrice> result = electricityPriceMapper.selectPage(page,
                Wrappers.<CfgElectricityPrice>lambdaQuery()
                        .eq(CfgElectricityPrice::getPriceMonth, month)
                        .orderByDesc(CfgElectricityPrice::getEffectiveDate)
                        .orderByDesc(CfgElectricityPrice::getUpdateTime)
                        .orderByDesc(CfgElectricityPrice::getId));
        return PageResult.of(result.convert(electricityPriceConverter::toVO));
    }

    @Override
    public ElectricityPriceVO findEffective(LocalDate date) {
        CfgElectricityPrice entity = electricityPriceMapper.selectOne(
                Wrappers.<CfgElectricityPrice>lambdaQuery()
                        .eq(CfgElectricityPrice::getPriceMonth, YearMonth.from(date).toString())
                        .eq(CfgElectricityPrice::getStatus, 1)
                        .le(CfgElectricityPrice::getEffectiveDate, date)
                        .orderByDesc(CfgElectricityPrice::getEffectiveDate)
                        .last("LIMIT 1"));
        return entity == null ? null : electricityPriceConverter.toVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ElectricityPriceVO create(ElectricityPriceSaveRequest request) {
        YearMonth month = YearMonth.parse(request.getPriceMonth());
        assertEffectiveDateInMonth(month, request.getEffectiveDate());
        assertEffectiveDateAvailable(month, request.getEffectiveDate());

        CfgElectricityPrice entity = new CfgElectricityPrice();
        applyPrices(entity, request);
        entity.setPriceMonth(request.getPriceMonth());
        entity.setEffectiveDate(request.getEffectiveDate());
        entity.setStatus(1);
        try {
            electricityPriceMapper.insert(entity);
        } catch (DuplicateKeyException ex) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "该生效日期已存在电价方案，请调整生效日期");
        }

        operationLogService.recordSuccess(LOG_MODULE, ACTION_CREATE, describe(request));
        return electricityPriceConverter.toVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ElectricityPriceVO update(Long id, ElectricityPriceSaveRequest request) {
        CfgElectricityPrice entity = requireExisting(id);
        if (!entity.getPriceMonth().equals(request.getPriceMonth())
                || !entity.getEffectiveDate().equals(request.getEffectiveDate())) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "所属月份与生效日期不可修改");
        }
        assertNotReferenced(entity.getPriceMonth(), "该月份电价已被结算或调度数据引用，无法修改");

        applyPrices(entity, request);
        electricityPriceMapper.updateById(entity);

        operationLogService.recordSuccess(LOG_MODULE, ACTION_UPDATE, describe(request));
        return electricityPriceConverter.toVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        CfgElectricityPrice entity = requireExisting(id);
        assertNotReferenced(entity.getPriceMonth(), "该月份电价已被结算或调度数据引用，无法删除");

        electricityPriceMapper.physicalDeleteById(id);
        operationLogService.recordSuccess(LOG_MODULE, ACTION_DELETE, describe(entity));
    }

    private CfgElectricityPrice requireExisting(Long id) {
        CfgElectricityPrice entity = electricityPriceMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "电价方案不存在或已删除");
        }
        return entity;
    }

    private void assertEffectiveDateInMonth(YearMonth month, LocalDate effectiveDate) {
        if (effectiveDate == null || !YearMonth.from(effectiveDate).equals(month)) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "生效日期应落在所属月份内");
        }
    }

    private void assertEffectiveDateAvailable(YearMonth month, LocalDate effectiveDate) {
        long existing = electricityPriceMapper.selectCount(
                Wrappers.<CfgElectricityPrice>lambdaQuery()
                        .eq(CfgElectricityPrice::getPriceMonth, month.toString())
                        .eq(CfgElectricityPrice::getEffectiveDate, effectiveDate));
        if (existing > 0) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "该生效日期已存在电价方案，请调整生效日期");
        }
    }

    private void assertNotReferenced(String month, String message) {
        YearMonth yearMonth = YearMonth.parse(month);
        int settlementReferences = electricityPriceMapper.countSettlementReferences(
                month, yearMonth.atDay(1), yearMonth.atEndOfMonth());
        int dispatchReferences = electricityPriceMapper.countDispatchReferences(
                yearMonth.atDay(1), yearMonth.plusMonths(1).atDay(1));
        if (settlementReferences > 0 || dispatchReferences > 0) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, message);
        }
    }

    private void applyPrices(CfgElectricityPrice entity, ElectricityPriceSaveRequest request) {
        entity.setSharpPrice(request.getSharpPrice());
        entity.setPeakPrice(request.getPeakPrice());
        entity.setFlatPrice(request.getFlatPrice());
        entity.setValleyPrice(request.getValleyPrice());
        entity.setDeepValleyPrice(request.getDeepValleyPrice());
    }

    private String describe(ElectricityPriceSaveRequest request) {
        return "月份=" + request.getPriceMonth()
                + ", 生效日期=" + request.getEffectiveDate()
                + ", 尖=" + request.getSharpPrice()
                + ", 峰=" + request.getPeakPrice()
                + ", 平=" + request.getFlatPrice()
                + ", 谷=" + request.getValleyPrice()
                + ", 深谷=" + request.getDeepValleyPrice();
    }

    private String describe(CfgElectricityPrice entity) {
        return "id=" + entity.getId()
                + ", 月份=" + entity.getPriceMonth()
                + ", 生效日期=" + entity.getEffectiveDate()
                + ", 尖=" + entity.getSharpPrice()
                + ", 峰=" + entity.getPeakPrice()
                + ", 平=" + entity.getFlatPrice()
                + ", 谷=" + entity.getValleyPrice()
                + ", 深谷=" + entity.getDeepValleyPrice();
    }
}
