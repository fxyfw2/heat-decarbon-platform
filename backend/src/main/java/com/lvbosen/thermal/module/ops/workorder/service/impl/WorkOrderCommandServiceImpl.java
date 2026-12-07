package com.lvbosen.thermal.module.ops.workorder.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.common.security.LoginUser;
import com.lvbosen.thermal.common.security.SecurityUtils;
import com.lvbosen.thermal.module.device.entity.DevDevice;
import com.lvbosen.thermal.module.device.mapper.DevDeviceMapper;
import com.lvbosen.thermal.module.ops.workorder.dto.HealthWorkOrderCreateRequest;
import com.lvbosen.thermal.module.ops.workorder.dto.WorkOrderCreateRequest;
import com.lvbosen.thermal.module.ops.workorder.entity.OpsWorkOrder;
import com.lvbosen.thermal.module.ops.workorder.entity.OpsWorkOrderFlow;
import com.lvbosen.thermal.module.ops.workorder.enums.WorkOrderFlowAction;
import com.lvbosen.thermal.module.ops.workorder.enums.WorkOrderPriority;
import com.lvbosen.thermal.module.ops.workorder.enums.WorkOrderSource;
import com.lvbosen.thermal.module.ops.workorder.enums.WorkOrderStatus;
import com.lvbosen.thermal.module.ops.workorder.mapper.OpsWorkOrderFlowMapper;
import com.lvbosen.thermal.module.ops.workorder.mapper.OpsWorkOrderMapper;
import com.lvbosen.thermal.module.ops.workorder.service.WorkOrderCommandService;
import com.lvbosen.thermal.module.ops.workorder.service.WorkOrderQueryService;
import com.lvbosen.thermal.module.ops.workorder.support.WorkOrderOverdue;
import com.lvbosen.thermal.module.ops.workorder.support.WorkOrderViewConverter;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderDetailVO;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderVO;
import com.lvbosen.thermal.module.system.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * 维保工单写实现。
 *
 * <p>单号按当日已有最大流水 +1 生成；单实例演示下不存在并发争用，
 * 库表唯一键作为最后一道兜底，重复时由全局异常处理返回业务错误。</p>
 *
 * <p>状态推进使用条件更新：只有当前状态符合动作前置状态才命中，
 * 重复点击或并发请求只有一次生效；每次动作都写流转记录与操作日志。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkOrderCommandServiceImpl implements WorkOrderCommandService {

    private static final String LOG_MODULE = "设备运维";

    private static final String ACTION_CREATE = "创建维保工单";

    private static final String ORDER_PREFIX = "GD-";

    private static final DateTimeFormatter ORDER_DATE = DateTimeFormatter.BASIC_ISO_DATE;

    private static final int REMARK_MAX_LENGTH = 500;

    private final OpsWorkOrderMapper workOrderMapper;

    private final OpsWorkOrderFlowMapper flowMapper;

    private final DevDeviceMapper deviceMapper;

    private final WorkOrderQueryService workOrderQueryService;

    private final OperationLogService operationLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderVO create(WorkOrderCreateRequest request) {
        DevDevice device = requireDevice(request.getDeviceId());
        return createInternal(device, WorkOrderSource.MANUAL, request.getTitle(),
                request.getDescription(), request.getAssignee(), request.getPriority(),
                request.getDeadline(), "手动建单");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderVO createFromHealth(HealthWorkOrderCreateRequest request) {
        DevDevice device = requireDevice(request.getDeviceId());
        String openOrderNo = workOrderMapper.selectOpenOrderNo(device.getId(),
                WorkOrderSource.HEALTH_WARNING.name());
        if (openOrderNo != null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                    "该设备已有未闭环的健康预警工单：" + openOrderNo);
        }
        String remarkPrefix = "健康预警转工单：";
        String remark = "健康预警转工单";
        if (StringUtils.hasText(request.getRemark())) {
            String userRemark = request.getRemark().trim();
            int maxUserLength = REMARK_MAX_LENGTH - remarkPrefix.length();
            remark = remarkPrefix + (userRemark.length() > maxUserLength
                    ? userRemark.substring(0, maxUserLength) : userRemark);
        }
        return createInternal(device, WorkOrderSource.HEALTH_WARNING, request.getTitle(),
                request.getDescription(), request.getAssignee(), request.getPriority(),
                request.getDeadline(), remark);
    }

    /**
     * 手动建单与健康预警转单共用的创建逻辑：来源由调用方固定，初始状态统一为待接单。
     */
    private WorkOrderVO createInternal(DevDevice device, WorkOrderSource source,
                                       String title, String description, String assignee,
                                       String priority, LocalDateTime deadline, String flowRemark) {
        LocalDateTime now = LocalDateTime.now();
        if (deadline != null && !deadline.isAfter(now)) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "要求完成时间必须晚于当前时间");
        }
        if (!StringUtils.hasText(title) || !StringUtils.hasText(description)
                || !StringUtils.hasText(assignee)) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "工单标题、描述与负责人不能为空");
        }

        Long userId = SecurityUtils.getUserId();
        OpsWorkOrder entity = new OpsWorkOrder();
        entity.setOrderNo(nextOrderNo(now.toLocalDate()));
        entity.setDeviceId(device.getId());
        entity.setDeviceName(device.getDeviceName());
        entity.setOrderSource(source.name());
        entity.setTitle(title.trim());
        entity.setDescription(description.trim());
        entity.setStatus(WorkOrderStatus.PENDING.name());
        entity.setPriority(parsePriority(priority).name());
        entity.setAssignee(assignee.trim());
        entity.setCreatorId(userId);
        entity.setCreatorName(currentUserName());
        entity.setDeadline(deadline);
        entity.setOverdueFlag(0);
        workOrderMapper.insert(entity);
        recordFlow(entity, WorkOrderFlowAction.CREATE, null, WorkOrderStatus.PENDING, now, flowRemark);

        String action = source == WorkOrderSource.HEALTH_WARNING ? "健康预警转工单" : ACTION_CREATE;
        operationLogService.recordSuccess(LOG_MODULE, action,
                "工单 " + entity.getOrderNo() + "，设备 " + device.getDeviceName()
                        + "，负责人 " + entity.getAssignee() + "，来源 " + source.getLabel());
        log.info("创建维保工单：orderNo={}, source={}, deviceId={}, assignee={}",
                entity.getOrderNo(), source.name(), device.getId(), entity.getAssignee());
        return WorkOrderViewConverter.toVO(entity, now);
    }

    private DevDevice requireDevice(Long deviceId) {
        DevDevice device = deviceMapper.selectById(deviceId);
        if (device == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "设备不存在");
        }
        return device;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderDetailVO accept(Long id, String remark) {
        OpsWorkOrder order = requireOrder(id);
        LocalDateTime now = LocalDateTime.now();
        Long userId = SecurityUtils.getUserId();
        int updated = workOrderMapper.update(null, Wrappers.<OpsWorkOrder>lambdaUpdate()
                .eq(OpsWorkOrder::getId, id)
                .eq(OpsWorkOrder::getStatus, WorkOrderStatus.PENDING.name())
                .set(OpsWorkOrder::getStatus, WorkOrderStatus.PROCESSING.name())
                .set(OpsWorkOrder::getAcceptTime, now)
                .set(OpsWorkOrder::getOverdueFlag,
                        overdueFlag(WorkOrderStatus.PROCESSING, order.getDeadline(), now))
                .set(OpsWorkOrder::getUpdateBy, userId)
                .set(OpsWorkOrder::getUpdateTime, now));
        ensureTransition(updated, "仅待接单工单可以接单");
        recordFlow(order, WorkOrderFlowAction.ACCEPT, WorkOrderStatus.PENDING,
                WorkOrderStatus.PROCESSING, now, remark);
        operationLogService.recordSuccess(LOG_MODULE, "工单接单",
                "工单 " + order.getOrderNo() + withRemark(remark));
        log.info("工单接单：orderNo={}", order.getOrderNo());
        return workOrderQueryService.getDetail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderDetailVO process(Long id, String remark) {
        OpsWorkOrder order = requireOrder(id);
        if (!WorkOrderStatus.PROCESSING.name().equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "仅处理中的工单可以开始处理");
        }
        OpsWorkOrderFlow latest = flowMapper.selectLatest(id);
        if (latest != null && WorkOrderFlowAction.PROCESS.name().equals(latest.getAction())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "该工单已开始处理，请勿重复操作");
        }

        LocalDateTime now = LocalDateTime.now();
        Long userId = SecurityUtils.getUserId();
        int updated = workOrderMapper.update(null, Wrappers.<OpsWorkOrder>lambdaUpdate()
                .eq(OpsWorkOrder::getId, id)
                .eq(OpsWorkOrder::getStatus, WorkOrderStatus.PROCESSING.name())
                .set(OpsWorkOrder::getOverdueFlag,
                        overdueFlag(WorkOrderStatus.PROCESSING, order.getDeadline(), now))
                .set(OpsWorkOrder::getUpdateBy, userId)
                .set(OpsWorkOrder::getUpdateTime, now));
        ensureTransition(updated, "工单状态已变化，请刷新后重试");
        recordFlow(order, WorkOrderFlowAction.PROCESS, WorkOrderStatus.PROCESSING,
                WorkOrderStatus.PROCESSING, now, remark);
        operationLogService.recordSuccess(LOG_MODULE, "工单开始处理",
                "工单 " + order.getOrderNo() + withRemark(remark));
        log.info("工单开始处理：orderNo={}", order.getOrderNo());
        return workOrderQueryService.getDetail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderDetailVO submit(Long id, String remark) {
        OpsWorkOrder order = requireOrder(id);
        LocalDateTime now = LocalDateTime.now();
        Long userId = SecurityUtils.getUserId();
        int updated = workOrderMapper.update(null, Wrappers.<OpsWorkOrder>lambdaUpdate()
                .eq(OpsWorkOrder::getId, id)
                .eq(OpsWorkOrder::getStatus, WorkOrderStatus.PROCESSING.name())
                .set(OpsWorkOrder::getStatus, WorkOrderStatus.PENDING_ACCEPTANCE.name())
                .set(OpsWorkOrder::getFinishTime, now)
                .set(OpsWorkOrder::getOverdueFlag,
                        overdueFlag(WorkOrderStatus.PENDING_ACCEPTANCE, order.getDeadline(), now))
                .set(OpsWorkOrder::getUpdateBy, userId)
                .set(OpsWorkOrder::getUpdateTime, now));
        ensureTransition(updated, "仅处理中的工单可以提交验收");
        recordFlow(order, WorkOrderFlowAction.SUBMIT, WorkOrderStatus.PROCESSING,
                WorkOrderStatus.PENDING_ACCEPTANCE, now, remark);
        operationLogService.recordSuccess(LOG_MODULE, "提交工单验收",
                "工单 " + order.getOrderNo() + withRemark(remark));
        log.info("工单提交验收：orderNo={}", order.getOrderNo());
        return workOrderQueryService.getDetail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderDetailVO close(Long id, String remark) {
        OpsWorkOrder order = requireOrder(id);
        LocalDateTime now = LocalDateTime.now();
        Long userId = SecurityUtils.getUserId();
        BigDecimal costHours = calculateCostHours(order, now);
        int updated = workOrderMapper.update(null, Wrappers.<OpsWorkOrder>lambdaUpdate()
                .eq(OpsWorkOrder::getId, id)
                .eq(OpsWorkOrder::getStatus, WorkOrderStatus.PENDING_ACCEPTANCE.name())
                .set(OpsWorkOrder::getStatus, WorkOrderStatus.CLOSED.name())
                .set(OpsWorkOrder::getCloseTime, now)
                .set(OpsWorkOrder::getCostHours, costHours)
                .set(OpsWorkOrder::getOverdueFlag, 0)
                .set(OpsWorkOrder::getUpdateBy, userId)
                .set(OpsWorkOrder::getUpdateTime, now));
        ensureTransition(updated, "仅待验收的工单可以验收闭环");
        recordFlow(order, WorkOrderFlowAction.CLOSE, WorkOrderStatus.PENDING_ACCEPTANCE,
                WorkOrderStatus.CLOSED, now, remark);
        operationLogService.recordSuccess(LOG_MODULE, "工单验收闭环",
                "工单 " + order.getOrderNo() + "，处理耗时 " + costHours + " 小时"
                        + withRemark(remark));
        log.info("工单验收闭环：orderNo={}, costHours={}", order.getOrderNo(), costHours);
        return workOrderQueryService.getDetail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderDetailVO reject(Long id, String remark) {
        OpsWorkOrder order = requireOrder(id);
        String reason = normalizeRemark(remark);
        if (reason == null) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "请填写退回原因");
        }
        LocalDateTime now = LocalDateTime.now();
        Long userId = SecurityUtils.getUserId();
        int updated = workOrderMapper.update(null, Wrappers.<OpsWorkOrder>lambdaUpdate()
                .eq(OpsWorkOrder::getId, id)
                .eq(OpsWorkOrder::getStatus, WorkOrderStatus.PENDING_ACCEPTANCE.name())
                .set(OpsWorkOrder::getStatus, WorkOrderStatus.PROCESSING.name())
                .set(OpsWorkOrder::getFinishTime, null)
                .set(OpsWorkOrder::getOverdueFlag,
                        overdueFlag(WorkOrderStatus.PROCESSING, order.getDeadline(), now))
                .set(OpsWorkOrder::getUpdateBy, userId)
                .set(OpsWorkOrder::getUpdateTime, now));
        ensureTransition(updated, "仅待验收的工单可以退回");
        recordFlow(order, WorkOrderFlowAction.REJECT, WorkOrderStatus.PENDING_ACCEPTANCE,
                WorkOrderStatus.PROCESSING, now, reason);
        operationLogService.recordSuccess(LOG_MODULE, "工单验收退回",
                "工单 " + order.getOrderNo() + "，原因：" + reason);
        log.info("工单验收退回：orderNo={}, reason={}", order.getOrderNo(), reason);
        return workOrderQueryService.getDetail(id);
    }

    private OpsWorkOrder requireOrder(Long id) {
        OpsWorkOrder order = workOrderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "工单不存在");
        }
        return order;
    }

    private void recordFlow(OpsWorkOrder order, WorkOrderFlowAction action,
                            WorkOrderStatus fromStatus, WorkOrderStatus toStatus,
                            LocalDateTime operateTime, String remark) {
        OpsWorkOrderFlow flow = new OpsWorkOrderFlow();
        flow.setOrderId(order.getId());
        flow.setAction(action.name());
        flow.setFromStatus(fromStatus == null ? null : fromStatus.name());
        flow.setToStatus(toStatus == null ? null : toStatus.name());
        flow.setOperatorId(SecurityUtils.getUserId());
        flow.setOperatorName(currentUserName());
        flow.setOperateTime(operateTime);
        flow.setRemark(normalizeRemark(remark));
        flowMapper.insert(flow);
    }

    private static void ensureTransition(int updated, String message) {
        if (updated == 0) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, message);
        }
    }

    private static int overdueFlag(WorkOrderStatus status, LocalDateTime deadline, LocalDateTime now) {
        return WorkOrderOverdue.isOverdue(status.name(), deadline, now) ? 1 : 0;
    }

    private static BigDecimal calculateCostHours(OpsWorkOrder order, LocalDateTime closeTime) {
        LocalDateTime start = order.getAcceptTime() != null ? order.getAcceptTime() : order.getCreateTime();
        if (start == null || closeTime.isBefore(start)) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        long minutes = Duration.between(start, closeTime).toMinutes();
        return BigDecimal.valueOf(minutes)
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
    }

    private static String normalizeRemark(String remark) {
        if (!StringUtils.hasText(remark)) {
            return null;
        }
        String trimmed = remark.trim();
        return trimmed.length() > REMARK_MAX_LENGTH ? trimmed.substring(0, REMARK_MAX_LENGTH) : trimmed;
    }

    private static String withRemark(String remark) {
        String normalized = normalizeRemark(remark);
        return normalized == null ? "" : "，备注：" + normalized;
    }

    private String nextOrderNo(LocalDate date) {
        String prefix = ORDER_PREFIX + date.format(ORDER_DATE) + "-";
        Integer maxSeq = workOrderMapper.selectMaxOrderSeq(prefix);
        int sequence = (maxSeq == null ? 0 : maxSeq) + 1;
        return prefix + String.format("%03d", sequence);
    }

    private static WorkOrderPriority parsePriority(String value) {
        if (!StringUtils.hasText(value)) {
            return WorkOrderPriority.NORMAL;
        }
        try {
            return WorkOrderPriority.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "工单优先级不合法");
        }
    }

    private static String currentUserName() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            return "系统";
        }
        return StringUtils.hasText(loginUser.getRealName())
                ? loginUser.getRealName()
                : loginUser.getUsername();
    }
}
