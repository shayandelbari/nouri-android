package com.shayanalejandra.nouri.ui.restaurant.branches;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.data.restaurant.BranchStatus;
import com.shayanalejandra.nouri.ui.common.Formats;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** How a branch reads for its restaurant, in one place, so the list and the branch's page say the same. */
final class BranchTexts {

    private BranchTexts() {}

    /** Every restaurant on Nouri is in Montreal (same zone as the backend). */
    private static final ZoneId RESTAURANT_ZONE = ZoneId.of("America/Montreal");

    /** Today at the branch, whatever the phone's time zone. */
    @NonNull
    static DayOfWeek today() {
        return LocalDate.now(RESTAURANT_ZONE).getDayOfWeek();
    }

    /** "Monday", in the phone's language. */
    @NonNull
    static String dayName(@NonNull DayOfWeek day) {
        return day.getDisplayName(TextStyle.FULL, Locale.getDefault());
    }

    /** The usual hours of one day, "9:00 AM – 5:00 PM", or null when the branch is closed that day. */
    @Nullable
    static String hoursOn(@NonNull BranchResponse branch, @NonNull DayOfWeek day) {
        List<String> openings = new ArrayList<>();
        for (BranchResponse.WorkingHours hours : branch.getWorkingHours()) {
            LocalTime opens = parseTime(hours.getStartTime());
            LocalTime closes = parseTime(hours.getEndTime());
            if (!day.name().equals(hours.getDayOfWeek()) || opens == null || closes == null) continue;
            openings.add(Formats.localTime(opens) + " – " + Formats.localTime(closes));
        }
        return openings.isEmpty() ? null : String.join(", ", openings);
    }

    /** "21:30" -> 21:30, or null if it's missing or can't be read. */
    @Nullable
    static LocalTime parseTime(@Nullable String text) {
        if (text == null) return null;
        try {
            return LocalTime.parse(text);
        } catch (DateTimeException e) {
            return null;
        }
    }

    @StringRes
    static int status(@NonNull BranchStatus status) {
        switch (status) {
            case OPEN: return R.string.restaurant_branch_status_open;
            case TEMPORARILY_CLOSED: return R.string.restaurant_branch_status_paused;
            case CLOSED:
            default: return R.string.restaurant_branch_status_closed;
        }
    }

    @ColorRes
    static int statusColor(@NonNull BranchStatus status) {
        switch (status) {
            case OPEN: return R.color.primary;
            case TEMPORARILY_CLOSED: return R.color.warning;
            case CLOSED:
            default: return R.color.muted_foreground;
        }
    }
}
