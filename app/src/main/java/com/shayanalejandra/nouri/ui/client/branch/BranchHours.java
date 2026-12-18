package com.shayanalejandra.nouri.ui.client.branch;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.data.restaurant.BranchStatus;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Objects;

/**
 * Reads a branch's opening hours (BranchResponse.workingHours / specialHours) to say when it closes
 * today. Shared like PostingRules; used by the Home tab under each food ("Closes at 9:00 PM").
 *
 * The hours are stored in the restaurant's local time, so "today" is today in Montreal (the
 * backend's zone, see FavoriteNotifications), not in the phone's zone.
 */
public final class BranchHours {

    private BranchHours() {}

    /** Every restaurant on Nouri is in Montreal (same zone as the backend). */
    private static final ZoneId RESTAURANT_ZONE = ZoneId.of("America/Montreal");

    /** A branch's hours for today: closed all day, or open until closesAt. */
    public static final class Today {

        /** Closed all day (a special day, paused, or no hours for this weekday). */
        public final boolean closed;
        /** When it closes today, in the restaurant's local time. Null when closed. */
        @Nullable public final LocalTime closesAt;

        private Today(boolean closed, @Nullable LocalTime closesAt) {
            this.closed = closed;
            this.closesAt = closesAt;
        }

        @Override
        public boolean equals(@Nullable Object o) {
            if (this == o) return true;
            if (!(o instanceof Today)) return false;
            Today other = (Today) o;
            return closed == other.closed && Objects.equals(closesAt, other.closesAt);
        }

        @Override
        public int hashCode() {
            return Objects.hash(closed, closesAt);
        }
    }

    /**
     * Today's hours of this branch, or null if it has none set (nothing to show).
     * In order: paused branch = closed; a special day for today wins over the usual hours; else the
     * usual hours of today's weekday that are valid today. With several shifts, the latest end counts.
     * A shift that started yesterday and ends after midnight isn't looked at.
     */
    @Nullable
    public static Today today(@NonNull BranchResponse branch) {
        if (branch.getStatus() == BranchStatus.TEMPORARILY_CLOSED) return new Today(true, null);
        LocalDate date = LocalDate.now(RESTAURANT_ZONE);

        // 1. A special day (holiday, event...) replaces the usual hours.
        for (BranchResponse.SpecialHours special : branch.getSpecialHours()) {
            if (!date.toString().equals(special.getDate())) continue;
            if (special.isClosed()) return new Today(true, null);
            LocalTime end = parseTime(special.getEndTime());
            return end == null ? null : new Today(false, end);
        }

        // 2. The usual hours. None at all = the restaurant never set them: show nothing.
        if (branch.getWorkingHours().isEmpty()) return null;
        LocalTime latestEnd = null;
        int latestMinutes = -1;
        for (BranchResponse.WorkingHours hours : branch.getWorkingHours()) {
            if (!isToday(hours, date)) continue;
            LocalTime start = parseTime(hours.getStartTime());
            LocalTime end = parseTime(hours.getEndTime());
            if (start == null || end == null) continue;
            // Minutes since today's midnight; an end before the start is after midnight (+24 h).
            int minutes = end.toSecondOfDay() / 60 + (end.isBefore(start) ? 24 * 60 : 0);
            if (minutes > latestMinutes) {
                latestMinutes = minutes;
                latestEnd = end;
            }
        }
        // Hours are set, but none for today: closed today.
        return latestEnd == null ? new Today(true, null) : new Today(false, latestEnd);
    }

    /** Help function: these hours are for this date's weekday and valid on this date. */
    private static boolean isToday(@NonNull BranchResponse.WorkingHours hours, @NonNull LocalDate date) {
        DayOfWeek day;
        try {
            day = hours.getDayOfWeek() == null ? null : DayOfWeek.valueOf(hours.getDayOfWeek());
        } catch (IllegalArgumentException e) {
            return false;
        }
        if (day != date.getDayOfWeek()) return false;
        LocalDate from = parseDate(hours.getValidStartDate());
        LocalDate until = parseDate(hours.getValidEndDate());
        return (from == null || !date.isBefore(from)) && (until == null || !date.isAfter(until));
    }

    /** Help function: "21:30" -> 21:30, or null if missing or unreadable. */
    @Nullable
    private static LocalTime parseTime(@Nullable String text) {
        if (text == null) return null;
        try {
            return LocalTime.parse(text);
        } catch (DateTimeException e) {
            return null;
        }
    }

    /** Help function: "2026-12-18" -> the date, or null if missing or unreadable (= no limit). */
    @Nullable
    private static LocalDate parseDate(@Nullable String text) {
        if (text == null) return null;
        try {
            return LocalDate.parse(text);
        } catch (DateTimeException e) {
            return null;
        }
    }
}
