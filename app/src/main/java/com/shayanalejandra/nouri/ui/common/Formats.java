package com.shayanalejandra.nouri.ui.common;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.text.NumberFormat;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.FormatStyle;
import java.util.Currency;
import java.util.Locale;

/**
 * Turns the backend's raw values into text for the screen. Prices travel in cents (long), like
 * on the server, so nothing is lost to rounding; times travel as ISO-8601 strings.
 */
public final class Formats {

    private Formats() {}

    /** Every price on Nouri is in Canadian dollars (the backend's stripe.currency is "cad"). */
    private static final Currency CURRENCY = Currency.getInstance("CAD");

    /** 1250 -> "$12.50" (in the phone's language and number style). */
    @NonNull
    public static String price(long cents) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.getDefault());
        format.setCurrency(CURRENCY);
        return format.format(cents / 100.0);
    }

    /** "2026-12-17T23:30:00Z" -> "6:30 PM" in the phone's time zone, or null if it can't be read. */
    @Nullable
    public static String time(@Nullable String isoInstant) {
        if (isoInstant == null) return null;
        try {
            return DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
                    .withZone(ZoneId.systemDefault())
                    .format(Instant.parse(isoInstant));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * 21:30 -> "9:30 PM" in the phone's language. For times that are already local, like a
     * restaurant's opening hours ("HH:mm"), so no time zone is applied.
     */
    @NonNull
    public static String localTime(@NonNull LocalTime time) {
        return DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).format(time);
    }

    /** "2026-12-17T23:30:00Z" -> "Dec 17, 6:30 PM"-style date and time in the phone's zone, or null. */
    @Nullable
    public static String dateTime(@Nullable String isoInstant) {
        if (isoInstant == null) return null;
        try {
            return DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
                    .withZone(ZoneId.systemDefault())
                    .format(Instant.parse(isoInstant));
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
