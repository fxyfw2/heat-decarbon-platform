package com.lvbosen.thermal.module.subscription.support;

import com.lvbosen.thermal.module.subscription.entity.MsgSubscription;
import com.lvbosen.thermal.module.subscription.enums.SubscriptionFormat;
import com.lvbosen.thermal.module.subscription.enums.SubscriptionPeriod;
import com.lvbosen.thermal.module.subscription.enums.SubscriptionTemplate;
import com.lvbosen.thermal.module.subscription.vo.SendLogVO;
import com.lvbosen.thermal.module.subscription.vo.SubscriptionVO;
import com.lvbosen.thermal.module.system.entity.MsgSendLog;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 订阅与发送日志的视图转换：枚举编码转展示文案，读取库内异常编码时回退原值。
 */
public final class SubscriptionConverter {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private SubscriptionConverter() {
    }

    public static SubscriptionVO toVO(MsgSubscription entity, List<String> receivers) {
        SubscriptionVO vo = new SubscriptionVO();
        vo.setId(entity.getId());
        vo.setSubscriptionName(entity.getSubscriptionName());
        vo.setTemplateCode(entity.getTemplateCode());
        vo.setTemplateLabel(templateLabel(entity.getTemplateCode()));
        vo.setPeriodType(entity.getPeriodType());
        vo.setPeriodLabel(periodLabel(entity));
        vo.setCronExpr(entity.getCronExpr());
        vo.setSendTime(entity.getSendTime() == null ? null : entity.getSendTime().format(TIME_FORMAT));
        vo.setFormat(entity.getFormat());
        vo.setFormatLabel(formatLabel(entity.getFormat()));
        vo.setEnabled(Boolean.TRUE.equals(entity.getEnabled()));
        vo.setLastSendTime(entity.getLastSendTime());
        vo.setLastSendStatus(entity.getLastSendStatus());
        vo.setLastSendStatusLabel(statusLabel(entity.getLastSendStatus()));
        vo.setRemark(entity.getRemark());
        vo.setReceivers(receivers);
        vo.setReceiverCount(receivers.size());
        return vo;
    }

    public static SendLogVO toSendLogVO(MsgSendLog entity) {
        SendLogVO vo = new SendLogVO();
        vo.setId(entity.getId());
        vo.setSubscriptionId(entity.getSubscriptionId());
        vo.setSubscriptionName(entity.getSubscriptionName());
        vo.setChannel(entity.getChannel());
        vo.setSendTime(entity.getSendTime());
        vo.setStatus(entity.getStatus());
        vo.setStatusLabel(statusLabel(entity.getStatus()));
        vo.setReceiverCount(entity.getReceiverCount() == null ? 0 : entity.getReceiverCount());
        vo.setDetail(entity.getDetail());
        vo.setRetryCount(entity.getRetryCount() == null ? 0 : entity.getRetryCount());
        vo.setFailReason(entity.getFailReason());
        return vo;
    }

    public static String statusLabel(String status) {
        if (SubscriptionConstants.STATUS_SUCCESS.equals(status)) {
            return "成功";
        }
        if (SubscriptionConstants.STATUS_FAIL.equals(status)) {
            return "失败";
        }
        return status == null ? "暂无发送" : status;
    }

    private static String templateLabel(String code) {
        try {
            return SubscriptionTemplate.fromCode(code).getLabel();
        } catch (RuntimeException ex) {
            return code;
        }
    }

    private static String periodLabel(MsgSubscription entity) {
        try {
            return SubscriptionPeriod.fromCode(entity.getPeriodType())
                    .describe(entity.getSendTime(), entity.getCronExpr());
        } catch (RuntimeException ex) {
            return entity.getPeriodType();
        }
    }

    private static String formatLabel(String code) {
        try {
            return SubscriptionFormat.fromCode(code).getLabel();
        } catch (RuntimeException ex) {
            return code;
        }
    }
}
