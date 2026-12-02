package com.lvbosen.thermal.module.ops.workorder.service.impl;

import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.common.security.LoginUser;
import com.lvbosen.thermal.common.security.SecurityUtils;
import com.lvbosen.thermal.module.device.entity.DevDevice;
import com.lvbosen.thermal.module.device.mapper.DevDeviceMapper;
import com.lvbosen.thermal.module.ops.workorder.dto.WorkOrderCreateRequest;
import com.lvbosen.thermal.module.ops.workorder.entity.OpsWorkOrder;
import com.lvbosen.thermal.module.ops.workorder.enums.WorkOrderPriority;
import com.lvbosen.thermal.module.ops.workorder.enums.WorkOrderSource;
import com.lvbosen.thermal.module.ops.workorder.enums.WorkOrderStatus;
import com.lvbosen.thermal.module.ops.workorder.mapper.OpsWorkOrderMapper;
import com.lvbosen.thermal.module.ops.workorder.service.WorkOrderCommandService;
import com.lvbosen.thermal.module.ops.workorder.support.WorkOrderViewConverter;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderVO;
import com.lvbosen.thermal.module.system.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * 维保工单写实现。
 *
 * <p>单号按当日已有最大流水 +1 生成；单实例演示下不存在并发争用，
 * 库表唯一键作为最后一道兜底，重复时由全局异常处理返回业务错误。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkOrderCommandServiceImpl implements WorkOrderCommandService {

    private static final String LOG_MODULE = "设备运维";

    private static final String ACTION_CREATE = "创建维保工单";

    private static final String ORDER_PREFIX = "GD-";

    private static final DateTimeFormatter ORDER_DATE = DateTimeFormatter.BASIC_ISO_DATE;

    private final OpsWorkOrderMapper workOrderMapper;

    private final DevDeviceMapper deviceMapper;

    private final OperationLogService operationLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderVO create(WorkOrderCreateRequest request) {
        DevDevice device = deviceMapper.selectById(request.getDeviceId());
        if (device == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "设备不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        if (request.getDeadline() != null && !request.getDeadline().isAfter(now)) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "要求完成时间必须晚于当前时间");
        }

        Long userId = SecurityUtils.getUserId();
        OpsWorkOrder entity = new OpsWorkOrder();
        entity.setOrderNo(nextOrderNo(now.toLocalDate()));
        entity.setDeviceId(device.getId());
        entity.setDeviceName(device.getDeviceName());
        entity.setOrderSource(WorkOrderSource.MANUAL.name());
        entity.setTitle(request.getTitle().trim());
        entity.setDescription(request.getDescription().trim());
        entity.setStatus(WorkOrderStatus.PENDING.name());
        entity.setPriority(parsePriority(request.getPriority()).name());
        entity.setAssignee(request.getAssignee().trim());
        entity.setCreatorId(userId);
        entity.setCreatorName(currentUserName());
        entity.setDeadline(request.getDeadline());
        entity.setOverdueFlag(0);
        workOrderMapper.insert(entity);

        operationLogService.recordSuccess(LOG_MODULE, ACTION_CREATE,
                "工单 " + entity.getOrderNo() + "，设备 " + device.getDeviceName()
                        + "，负责人 " + entity.getAssignee());
        log.info("手动建单：orderNo={}, deviceId={}, assignee={}",
                entity.getOrderNo(), device.getId(), entity.getAssignee());
        return WorkOrderViewConverter.toVO(entity);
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
