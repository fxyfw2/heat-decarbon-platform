package com.lvbosen.thermal.module.settlement.service;

import com.lvbosen.thermal.module.settlement.vo.SettlementSendResultVO;

/**
 * 正式结算单邮件推送。
 */
public interface SettlementMailService {

    /**
     * 按参数表配置的收件人发送结算单，成功更新单据状态与发送时间，成功或失败都写发送日志。
     *
     * @param id 结算单 ID
     */
    SettlementSendResultVO sendEmail(Long id);
}
