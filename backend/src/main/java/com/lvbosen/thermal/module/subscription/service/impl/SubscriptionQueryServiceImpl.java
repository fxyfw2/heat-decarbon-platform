package com.lvbosen.thermal.module.subscription.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.module.subscription.dto.SendLogQuery;
import com.lvbosen.thermal.module.subscription.entity.MsgSubscription;
import com.lvbosen.thermal.module.subscription.entity.MsgSubscriptionReceiver;
import com.lvbosen.thermal.module.subscription.mapper.MsgSubscriptionMapper;
import com.lvbosen.thermal.module.subscription.mapper.MsgSubscriptionReceiverMapper;
import com.lvbosen.thermal.module.subscription.service.SubscriptionQueryService;
import com.lvbosen.thermal.module.subscription.support.SubscriptionConstants;
import com.lvbosen.thermal.module.subscription.support.SubscriptionConverter;
import com.lvbosen.thermal.module.subscription.vo.SendLogVO;
import com.lvbosen.thermal.module.subscription.vo.SubscriptionVO;
import com.lvbosen.thermal.module.system.entity.MsgSendLog;
import com.lvbosen.thermal.module.system.service.MessageSendLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 报表订阅查询实现。
 *
 * <p>订阅列表一次查询接收人并按订阅分组，避免逐行查询产生的 N+1；发送日志按发送时间倒序，
 * 状态筛选只接受 SUCCESS / FAIL，读写统一走 {@link MessageSendLogService}。站内提醒不新建表，
 * 取最近 7 天内订阅发送的最终失败记录。</p>
 */
@Service
@RequiredArgsConstructor
public class SubscriptionQueryServiceImpl implements SubscriptionQueryService {

    private final MsgSubscriptionMapper subscriptionMapper;

    private final MsgSubscriptionReceiverMapper receiverMapper;

    private final MessageSendLogService messageSendLogService;

    @Override
    public List<SubscriptionVO> list() {
        List<MsgSubscription> subscriptions = subscriptionMapper.selectList(
                Wrappers.<MsgSubscription>lambdaQuery().orderByAsc(MsgSubscription::getId));
        if (subscriptions.isEmpty()) {
            return List.of();
        }
        List<Long> ids = subscriptions.stream().map(MsgSubscription::getId).toList();
        List<MsgSubscriptionReceiver> receivers = receiverMapper.selectList(
                Wrappers.<MsgSubscriptionReceiver>lambdaQuery()
                        .in(MsgSubscriptionReceiver::getSubscriptionId, ids)
                        .orderByAsc(MsgSubscriptionReceiver::getSortNo)
                        .orderByAsc(MsgSubscriptionReceiver::getId));
        Map<Long, List<String>> receiverMap = receivers.stream().collect(Collectors.groupingBy(
                MsgSubscriptionReceiver::getSubscriptionId,
                LinkedHashMap::new,
                Collectors.mapping(MsgSubscriptionReceiver::getReceiverEmail, Collectors.toList())));
        return subscriptions.stream()
                .map(subscription -> SubscriptionConverter.toVO(subscription,
                        receiverMap.getOrDefault(subscription.getId(), List.of())))
                .toList();
    }

    @Override
    public PageResult<SendLogVO> pageLogs(SendLogQuery query) {
        String status = normalizeStatus(query.getStatus());
        IPage<MsgSendLog> page = messageSendLogService.pageLogs(status,
                query.getPageNum(), query.getPageSize());
        return PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(),
                page.getRecords().stream().map(SubscriptionConverter::toSendLogVO).toList());
    }

    @Override
    public List<SendLogVO> reminders() {
        LocalDateTime since = LocalDateTime.now().minusDays(SubscriptionConstants.REMINDER_DAYS);
        return messageSendLogService
                .recentSubscriptionFailures(since, SubscriptionConstants.REMINDER_LIMIT)
                .stream()
                .map(SubscriptionConverter::toSendLogVO)
                .toList();
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        String normalized = status.trim().toUpperCase(Locale.ROOT);
        if (SubscriptionConstants.STATUS_SUCCESS.equals(normalized)
                || SubscriptionConstants.STATUS_FAIL.equals(normalized)) {
            return normalized;
        }
        throw new BusinessException(ErrorCode.PARAM_INVALID, "状态仅支持 SUCCESS / FAIL");
    }
}
