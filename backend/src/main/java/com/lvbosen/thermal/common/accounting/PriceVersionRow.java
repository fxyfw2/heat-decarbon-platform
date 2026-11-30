package com.lvbosen.thermal.common.accounting;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 分时电价版本行，用于按日匹配生效价格。
 */
@Data
public class PriceVersionRow {

    private String priceMonth;

    private LocalDate effectiveDate;

    private BigDecimal sharpPrice;

    private BigDecimal peakPrice;

    private BigDecimal flatPrice;

    private BigDecimal valleyPrice;

    private BigDecimal deepValleyPrice;
}
