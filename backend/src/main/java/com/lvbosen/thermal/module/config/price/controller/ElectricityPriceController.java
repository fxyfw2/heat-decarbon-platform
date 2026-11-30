package com.lvbosen.thermal.module.config.price.controller;

import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.config.price.PriceRegex;
import com.lvbosen.thermal.module.config.price.dto.ElectricityPriceSaveRequest;
import com.lvbosen.thermal.module.config.price.service.ElectricityPriceService;
import com.lvbosen.thermal.module.config.price.vo.ElectricityPriceVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 分时电价配置接口。
 */
@RestController
@RequestMapping("/api/v1/config/electricity-price")
@RequiredArgsConstructor
@Validated
@Tag(name = "电价配置", description = "分时电价档案的查询与维护")
public class ElectricityPriceController {

    private final ElectricityPriceService electricityPriceService;

    @GetMapping
    @PreAuthorize("hasAuthority('strategy:price')")
    @Operation(summary = "按月查询电价方案", description = "返回指定月份的五段电价与更新时间，分页可调")
    public Result<PageResult<ElectricityPriceVO>> page(
            @RequestParam
            @Pattern(regexp = PriceRegex.MONTH, message = "月份格式应为 yyyy-MM")
            @Parameter(description = "生效月份 yyyy-MM", example = "2026-10") String month,
            @RequestParam(defaultValue = "1")
            @Min(value = 1, message = "页码不能小于 1")
            @Parameter(description = "页码") long pageNum,
            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "每页条数不能小于 1")
            @Max(value = 100, message = "每页条数不能超过 100")
            @Parameter(description = "每页条数") long pageSize) {
        return Result.ok(electricityPriceService.pageByMonth(month, pageNum, pageSize));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('strategy:price:edit')")
    @Operation(summary = "新增电价方案", description = "同一月份可存在多个版本，以生效日期区分")
    public Result<ElectricityPriceVO> create(@Valid @RequestBody ElectricityPriceSaveRequest request) {
        return Result.ok(electricityPriceService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('strategy:price:edit')")
    @Operation(summary = "编辑电价方案", description = "可修改五段电价，所属月份与生效日期不可变更；被引用时拒绝")
    public Result<ElectricityPriceVO> update(@PathVariable Long id,
                                             @Valid @RequestBody ElectricityPriceSaveRequest request) {
        return Result.ok(electricityPriceService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('strategy:price:edit')")
    @Operation(summary = "删除电价方案", description = "已被结算或调度数据引用时拒绝删除")
    public Result<Void> delete(@PathVariable Long id) {
        electricityPriceService.delete(id);
        return Result.ok();
    }
}
