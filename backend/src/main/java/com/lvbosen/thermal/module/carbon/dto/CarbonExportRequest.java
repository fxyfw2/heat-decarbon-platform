package com.lvbosen.thermal.module.carbon.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 年度减碳报告导出请求：只按年份导出，内容与页面当前展示一致。
 */
@Data
@Schema(description = "年度减碳报告导出请求")
public class CarbonExportRequest {

    @Schema(description = "统计年度；为空时取最新有聚合数据的年份", example = "2026")
    private Integer year;
}
