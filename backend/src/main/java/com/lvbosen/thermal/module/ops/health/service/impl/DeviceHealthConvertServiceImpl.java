package com.lvbosen.thermal.module.ops.health.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.module.ops.health.dto.HealthWorkOrderRequest;
import com.lvbosen.thermal.module.ops.health.entity.OpsHealthRule;
import com.lvbosen.thermal.module.ops.health.mapper.OpsDeviceHealthMapper;
import com.lvbosen.thermal.module.ops.health.service.DeviceHealthConvertService;
import com.lvbosen.thermal.module.ops.health.support.HealthAssessDetail;
import com.lvbosen.thermal.module.ops.health.support.HealthDeviceRow;
import com.lvbosen.thermal.module.ops.health.support.HealthParamReader;
import com.lvbosen.thermal.module.ops.health.support.HealthRuleConfig;
import com.lvbosen.thermal.module.ops.workorder.dto.HealthWorkOrderCreateRequest;
import com.lvbosen.thermal.module.ops.workorder.service.WorkOrderCommandService;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;

/**
 * 健康预警转单实现。
 *
 * <p>只允许健康分低于当前规则阈值的设备转单；标题、描述与来源由服务端生成，
 * 前端仅提交负责人、优先级、时限与备注。工单由 {@link WorkOrderCommandService#createFromHealth}
 * 写入，来源固定为 {@code HEALTH_WARNING}、状态固定为 {@code PENDING}，并记录创建流转与操作日志。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceHealthConvertServiceImpl implements DeviceHealthConvertService {

    private static final int TITLE_MAX_LENGTH = 100;

    private static final int DESCRIPTION_MAX_LENGTH = 1000;

    private final OpsDeviceHealthMapper healthMapper;

    private final HealthParamReader paramReader;

    private final WorkOrderCommandService workOrderCommandService;

    private final ObjectMapper objectMapper;

    @Override
    public WorkOrderVO convert(Long deviceId, HealthWorkOrderRequest request) {
        HealthDeviceRow row = healthMapper.selectLatestByDevice(deviceId);
        if (row == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "该设备暂无健康评估记录");
        }
        Map<Long, OpsHealthRule> rules = paramReader.rulesByType();
        HealthRuleConfig config = paramReader.resolve(rules.get(row.getTypeId()),
                paramReader.globalThreshold());
        if (row.getHealthScore() == null
                || row.getHealthScore().compareTo(config.lowScoreThreshold()) >= 0) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                    "该设备健康分未低于预警阈值，无需转健康预警工单");
        }

        HealthWorkOrderCreateRequest createRequest = new HealthWorkOrderCreateRequest();
        createRequest.setDeviceId(deviceId);
        createRequest.setTitle(truncate("健康预警：" + row.getDeviceName() + "（"
                + row.getHealthScore().stripTrailingZeros().toPlainString() + " 分）", TITLE_MAX_LENGTH));
        createRequest.setDescription(truncate(description(row, config), DESCRIPTION_MAX_LENGTH));
        createRequest.setAssignee(request.getAssignee());
        createRequest.setPriority(StringUtils.hasText(request.getPriority())
                ? request.getPriority() : "HIGH");
        createRequest.setDeadline(request.getDeadline());
        createRequest.setRemark(request.getRemark());
        return workOrderCommandService.createFromHealth(createRequest);
    }

    private String description(HealthDeviceRow row, HealthRuleConfig config) {
        StringBuilder builder = new StringBuilder();
        builder.append("健康分 ")
                .append(row.getHealthScore().stripTrailingZeros().toPlainString())
                .append("，低于预警阈值 ")
                .append(config.lowScoreThreshold().stripTrailingZeros().toPlainString())
                .append("。");
        String degradation = degradation(row.getAssessDetail());
        if (StringUtils.hasText(degradation)) {
            builder.append(degradation).append("。");
        }
        if (StringUtils.hasText(row.getSuggestion())) {
            builder.append(row.getSuggestion());
        }
        return builder.toString();
    }

    private String degradation(String assessDetail) {
        if (!StringUtils.hasText(assessDetail)) {
            return null;
        }
        try {
            HealthAssessDetail detail = objectMapper.readValue(assessDetail, HealthAssessDetail.class);
            return detail.getDegradation();
        } catch (JsonProcessingException ex) {
            log.warn("健康评分明细解析失败，转单描述省略劣化明细：{}", ex.getOriginalMessage());
            return null;
        }
    }

    private static String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}
