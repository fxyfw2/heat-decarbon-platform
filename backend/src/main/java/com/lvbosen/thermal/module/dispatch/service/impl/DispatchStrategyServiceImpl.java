package com.lvbosen.thermal.module.dispatch.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.common.security.SecurityUtils;
import com.lvbosen.thermal.module.config.boiler.service.BoilerPeriodService;
import com.lvbosen.thermal.module.config.boiler.vo.BoilerPeriodVO;
import com.lvbosen.thermal.module.config.price.service.ElectricityPriceService;
import com.lvbosen.thermal.module.config.price.vo.ElectricityPriceVO;
import com.lvbosen.thermal.module.dispatch.dto.StrategyIssueRequest;
import com.lvbosen.thermal.module.dispatch.dto.StrategyIssueRow;
import com.lvbosen.thermal.module.dispatch.entity.BizDispatchStrategy;
import com.lvbosen.thermal.module.dispatch.entity.BizLoadForecast;
import com.lvbosen.thermal.module.dispatch.entity.BizStrategyIssue;
import com.lvbosen.thermal.module.dispatch.enums.DispatchStrategyStatus;
import com.lvbosen.thermal.module.dispatch.enums.StrategyIssueResult;
import com.lvbosen.thermal.module.dispatch.enums.StrategyIssueType;
import com.lvbosen.thermal.module.dispatch.mapper.BizDispatchStrategyMapper;
import com.lvbosen.thermal.module.dispatch.mapper.BizLoadForecastMapper;
import com.lvbosen.thermal.module.dispatch.mapper.BizStrategyIssueMapper;
import com.lvbosen.thermal.module.dispatch.mapper.DispatchMapper;
import com.lvbosen.thermal.module.dispatch.service.DispatchStrategyService;
import com.lvbosen.thermal.module.dispatch.support.DispatchConstants;
import com.lvbosen.thermal.module.dispatch.support.DispatchParamReader;
import com.lvbosen.thermal.module.dispatch.support.StrategyGenerator;
import com.lvbosen.thermal.module.dispatch.support.StrategyGenerator.DeviceCapacity;
import com.lvbosen.thermal.module.dispatch.support.StrategyGenerator.StrategyPlan;
import com.lvbosen.thermal.module.dispatch.vo.DispatchStrategyListVO;
import com.lvbosen.thermal.module.dispatch.vo.DispatchStrategyVO;
import com.lvbosen.thermal.module.dispatch.vo.StrategyIssueBatchVO;
import com.lvbosen.thermal.module.dispatch.vo.StrategyIssueResultVO;
import com.lvbosen.thermal.module.dispatch.vo.StrategyIssueVO;
import com.lvbosen.thermal.module.system.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 调度策略实现：规则生成、状态流转与下发留痕。
 *
 * <p>生成逻辑集中在 {@link StrategyGenerator}，本类只负责取数、落库、状态更新与展示转换。
 * 下发按“条件更新命中才写入记录”的顺序执行：先 {@code PENDING → ISSUED}，命中 1 行才插入
 * {@code biz_strategy_issue}，因此重复点击、并发请求与前端重试都不会产生重复执行记录。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DispatchStrategyServiceImpl implements DispatchStrategyService {

    private static final String LOG_MODULE = "优化调度";
    private static final String ACTION_ISSUE = "策略下发";
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final int REQUEST_ID_MAX_LENGTH = 64;

    private final BizDispatchStrategyMapper strategyMapper;

    private final BizStrategyIssueMapper issueMapper;

    private final BizLoadForecastMapper forecastMapper;

    private final DispatchMapper dispatchMapper;

    private final ElectricityPriceService electricityPriceService;

    private final BoilerPeriodService boilerPeriodService;

    private final DispatchParamReader dispatchParamReader;

    private final OperationLogService operationLogService;

    // 查询带“无策略时补生成”的写副作用，因此不能标 readOnly；generate 为自调用，
    // 其 @Transactional 不生效，事务边界由本方法提供。
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DispatchStrategyListVO list(LocalDate date) {
        LocalDate targetDate = date == null ? LocalDate.now(DispatchConstants.ZONE) : date;
        List<BizDispatchStrategy> strategies = selectByDate(targetDate);
        List<BizLoadForecast> forecast = forecastMapper.selectByDateAndSource(
                targetDate, DispatchConstants.SOURCE_MODEL);
        if (strategies.isEmpty() && !forecast.isEmpty()) {
            generate(targetDate);
            strategies = selectByDate(targetDate);
        }
        return toListVO(targetDate, !forecast.isEmpty(), strategies);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int generate(LocalDate date) {
        if (date == null) {
            return 0;
        }
        // 唯一键不含 deleted（ADR-0007），本表不做逻辑删除；已有同日策略即跳过生成。
        long existing = strategyMapper.selectCount(
                Wrappers.<BizDispatchStrategy>lambdaQuery().eq(BizDispatchStrategy::getStrategyDate, date));
        if (existing > 0) {
            return 0;
        }
        List<BizLoadForecast> forecast = forecastMapper.selectByDateAndSource(
                date, DispatchConstants.SOURCE_MODEL);
        if (forecast.isEmpty()) {
            log.warn("调度策略生成跳过：{} 无负荷预测", date);
            return 0;
        }
        ElectricityPriceVO price = electricityPriceService.findEffective(date);
        if (price == null) {
            log.warn("调度策略生成跳过：{} 无生效电价", date);
            return 0;
        }

        Map<String, BigDecimal> params = dispatchParamReader.loadAll();
        DeviceCapacity capacity = loadDeviceCapacity();
        List<StrategyPlan> plans = StrategyGenerator.generate(
                forecast, price, params, boilerPeriodService.listEffective(), capacity);
        if (plans.isEmpty()) {
            log.warn("调度策略生成结果为空：date={}", date);
            return 0;
        }

        int inserted = 0;
        int sortNo = 1;
        for (StrategyPlan plan : plans) {
            BizDispatchStrategy entity = new BizDispatchStrategy();
            entity.setStrategyDate(date);
            entity.setPeriodStart(plan.start());
            entity.setPeriodEnd(plan.end());
            entity.setStrategyType(plan.type().getCode());
            entity.setStrategyName(plan.type().getLabel());
            entity.setDeviceTags(plan.deviceTags());
            entity.setExpectedBenefit(plan.benefit());
            entity.setStatus(DispatchStrategyStatus.PENDING.name());
            entity.setSortNo(sortNo++);
            entity.setRemark(plan.remark());
            try {
                strategyMapper.insert(entity);
                inserted++;
            } catch (DuplicateKeyException ex) {
                log.warn("调度策略已存在，跳过重复写入：date={}, type={}, period={}-{}",
                        date, plan.type().getCode(), plan.start(), plan.end());
            }
        }
        log.info("调度策略生成完成：date={}, plans={}, inserted={}", date, plans.size(), inserted);
        return inserted;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StrategyIssueResultVO issue(Long strategyId, StrategyIssueRequest request) {
        BizDispatchStrategy strategy = strategyMapper.selectById(strategyId);
        if (strategy == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "策略不存在或已删除");
        }
        Long userId = SecurityUtils.getUserId();
        int updated = strategyMapper.markIssued(strategyId, userId);
        if (updated == 0) {
            return repeatedIssue(strategyId, strategy);
        }

        String requestId = resolveRequestId(request);
        long duplicatedRequest = issueMapper.selectCount(Wrappers.<BizStrategyIssue>lambdaQuery()
                .eq(BizStrategyIssue::getRequestId, requestId));
        if (duplicatedRequest > 0) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "请求号重复，请刷新后重试");
        }

        BizStrategyIssue record = newRecord(strategyId, StrategyIssueType.SINGLE, userId, requestId);
        issueMapper.insert(record);
        operationLogService.recordSuccess(LOG_MODULE, ACTION_ISSUE,
                "单条下发：策略=" + strategy.getStrategyName()
                        + ", 时段=" + periodLabel(strategy)
                        + ", 结果=" + StrategyIssueResult.SUCCESS.getLabel());

        StrategyIssueRow row = issueMapper.selectLatestRowByStrategyId(strategyId);
        return toResult(strategy, row, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StrategyIssueBatchVO issueAll(LocalDate date, StrategyIssueRequest request) {
        LocalDate targetDate = date == null ? LocalDate.now(DispatchConstants.ZONE) : date;
        List<BizDispatchStrategy> strategies = selectByDate(targetDate);
        List<BizDispatchStrategy> pending = strategies.stream()
                .filter(item -> DispatchStrategyStatus.PENDING.name().equals(item.getStatus()))
                .toList();

        StrategyIssueBatchVO batch = new StrategyIssueBatchVO();
        batch.setTotal(strategies.size());
        batch.setIssuedCount(0);
        batch.setSkippedCount(strategies.size());
        batch.setRecords(new ArrayList<>());
        if (pending.isEmpty()) {
            batch.setMessage(strategies.isEmpty() ? "当日暂无调度策略" : "没有待下发的策略");
            return batch;
        }

        // 整批在同一事务内执行：派生请求号含策略 ID，markIssued 又串行化并发批次，
        // 正常不会触发 request_id 唯一键冲突；不为单条失败做半成功兜底。
        String baseRequestId = resolveRequestId(request);
        Long userId = SecurityUtils.getUserId();
        List<StrategyIssueResultVO> records = new ArrayList<>(pending.size());
        int issued = 0;
        for (BizDispatchStrategy strategy : pending) {
            if (strategyMapper.markIssued(strategy.getId(), userId) == 0) {
                continue;
            }
            BizStrategyIssue record = newRecord(strategy.getId(), StrategyIssueType.ALL, userId,
                    deriveRequestId(baseRequestId, strategy.getId()));
            issueMapper.insert(record);
            records.add(toResult(strategy, issueMapper.selectLatestRowByStrategyId(strategy.getId()), false));
            issued++;
        }

        batch.setIssuedCount(issued);
        batch.setSkippedCount(strategies.size() - issued);
        batch.setRecords(records);
        batch.setMessage(issued == 0
                ? "没有待下发的策略（可能已被其他操作人下发）"
                : "已下发 " + issued + " 条策略"
                + (batch.getSkippedCount() > 0 ? "，跳过 " + batch.getSkippedCount() + " 条" : ""));
        if (issued > 0) {
            operationLogService.recordSuccess(LOG_MODULE, ACTION_ISSUE,
                    "一键全部下发：共" + strategies.size() + "条，已下发" + issued
                            + "条，跳过" + batch.getSkippedCount() + "条");
        }
        return batch;
    }

    /**
     * 重复下发：返回该策略最近一条执行记录，不新增行；无记录时说明状态不可下发。
     */
    private StrategyIssueResultVO repeatedIssue(Long strategyId, BizDispatchStrategy strategy) {
        BizDispatchStrategy current = strategyMapper.selectById(strategyId);
        BizDispatchStrategy effective = current == null ? strategy : current;
        StrategyIssueRow latest = issueMapper.selectLatestRowByStrategyId(strategyId);
        if (latest != null) {
            log.info("策略已下发，返回已有记录：strategyId={}, issueId={}", strategyId, latest.getId());
            return toResult(effective, latest, true);
        }
        DispatchStrategyStatus status = DispatchStrategyStatus.of(effective.getStatus());
        if (status == DispatchStrategyStatus.PENDING) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                    "策略正在被其他操作人下发，请刷新后重试");
        }
        throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                "策略当前状态为“" + status.getLabel() + "”，不可下发");
    }

    private BizStrategyIssue newRecord(Long strategyId, StrategyIssueType issueType, Long userId,
                                       String requestId) {
        BizStrategyIssue record = new BizStrategyIssue();
        record.setStrategyId(strategyId);
        record.setIssueType(issueType.name());
        record.setIssueBy(userId);
        record.setIssueTime(LocalDateTime.now(DispatchConstants.ZONE));
        record.setResult(StrategyIssueResult.SUCCESS.name());
        record.setMessage("已下发至控制系统，等待执行回执");
        record.setRequestId(requestId);
        return record;
    }

    private DeviceCapacity loadDeviceCapacity() {
        return new DeviceCapacity(
                positiveOrDefault(dispatchMapper.selectMaxRatedCapacityByType(DispatchConstants.TYPE_HEAT_PUMP),
                        DispatchConstants.DEFAULT_HEAT_PUMP_CAPACITY_KW),
                positiveOrDefault(dispatchMapper.selectMaxRatedPowerByType(DispatchConstants.TYPE_WASTE_HEAT),
                        DispatchConstants.DEFAULT_WASTE_HEAT_CAPACITY_KW),
                positiveOrDefault(dispatchMapper.selectRatedPowerByDeviceCode(DispatchConstants.DEVICE_BOILER_AUX),
                        DispatchConstants.DEFAULT_BOILER_AUX_POWER_KW),
                positiveOrDefault(dispatchMapper.selectMaxRatedCapacityByType(DispatchConstants.TYPE_BOILER),
                        DispatchConstants.DEFAULT_BOILER_CAPACITY_TPH));
    }

    private BigDecimal positiveOrDefault(BigDecimal value, String fallback) {
        return value == null || value.signum() <= 0 ? new BigDecimal(fallback) : value;
    }

    private List<BizDispatchStrategy> selectByDate(LocalDate date) {
        return strategyMapper.selectList(Wrappers.<BizDispatchStrategy>lambdaQuery()
                .eq(BizDispatchStrategy::getStrategyDate, date)
                .orderByAsc(BizDispatchStrategy::getSortNo)
                .orderByAsc(BizDispatchStrategy::getId));
    }

    private DispatchStrategyListVO toListVO(LocalDate date, boolean hasForecast,
                                            List<BizDispatchStrategy> strategies) {
        Map<Long, StrategyIssueRow> latestIssues = new HashMap<>();
        if (!strategies.isEmpty()) {
            for (StrategyIssueRow row : issueMapper.selectRowsByStrategyDate(date)) {
                latestIssues.putIfAbsent(row.getStrategyId(), row);
            }
        }

        List<DispatchStrategyVO> cards = new ArrayList<>(strategies.size());
        int pendingCount = 0;
        int issuedCount = 0;
        for (BizDispatchStrategy strategy : strategies) {
            DispatchStrategyVO vo = toVO(strategy);
            StrategyIssueRow row = latestIssues.get(strategy.getId());
            if (row != null) {
                vo.setLatestIssue(toIssueVO(row));
            }
            if (DispatchStrategyStatus.PENDING.name().equals(strategy.getStatus())) {
                pendingCount++;
            } else if (!DispatchStrategyStatus.CANCELLED.name().equals(strategy.getStatus())) {
                issuedCount++;
            }
            cards.add(vo);
        }

        DispatchStrategyListVO list = new DispatchStrategyListVO();
        list.setDate(date);
        list.setHasForecast(hasForecast);
        list.setTotal(cards.size());
        list.setPendingCount(pendingCount);
        list.setIssuedCount(issuedCount);
        list.setStrategies(cards);
        return list;
    }

    private DispatchStrategyVO toVO(BizDispatchStrategy strategy) {
        DispatchStrategyVO vo = new DispatchStrategyVO();
        vo.setId(strategy.getId());
        vo.setStrategyDate(strategy.getStrategyDate());
        vo.setPeriodStart(strategy.getPeriodStart());
        vo.setPeriodEnd(strategy.getPeriodEnd());
        vo.setPeriodLabel(periodLabel(strategy));
        vo.setStrategyType(strategy.getStrategyType());
        vo.setStrategyName(strategy.getStrategyName());
        vo.setDeviceTags(splitTags(strategy.getDeviceTags()));
        vo.setExpectedBenefit(strategy.getExpectedBenefit());
        vo.setStatus(strategy.getStatus());
        vo.setStatusLabel(DispatchStrategyStatus.of(strategy.getStatus()).getLabel());
        vo.setSortNo(strategy.getSortNo());
        vo.setRemark(strategy.getRemark());
        return vo;
    }

    private StrategyIssueResultVO toResult(BizDispatchStrategy strategy, StrategyIssueRow row,
                                           boolean alreadyIssued) {
        if (row == null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "下发记录写入失败，请稍后重试");
        }
        StrategyIssueVO issue = toIssueVO(row);
        StrategyIssueResultVO vo = new StrategyIssueResultVO();
        vo.setStrategyId(strategy.getId());
        vo.setStrategyName(strategy.getStrategyName());
        vo.setAlreadyIssued(alreadyIssued);
        vo.setIssueId(issue.getId());
        vo.setIssueType(issue.getIssueType());
        vo.setIssueTypeLabel(issue.getIssueTypeLabel());
        vo.setIssueBy(issue.getIssueBy());
        vo.setIssueByName(issue.getIssueByName());
        vo.setIssueTime(issue.getIssueTime());
        vo.setResult(issue.getResult());
        vo.setResultLabel(issue.getResultLabel());
        vo.setMessage(issue.getMessage());
        return vo;
    }

    private StrategyIssueVO toIssueVO(StrategyIssueRow row) {
        StrategyIssueVO vo = new StrategyIssueVO();
        vo.setId(row.getId());
        vo.setIssueType(row.getIssueType());
        vo.setIssueTypeLabel(StrategyIssueType.of(row.getIssueType()).getLabel());
        vo.setIssueBy(row.getIssueBy());
        vo.setIssueByName(row.getIssueByName());
        vo.setIssueTime(row.getIssueTime());
        vo.setResult(row.getResult());
        vo.setResultLabel(StrategyIssueResult.of(row.getResult()).getLabel());
        vo.setMessage(row.getMessage());
        return vo;
    }

    private List<String> splitTags(String tags) {
        if (tags == null || tags.isBlank()) {
            return List.of();
        }
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .toList();
    }

    private String periodLabel(BizDispatchStrategy strategy) {
        return format(strategy.getPeriodStart()) + " - " + format(strategy.getPeriodEnd());
    }

    private String format(LocalTime time) {
        return time == null ? "--" : time.format(TIME_FORMAT);
    }

    private String resolveRequestId(StrategyIssueRequest request) {
        if (request != null && request.getRequestId() != null && !request.getRequestId().isBlank()) {
            return request.getRequestId().trim();
        }
        return UUID.randomUUID().toString();
    }

    /**
     * 一键下发按“批次请求号 + 策略 ID”派生每条记录的请求号，既保留批次关联又满足全局唯一。
     */
    private String deriveRequestId(String base, Long strategyId) {
        String suffix = "-" + strategyId;
        int maxBaseLength = REQUEST_ID_MAX_LENGTH - suffix.length();
        String head = base.length() > maxBaseLength ? base.substring(0, maxBaseLength) : base;
        return head + suffix;
    }
}
