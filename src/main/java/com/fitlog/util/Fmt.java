package com.fitlog.util;

import java.math.BigDecimal;

/**
 * Formatting helpers exposed to templates via {@code T(com.fitlog.util.Fmt)}.
 * Keeps numeric display clean (e.g. "60" instead of "60.0").
 */
public final class Fmt {

    private Fmt() {
    }

    public static String num(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((long) value);
        }
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    public static String num(Number value) {
        return value == null ? "" : num(value.doubleValue());
    }
}
