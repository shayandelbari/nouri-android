package com.shayanalejandra.nouri.ui.restaurant.orders;

import android.content.Context;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.order.TransactionStatus;

import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;

/** How an order reads for a restaurant, in one place, so the list and the order's page say the same. */
final class OrderTexts {

    private OrderTexts() {}

    /** From here on, the time left is shown as a warning. Same as the web (pickup-countdown.js). */
    private static final int ALMOST_OVER = 10;

    /** ISO-8601 text -> Instant, or null if it's missing or can't be read. */
    @Nullable
    static Instant parse(@Nullable String isoInstant) {
        if (isoInstant == null) return null;
        try {
            return Instant.parse(isoInstant);
        } catch (DateTimeException e) {
            return null;
        }
    }

    /** Whole minutes until pickup ends, rounded up; 0 or less once it's over. Null if unknown. */
    @Nullable
    static Integer minutesLeft(@Nullable String pickupEnd) {
        Instant end = parse(pickupEnd);
        if (end == null) return null;
        return (int) Math.ceil(Duration.between(Instant.now(), end).getSeconds() / 60.0);
    }

    /** "12 minutes left", or that it's over. */
    @NonNull
    static String timeLeft(@NonNull Context context, int minutesLeft) {
        return minutesLeft <= 0
                ? context.getString(R.string.restaurant_order_time_over)
                : context.getResources().getQuantityString(
                        R.plurals.restaurant_order_minutes_left, minutesLeft, minutesLeft);
    }

    @ColorRes
    static int timeLeftColor(int minutesLeft) {
        return minutesLeft <= ALMOST_OVER ? R.color.warning : R.color.muted_foreground;
    }

    @StringRes
    static int status(@NonNull TransactionStatus status) {
        switch (status) {
            case PAID: return R.string.restaurant_order_status_paid;
            case PICKED_UP: return R.string.restaurant_order_status_picked_up;
            case CANCELLED: return R.string.restaurant_order_status_cancelled;
            case REFUNDED: return R.string.restaurant_order_status_refunded;
            case NO_SHOW: return R.string.restaurant_order_status_no_show;
            case PENDING_PAYMENT:
            default: return R.string.restaurant_order_status_pending;
        }
    }

    @ColorRes
    static int statusColor(@NonNull TransactionStatus status) {
        switch (status) {
            case PAID: return R.color.warning;
            case PICKED_UP: return R.color.primary;
            case CANCELLED:
            case REFUNDED: return R.color.destructive;
            default: return R.color.muted_foreground;
        }
    }
}
