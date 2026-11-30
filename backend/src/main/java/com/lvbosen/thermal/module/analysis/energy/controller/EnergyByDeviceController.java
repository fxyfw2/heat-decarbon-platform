package com.lvbosen.thermal.module.analysis.energy.controller;

import com.lvbosen.thermal.common.api.Result;
import com.lvbosen.thermal.module.analysis.energy.dto.EnergyByDeviceQuery;
import com.lvbosen.thermal.module.analysis.energy.service.EnergyByDeviceService;
import com.lvbosen.thermal.module.analysis.energy.vo.EnergyByDeviceMatrixVO;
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
 * 能耗数据宽表查询接口；导出统一走 /api/v1/analysis/export。
 */
@RestController
@RequestMapping("/api/v1/analysis/energy-by-device")
@RequiredArgsConstructor
@Validated
@Tag(name = "能耗数据", description = "各计量电表按时/日/月横向展开的能耗宽表")
public class EnergyByDeviceController {

    private final EnergyByDeviceService energyByDeviceService;

    @GetMapping
    @PreAuthorize("hasAuthority('analysis:energy')")
    @Operation(summary = "分页查询能耗数据宽表",
            description = "列来自设备和电量测点配置，末列为系统总表；缺失数据补 0，日期区间按粒度限长")
    public Result<EnergyByDeviceMatrixVO> page(@Valid @ModelAttribute EnergyByDeviceQuery query) {
        return Result.ok(energyByDeviceService.page(query));
    }

    @GetMapping("/devices")
    @PreAuthorize("hasAuthority('analysis:energy')")
    @Operation(summary = "查询设备下拉选项", description = "只返回配置了电量测点的设备")
    public Result<List<DeviceOptionVO>> devices() {
        return Result.ok(energyByDeviceService.listDeviceOptions());
    }
}
