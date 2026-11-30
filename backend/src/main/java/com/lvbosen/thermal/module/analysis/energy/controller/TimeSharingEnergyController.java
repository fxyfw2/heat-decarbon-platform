package com.lvbosen.thermal.module.analysis.energy.controller;

import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.analysis.energy.dto.TimeSharingEnergyQuery;
import com.lvbosen.thermal.module.analysis.energy.service.TimeSharingEnergyService;
import com.lvbosen.thermal.module.analysis.energy.vo.TimeSharingEnergyVO;
import com.lvbosen.thermal.module.device.vo.DeviceOptionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 分时能耗查询接口；导出统一走 /api/v1/analysis/export。
 */
@RestController
@RequestMapping("/api/v1/analysis/time-sharing-energy")
@RequiredArgsConstructor
@Validated
@Tag(name = "分时能耗", description = "按设备与时间粒度查询尖/峰/平/谷/深谷电量")
public class TimeSharingEnergyController {

    private final TimeSharingEnergyService timeSharingEnergyService;

    @GetMapping
    @PreAuthorize("hasAuthority('analysis:sharing')")
    @Operation(summary = "分页查询分时能耗",
            description = "设备为空时返回系统总表；粒度支持 HOUR / DAY / MONTH，日期区间按粒度限长")
    public Result<PageResult<TimeSharingEnergyVO>> page(@Valid @ModelAttribute TimeSharingEnergyQuery query) {
        return Result.ok(timeSharingEnergyService.page(query));
    }

    @GetMapping("/devices")
    @PreAuthorize("hasAuthority('analysis:sharing')")
    @Operation(summary = "查询设备下拉选项", description = "只返回配置了电量测点的设备")
    public Result<List<DeviceOptionVO>> devices() {
        return Result.ok(timeSharingEnergyService.listDeviceOptions());
    }
}
