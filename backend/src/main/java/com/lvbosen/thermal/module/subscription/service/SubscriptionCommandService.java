package com.lvbosen.thermal.module.subscription.service;

import com.lvbosen.thermal.module.subscription.dto.SubscriptionSaveRequest;
import com.lvbosen.thermal.module.subscription.vo.SendResultVO;
import com.lvbosen.thermal.module.subscription.vo.SubscriptionVO;

/**
 * 报表订阅写操作：新建、编辑、删除、启停与立即发送。
 */
public interface SubscriptionCommandService {

    /**
     * 新建订阅，接收人整份写入。
     */
    SubscriptionVO create(SubscriptionSaveRequest request);

    /**
     * 编辑订阅，接收人整份替换；保存后回显与提交内容一致。
     */
    SubscriptionVO update(Long id, SubscriptionSaveRequest request);

    /**
     * 删除订阅（逻辑删除），保留历史发送日志。
     */
    void delete(Long id);

    /**
     * 启停订阅，即时生效：停用后不再参与定时扫描。
     */
    SubscriptionVO toggle(Long id, boolean enabled);

    /**
     * 立即发送一次，用于验证配置；不受启停状态限制。
     */
    SendResultVO sendNow(Long id);
}
