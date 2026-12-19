package com.shayanalejandra.nouri.ui.restaurant.branches;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

/**
 * Compares a time with a branch's usual opening hours, for a posting's expiry date. Same rules as the
 * web's OpeningHours.cs. Every time here is Montreal time, like the hours, whatever the phone's zone.
 */
public final class OpeningHours {

    private OpeningHours() {}

    /** Every restaurant on Nouri is in Montreal (same zone as the backend). */
    public static final ZoneId ZONE = ZoneId.of("America/Montreal");

    /** A posting shorter than this isn't worth suggesting. */
    private static final int MIN_MINUTES = 30;

    /** The next time the branch closes, at least 30 minutes from now. Without hours: in about 3 hours. */
    @NonNull
    public static LocalDateTime nextClosing(@NonNull BranchResponse branch) {
        LocalDateTime now = LocalDateTime.now(ZONE);
        LocalDateTime earliest = now.plusMinutes(MIN_MINUTES);
        LocalDateTime next = null;
        // From yesterday, because it can still be open after midnight.
        for (int days = -1; days <= 7; days++) {
            LocalDate date = earliest.toLocalDate().plusDays(days);
            for (BranchResponse.WorkingHours hours : branch.getWorkingHours()) {
                LocalTime opens = BranchTexts.parseTime(hours.getStartTime());
                LocalTime closes = BranchTexts.parseTime(hours.getEndTime());
                if (opens == null || closes == null || !date.getDayOfWeek().name().equals(hours.getDayOfWeek())) continue;
                LocalDateTime closing = closingOn(date, opens, closes);
                if (!closing.isBefore(earliest) && (next == null || closing.isBefore(next))) next = closing;
            }
        }
        return next == null ? now.plusHours(3).truncatedTo(ChronoUnit.HOURS) : next;
    }

    /** True if the branch is usually open at this time, or if it has no hours to compare with. */
    public static boolean isOpenAt(@NonNull BranchResponse branch, @NonNull LocalDateTime time) {
        if (branch.getWorkingHours().isEmpty()) return true;
        for (BranchResponse.WorkingHours hours : branch.getWorkingHours()) {
            LocalTime opens = BranchTexts.parseTime(hours.getStartTime());
            LocalTime closes = BranchTexts.parseTime(hours.getEndTime());
            if (opens == null || closes == null) continue;
            // The day itself, or the night before when it closes after midnight.
            for (int days = -1; days <= 0; days++) {
                LocalDate date = time.toLocalDate().plusDays(days);
                if (!date.getDayOfWeek().name().equals(hours.getDayOfWeek())) continue;
                if (!time.isBefore(date.atTime(opens)) && !time.isAfter(closingOn(date, opens, closes))) return true;
            }
        }
        return false;
    }

    /** Closing before opening means after midnight, so the next day. */
    @NonNull
    private static LocalDateTime closingOn(@NonNull LocalDate date, @NonNull LocalTime opens,
                                           @NonNull LocalTime closes) {
        LocalDateTime closing = date.atTime(closes);
        return closes.isAfter(opens) ? closing : closing.plusDays(1);
    }
}
