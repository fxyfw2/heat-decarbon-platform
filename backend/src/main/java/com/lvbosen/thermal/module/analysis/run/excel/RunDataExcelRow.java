package com.lvbosen.thermal.module.analysis.run.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.lvbosen.thermal.module.analysis.run.vo.RunDataVO;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 运行数据 Excel 导出模型：列名与页面表头一致，单位随表头给出。
 */
@Data
@ColumnWidth(26)
public class RunDataExcelRow {

    @ExcelProperty("时间")
    private String time;

    @ExcelProperty("热泵供应热量（GJ）")
    private BigDecimal heatSupplyGj;

    @ExcelProperty("G区工艺用汽/蒸汽流量（kg）")
    private BigDecimal gAreaFlowKg;

    @ExcelProperty("H区工艺用汽/蒸汽流量（kg）")
    private BigDecimal hAreaFlowKg;

    @ExcelProperty("电极蒸汽锅炉蒸汽/蒸汽流量（kg）")
    private BigDecimal boilerFlowKg;

    @ExcelProperty("末端蒸汽流量计（kg）")
    private BigDecimal terminalFlowKg;

    public static RunDataExcelRow from(RunDataVO vo) {
        RunDataExcelRow row = new RunDataExcelRow();
        row.setTime(vo.getTime());
        row.setHeatSupplyGj(vo.getHeatSupplyGj());
        row.setGAreaFlowKg(vo.getGAreaFlowKg());
        row.setHAreaFlowKg(vo.getHAreaFlowKg());
        row.setBoilerFlowKg(vo.getBoilerFlowKg());
        row.setTerminalFlowKg(vo.getTerminalFlowKg());
        return row;
    }
}
