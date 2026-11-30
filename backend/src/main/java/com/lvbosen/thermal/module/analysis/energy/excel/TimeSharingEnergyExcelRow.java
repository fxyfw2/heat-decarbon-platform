package com.lvbosen.thermal.module.analysis.energy.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.lvbosen.thermal.module.analysis.energy.vo.TimeSharingEnergyVO;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 分时能耗 Excel 导出模型：列名与页面表格保持一致。
 */
@Data
@ColumnWidth(18)
public class TimeSharingEnergyExcelRow {

    @ExcelProperty("时间")
    private String time;

    @ExcelProperty("总能耗")
    private BigDecimal totalEnergy;

    @ExcelProperty("尖时能耗")
    private BigDecimal sharpEnergy;

    @ExcelProperty("峰时能耗")
    private BigDecimal peakEnergy;

    @ExcelProperty("平时能耗")
    private BigDecimal flatEnergy;

    @ExcelProperty("谷时能耗")
    private BigDecimal valleyEnergy;

    @ExcelProperty("深谷时能耗")
    private BigDecimal deepValleyEnergy;

    public static TimeSharingEnergyExcelRow from(TimeSharingEnergyVO vo) {
        TimeSharingEnergyExcelRow row = new TimeSharingEnergyExcelRow();
        row.setTime(vo.getTime());
        row.setTotalEnergy(vo.getTotalEnergy());
        row.setSharpEnergy(vo.getSharpEnergy());
        row.setPeakEnergy(vo.getPeakEnergy());
        row.setFlatEnergy(vo.getFlatEnergy());
        row.setValleyEnergy(vo.getValleyEnergy());
        row.setDeepValleyEnergy(vo.getDeepValleyEnergy());
        return row;
    }
}
