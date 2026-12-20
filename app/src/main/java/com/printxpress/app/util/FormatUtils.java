package com.printxpress.app.util;

import java.util.Locale;

public final class FormatUtils {

    private FormatUtils() { }

    public static String money(double amount) {
        return String.format(Locale.US, "LKR %,.2f", amount);
    }

    /** Money without decimals for compact places like product cards. */
    public static String moneyShort(double amount) {
        if (amount == Math.floor(amount)) {
            return String.format(Locale.US, "LKR %,.0f", amount);
        }
        return money(amount);
    }

    public static String initials(String name) {
        if (name == null || name.trim().isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String second = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (first + second).toUpperCase(Locale.ROOT);
    }

    public static String firstName(String name) {
        if (name == null || name.trim().isEmpty()) return "";
        return name.trim().split("\\s+")[0];
    }
}
