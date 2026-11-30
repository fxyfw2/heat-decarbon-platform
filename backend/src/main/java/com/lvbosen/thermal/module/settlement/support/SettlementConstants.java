package com.lvbosen.thermal.module.settlement.support;

import com.lvbosen.thermal.common.accounting.SavingConstants;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 结算试算特有的参数：项目名、EMC 分成比例与默认值。
 *
 * <p>核算参数仍以 {@link SavingConstants} 为唯一来源；本类只承载结算领域新增的参数，
 * 避免把 {@code emc.*} 混进公共核算内核（ADR-0008）。</p>
 */
public final class SettlementConstants {

    public static final String PARAM_PROJECT_NAME = "emc.project.name";

    public static final String PARAM_SHARE_OWNER = "emc.share.limin";

    public static final String PARAM_SHARE_INVESTOR = "emc.share.lvzhixing";

    /**
     * 正式单据邮件收件人：多个邮箱以逗号、分号或空白分隔，当前直接维护在参数表，
     * 报表订阅票落地后可迁移到订阅接收人。
     */
    public static final String PARAM_MAIL_RECEIVERS = "settlement.mail.receivers";

    public static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    public static final String DEFAULT_PROJECT_NAME = "立柏森（盐城工厂 H 区）热力能源项目";

    public static final BigDecimal DEFAULT_OWNER_RATIO = new BigDecimal("0.30");

    public static final BigDecimal DEFAULT_INVESTOR_RATIO = new BigDecimal("0.70");

    /**
     * 试算一次加载的参数键：核算参数 + 分成比例 + 项目名。
     */
    public static final List<String> PARAM_KEYS = buildParamKeys();

    /**
     * 数值参数默认值：核算默认值 + 分成默认值。
     */
    public static final Map<String, BigDecimal> NUMERIC_DEFAULTS = buildNumericDefaults();

    private SettlementConstants() {
    }

    /**
     * 取参数值，缺失时回退到默认值；键只应传入 {@link #PARAM_KEYS} 中的数值参数。
     */
    public static BigDecimal numericValue(Map<String, BigDecimal> params, String key) {
        BigDecimal value = params.get(key);
        if (value != null) {
            return value;
        }
        BigDecimal fallback = NUMERIC_DEFAULTS.get(key);
        return fallback == null ? BigDecimal.ZERO : fallback;
    }

    private static List<String> buildParamKeys() {
        List<String> keys = new ArrayList<>(SavingConstants.ACCOUNTING_PARAM_KEYS);
        keys.add(PARAM_SHARE_OWNER);
        keys.add(PARAM_SHARE_INVESTOR);
        keys.add(PARAM_PROJECT_NAME);
        return List.copyOf(keys);
    }

    private static Map<String, BigDecimal> buildNumericDefaults() {
        Map<String, BigDecimal> values = new HashMap<>(SavingConstants.NUMERIC_DEFAULTS);
        values.put(PARAM_SHARE_OWNER, DEFAULT_OWNER_RATIO);
        values.put(PARAM_SHARE_INVESTOR, DEFAULT_INVESTOR_RATIO);
        return Map.copyOf(values);
    }
}
