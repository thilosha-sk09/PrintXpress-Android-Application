package com.printxpress.app.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Small helpers so dates are stored one way (ISO text) and shown another (dd MMM yyyy). */
public final class DateUtils {

    private static final DateTimeFormatter SHOW_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.ENGLISH);
    private static final DateTimeFormatter SHOW_STAMP = DateTimeFormatter.ofPattern("dd MMM, h:mm a", Locale.ENGLISH);

    private DateUtils() { }

    public static LocalDate today() {
        return LocalDate.now();
    }

    public static String toDb(LocalDate date) {
        return date.toString();
    }

    public static LocalDate fromDb(String iso) {
        try {
            return LocalDate.parse(iso);
        } catch (DateTimeParseException | NullPointerException e) {
            return null;
        }
    }

    public static String showDate(String iso) {
        LocalDate d = fromDb(iso);
        return d == null ? "-" : d.format(SHOW_DATE);
    }

    public static String showDate(LocalDate date) {
        return date == null ? "-" : date.format(SHOW_DATE);
    }

    public static String nowStamp() {
        return LocalDateTime.now().format(STAMP);
    }

    public static String showStamp(String stamp) {
        try {
            return LocalDateTime.parse(stamp, STAMP).format(SHOW_STAMP);
        } catch (DateTimeParseException | NullPointerException e) {
            return stamp == null ? "" : stamp;
        }
    }

    public static String daysFromNow(int days) {
        return LocalDate.now().plusDays(days).toString();
    }
}
