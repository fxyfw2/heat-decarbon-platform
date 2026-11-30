package com.lvbosen.thermal.module.settlement.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 结算单邮件发送结果。
 *
 * <p>发送失败按业务结果返回而不抛异常：页面需要展示失败原因，发送日志也已落库，
 * 调用方可直接重新发送。只有单据或快照缺失等前置条件不满足时才返回错误码。</p>
 */
@Data
@Schema(description = "结算单邮件发送结果")
public class SettlementSendResultVO {

    @Schema(description = "单据 ID", example = "1")
    private Long settlementId;

    @Schema(description = "单据编号", example = "NO.202611")
    private String settlementNo;

    @Schema(description = "是否发送成功", example = "true")
    private boolean success;

    @Schema(description = "本次尝试投递的收件人数", example = "2")
    private int receiverCount;

    @Schema(description = "实际投递的收件人")
    private List<String> receivers;

    @Schema(description = "格式不合法而被跳过的地址")
    private List<String> invalidReceivers;

    @Schema(description = "本次发送（或尝试）时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime sendTime;

    @Schema(description = "失败原因，成功时为 null")
    private String failReason;

    @Schema(description = "单据邮件发送时间；成功时为本次发送时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime emailSentTime;
}
