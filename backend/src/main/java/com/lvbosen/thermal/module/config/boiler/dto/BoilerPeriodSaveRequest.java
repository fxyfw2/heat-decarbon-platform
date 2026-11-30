package com.lvbosen.thermal.module.config.boiler.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 电锅炉运行时段保存入参：整份配置一次性提交，按列表顺序回显。
 */
@Data
@Schema(description = "电锅炉运行时段保存入参")
public class BoilerPeriodSaveRequest {

    @NotEmpty(message = "请至少保留一条运行时段")
    @Valid
    @Schema(description = "按展示顺序排列的时段列表")
    private List<BoilerPeriodItem> periods;
}
