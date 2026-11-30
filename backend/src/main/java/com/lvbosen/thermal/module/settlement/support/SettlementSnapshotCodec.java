package com.lvbosen.thermal.module.settlement.support;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.module.settlement.entity.BizSettlement;
import com.lvbosen.thermal.module.settlement.enums.SettlementStatus;
import com.lvbosen.thermal.module.settlement.vo.SettlementDocumentVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementPreviewVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 结算单快照编解码。
 *
 * <p>正式单据生成时把整份版面 VO 写入 {@code biz_settlement.snapshot_json}，历史回查与
 * 邮件正文只读快照，不再重新取数计算，因此后续电价、参数或聚合数据变化都不会影响已出单据。</p>
 */
@Component
@RequiredArgsConstructor
public class SettlementSnapshotCodec {

    private final ObjectMapper objectMapper;

    /**
     * 把版面或明细对象序列化为 JSON 快照。
     */
    public String write(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "结算单快照序列化失败");
        }
    }

    /**
     * 读取版面快照；缺失或损坏时拒绝展示，避免用当前数据冒充历史单据。
     */
    public SettlementPreviewVO read(String snapshotJson) {
        if (snapshotJson == null || snapshotJson.isBlank()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                    "该结算单缺少数据快照，无法复现，请重新生成");
        }
        try {
            return objectMapper.readValue(snapshotJson, SettlementPreviewVO.class);
        } catch (JsonProcessingException ex) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                    "该结算单数据快照已损坏，无法复现，请重新生成");
        }
    }

    /**
     * 主表实体 + 快照 → 单据详情。
     */
    public SettlementDocumentVO toDocument(BizSettlement entity) {
        SettlementDocumentVO vo = new SettlementDocumentVO();
        vo.setId(entity.getId());
        vo.setPeriodMonth(entity.getPeriodMonth());
        vo.setStatus(entity.getStatus());
        vo.setStatusLabel(SettlementStatus.labelOf(entity.getStatus()));
        vo.setGeneratedTime(entity.getGeneratedTime());
        vo.setEmailSentTime(entity.getEmailSentTime());
        vo.setRemark(entity.getRemark());
        vo.setSheet(read(entity.getSnapshotJson()));
        return vo;
    }
}
