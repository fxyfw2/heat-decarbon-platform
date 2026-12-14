package com.lvbosen.thermal.common.mail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 收件人邮箱的校验与拆分。
 *
 * <p>结算单邮件与报表订阅共用同一口径：地址格式为“本地部分@域名.顶级域”，多个地址可用
 * 英文逗号、中文逗号、英文分号、中文分号或空白分隔。保存订阅时对非法地址直接拒绝，
 * 投递前再过滤一次，避免历史数据或参数表被改坏后向非法地址发信。</p>
 */
public final class EmailAddresses {

    private static final Pattern PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final String SEPARATOR = "[,，;；\\s]+";

    private EmailAddresses() {
    }

    /**
     * 是否为格式合法的邮箱地址；null 与空白串均返回 false。
     */
    public static boolean isValid(String address) {
        return address != null && PATTERN.matcher(address.trim()).matches();
    }

    /**
     * 拆分参数表中的收件人串：去空白、去空项并按出现顺序去重。
     */
    public static List<String> split(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        Set<String> addresses = new LinkedHashSet<>();
        for (String item : Arrays.stream(raw.trim().split(SEPARATOR)).toList()) {
            String address = item.trim();
            if (!address.isEmpty()) {
                addresses.add(address);
            }
        }
        return List.copyOf(addresses);
    }

    /**
     * 规范化前端提交的收件人列表：去空白、去空项并按出现顺序去重。
     */
    public static List<String> normalize(List<String> raw) {
        if (raw == null || raw.isEmpty()) {
            return List.of();
        }
        Set<String> addresses = new LinkedHashSet<>();
        for (String item : raw) {
            if (item == null || item.isBlank()) {
                continue;
            }
            addresses.add(item.trim());
        }
        return new ArrayList<>(addresses);
    }

    /**
     * 按格式把地址拆成可投递与非法两组，保持原有顺序。
     */
    public static Partition partition(List<String> addresses) {
        List<String> valid = new ArrayList<>();
        List<String> invalid = new ArrayList<>();
        for (String address : addresses) {
            if (isValid(address)) {
                valid.add(address);
            } else {
                invalid.add(address);
            }
        }
        return new Partition(valid, invalid);
    }

    /**
     * 地址拆分结果：可投递与因格式非法被跳过。
     */
    public record Partition(List<String> valid, List<String> invalid) {

        public Partition {
            valid = List.copyOf(valid);
            invalid = List.copyOf(invalid);
        }
    }
}
