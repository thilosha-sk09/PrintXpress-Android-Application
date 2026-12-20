package com.printxpress.app.util;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * All input rules in one place. Every check returns an error message,
 * or null when the value is fine - that way the screens just do
 * {@code layout.setError(Validator.checkEmail(text))}.
 * Kept free of Android classes so it can be unit tested on the JVM.
 */
public final class Validator {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern NAME = Pattern.compile("^\\p{L}[\\p{L} .'-]{1,49}$");
    private static final Pattern MOBILE = Pattern.compile("^07\\d{8}$");
    private static final Pattern POSTAL = Pattern.compile("^\\d{5}$");
    private static final Pattern HAS_LETTER = Pattern.compile(".*[A-Za-z].*");
    private static final Pattern HAS_DIGIT = Pattern.compile(".*\\d.*");

    private Validator() { }

    public static boolean isEmail(String value) {
        return value != null && EMAIL.matcher(value.trim()).matches();
    }

    public static boolean isPhone(String value) {
        return MOBILE.matcher(normalizePhone(value)).matches();
    }

    /** Turns +94 77 123 4567 / 94771234567 / 077-123-4567 into 0771234567. */
    public static String normalizePhone(String raw) {
        if (raw == null) return "";
        String p = raw.replaceAll("[\\s-]", "");
        if (p.startsWith("+94")) {
            p = "0" + p.substring(3);
        } else if (p.startsWith("94") && p.length() == 11) {
            p = "0" + p.substring(2);
        }
        return p;
    }

    public static String checkName(String value) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) return "Please enter your name";
        if (v.length() < 3) return "Name is too short";
        if (!NAME.matcher(v).matches()) return "Use letters only (max 50 characters)";
        return null;
    }

    public static String checkEmail(String value, boolean required) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) return required ? "Please enter your email" : null;
        return isEmail(v) ? null : "Enter a valid email, e.g. name@example.com";
    }

    public static String checkPhone(String value, boolean required) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) return required ? "Please enter your phone number" : null;
        return isPhone(v) ? null : "Enter a valid mobile number, e.g. 0771234567";
    }

    public static String checkPassword(String value) {
        String v = value == null ? "" : value;
        if (v.isEmpty()) return "Please enter a password";
        if (v.length() < 8) return "Use at least 8 characters";
        if (v.contains(" ")) return "Password cannot contain spaces";
        if (!HAS_LETTER.matcher(v).matches() || !HAS_DIGIT.matcher(v).matches()) {
            return "Include at least one letter and one number";
        }
        return null;
    }

    public static String checkPasswordMatch(String password, String confirm) {
        return password != null && password.equals(confirm) ? null : "Passwords do not match";
    }

    public static String checkQuantity(String value, int min, int max) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) return "Enter a quantity";
        int qty;
        try {
            qty = Integer.parseInt(v);
        } catch (NumberFormatException e) {
            return "Quantity must be a whole number";
        }
        if (qty < min) return "Minimum order is " + min;
        if (qty > max) return "Maximum per order is " + max;
        return null;
    }

    public static String checkRequired(String value, String fieldName) {
        return value == null || value.trim().isEmpty() ? "Please enter " + fieldName : null;
    }

    public static String checkAddressLine(String value) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) return "Please enter the street address";
        if (v.length() < 5) return "Address looks too short";
        if (v.length() > 100) return "Address is too long";
        return null;
    }

    public static String checkPostalCode(String value) {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) return "Please enter the postal code";
        return POSTAL.matcher(v).matches() ? null : "Postal code must be 5 digits";
    }

    public static String checkCustomText(String value, int maxLength) {
        if (value != null && value.trim().length() > maxLength) {
            return "Keep it under " + maxLength + " characters";
        }
        return null;
    }

    public static String checkScheduleDate(LocalDate chosen, LocalDate earliest, LocalDate latest) {
        if (chosen == null) return "Please choose a date";
        if (chosen.isBefore(earliest)) return "Earliest available date is " + earliest;
        if (chosen.isAfter(latest)) return "Orders can be scheduled up to " + latest;
        return null;
    }
}
