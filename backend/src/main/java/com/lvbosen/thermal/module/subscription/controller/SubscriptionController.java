package com.lvbosen.thermal.module.subscription.controller;

import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.subscription.dto.SendLogQuery;
import com.lvbosen.thermal.module.subscription.dto.SubscriptionSaveRequest;
import com.lvbosen.thermal.module.subscription.dto.SubscriptionToggleRequest;
import com.lvbosen.thermal.module.subscription.service.SubscriptionCommandService;
import com.lvbosen.thermal.module.subscription.service.SubscriptionQueryService;
import com.lvbosen.thermal.module.subscription.vo.SendLogVO;
import com.lvbosen.thermal.module.subscription.vo.SendResultVO;
import com.lvbosen.thermal.module.subscription.vo.SubscriptionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 报表订阅接口：订阅 CRUD、启停、立即发送、发送日志与失败提醒。
 *
 * <p>路径与设计文档 §6.2 的 {@code /subscription} 分组一致；编辑与删除按项目其余配置模块的
 * 习惯带主键（{@code PUT/DELETE /subscription/{id}}），启停、立即发送与提醒为补充端点。
 * 读写权限分离：查询需 {@code subscription:view}，写操作需 {@code subscription:manage}。</p>
 */
@RestController
@RequestMapping("/api/v1/subscription")
@RequiredArgsConstructor
@Tag(name = "报表订阅", description = "订阅配置、定时推送与发送日志")
public class SubscriptionController {

    private final SubscriptionQueryService subscriptionQueryService;

    private final SubscriptionCommandService subscriptionCommandService;

    @GetMapping
    @PreAuthorize("hasAuthority('subscription:view')")
    @Operation(summary = "订阅列表", description = "全部订阅，含模板、接收人、周期、格式、启停与最近发送结果")
    public Result<List<SubscriptionVO>> list() {
        return Result.ok(subscriptionQueryService.list());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('subscription:manage')")
    @Operation(summary = "新建订阅", description = "选择模板、周期、格式与多人邮箱；自定义周期需填写 cron 表达式")
    public Result<SubscriptionVO> create(@Valid @RequestBody SubscriptionSaveRequest request) {
        return Result.ok(subscriptionCommandService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('subscription:manage')")
    @Operation(summary = "编辑订阅", description = "整份替换配置与接收人，保存后回显与提交内容一致")
    public Result<SubscriptionVO> update(@PathVariable Long id,
                                         @Valid @RequestBody SubscriptionSaveRequest request) {
        return Result.ok(subscriptionCommandService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('subscription:manage')")
    @Operation(summary = "删除订阅", description = "逻辑删除订阅与接收人，历史发送日志保留")
    public Result<Void> delete(@PathVariable Long id) {
        subscriptionCommandService.delete(id);
        return Result.ok();
    }

    @PostMapping("/{id}/toggle")
    @PreAuthorize("hasAuthority('subscription:manage')")
    @Operation(summary = "启停订阅", description = "即时生效；停用后不再参与定时扫描，立即发送仍可用于验证配置")
    public Result<SubscriptionVO> toggle(@PathVariable Long id,
                                         @Valid @RequestBody SubscriptionToggleRequest request) {
        return Result.ok(subscriptionCommandService.toggle(id, request.getEnabled()));
    }

    @PostMapping("/{id}/send")
    @PreAuthorize("hasAuthority('subscription:manage')")
    @Operation(summary = "立即发送", description = "生成一次报表并推送，写一条发送日志；失败按策略重试")
    public Result<SendResultVO> send(@PathVariable Long id) {
        return Result.ok(subscriptionCommandService.sendNow(id));
    }

    @GetMapping("/send-logs")
    @PreAuthorize("hasAuthority('subscription:view')")
    @Operation(summary = "发送日志", description = "按发送时间倒序分页，支持 SUCCESS / FAIL 状态筛选")
    public Result<PageResult<SendLogVO>> sendLogs(@Valid @ModelAttribute SendLogQuery query) {
        return Result.ok(subscriptionQueryService.pageLogs(query));
    }

    @GetMapping("/reminders")
    @PreAuthorize("hasAuthority('subscription:view')")
    @Operation(summary = "失败提醒", description = "最近 7 天内订阅发送的最终失败记录，供页面顶部提示条展示")
    public Result<List<SendLogVO>> reminders() {
        return Result.ok(subscriptionQueryService.reminders());
    }
}
