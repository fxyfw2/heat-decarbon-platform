package com.lvbosen.thermal.common.accounting;

import lombok.Getter;

import java.math.BigDecimal;

/**
 * 单个系统的分时电量与电费累计。
 *
 * <p>电量按五档分别累计，总电量由五档求和，保证“总计 = 尖 + 峰 + 平 + 谷 + 深谷”。
 * 电费按日匹配的电价版本分档累计；某日无生效电价时只累计电量、不累计电费，
 * 缺失日期由 {@link SavingResult} 单独记录，供调用方决定告警或拒绝。</p>
 */
@Getter
public final class EnergyAccumulator {

    private BigDecimal sharpEnergy = BigDecimal.ZERO;

    private BigDecimal peakEnergy = BigDecimal.ZERO;

    private BigDecimal flatEnergy = BigDecimal.ZERO;

    private BigDecimal valleyEnergy = BigDecimal.ZERO;

    private BigDecimal deepValleyEnergy = BigDecimal.ZERO;

    private BigDecimal sharpFee = BigDecimal.ZERO;

    private BigDecimal peakFee = BigDecimal.ZERO;

    private BigDecimal flatFee = BigDecimal.ZERO;

    private BigDecimal valleyFee = BigDecimal.ZERO;

    private BigDecimal deepValleyFee = BigDecimal.ZERO;

    public void add(EnergyDayRow row, PriceVersionRow price) {
        BigDecimal sharp = SavingMath.nvl(row.getSharpEnergy());
        BigDecimal peak = SavingMath.nvl(row.getPeakEnergy());
        BigDecimal flat = SavingMath.nvl(row.getFlatEnergy());
        BigDecimal valley = SavingMath.nvl(row.getValleyEnergy());
        BigDecimal deepValley = SavingMath.nvl(row.getDeepValleyEnergy());

        sharpEnergy = sharpEnergy.add(sharp);
        peakEnergy = peakEnergy.add(peak);
        flatEnergy = flatEnergy.add(flat);
        valleyEnergy = valleyEnergy.add(valley);
        deepValleyEnergy = deepValleyEnergy.add(deepValley);

        if (price == null) {
            return;
        }
        sharpFee = sharpFee.add(sharp.multiply(SavingMath.nvl(price.getSharpPrice())));
        peakFee = peakFee.add(peak.multiply(SavingMath.nvl(price.getPeakPrice())));
        flatFee = flatFee.add(flat.multiply(SavingMath.nvl(price.getFlatPrice())));
        valleyFee = valleyFee.add(valley.multiply(SavingMath.nvl(price.getValleyPrice())));
        deepValleyFee = deepValleyFee.add(deepValley.multiply(SavingMath.nvl(price.getDeepValleyPrice())));
    }

    public BigDecimal getEnergy() {
        return sharpEnergy.add(peakEnergy).add(flatEnergy).add(valleyEnergy).add(deepValleyEnergy);
    }

    public BigDecimal getFee() {
        return sharpFee.add(peakFee).add(flatFee).add(valleyFee).add(deepValleyFee);
    }

    public BigDecimal getTierEnergy(EnergyTier tier) {
        return switch (tier) {
            case SHARP -> sharpEnergy;
            case PEAK -> peakEnergy;
            case FLAT -> flatEnergy;
            case VALLEY -> valleyEnergy;
            case DEEP_VALLEY -> deepValleyEnergy;
            case TOTAL -> getEnergy();
        };
    }

    public BigDecimal getTierFee(EnergyTier tier) {
        return switch (tier) {
            case SHARP -> sharpFee;
            case PEAK -> peakFee;
            case FLAT -> flatFee;
            case VALLEY -> valleyFee;
            case DEEP_VALLEY -> deepValleyFee;
            case TOTAL -> getFee();
        };
    }
}
