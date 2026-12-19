package com.shayanalejandra.nouri.ui.restaurant.branches;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** One day's row in the branch form. Immutable. The times only count when it's open. */
public final class DayHours {

    private static final LocalTime USUAL_OPENING = LocalTime.of(9, 0);
    private static final LocalTime USUAL_CLOSING = LocalTime.of(17, 0);

    @NonNull public final DayOfWeek day;
    public final boolean open;
    @NonNull public final LocalTime opens;
    /** Before opens = after midnight. */
    @NonNull public final LocalTime closes;

    private DayHours(@NonNull DayOfWeek day, boolean open, @NonNull LocalTime opens, @NonNull LocalTime closes) {
        this.day = day;
        this.open = open;
        this.opens = opens;
        this.closes = closes;
    }

    /** A new branch: common hours, so there's less to fill in. Monday first. */
    @NonNull
    static List<DayHours> usualWeek() {
        List<DayHours> week = new ArrayList<>(7);
        for (DayOfWeek day : DayOfWeek.values()) {
            boolean weekend = day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
            week.add(new DayHours(day, !weekend, USUAL_OPENING, USUAL_CLOSING));
        }
        return week;
    }

    /** A saved branch's week. A day without hours is closed, with the usual times ready for when it's switched on. */
    @NonNull
    static List<DayHours> weekOf(@NonNull BranchResponse branch) {
        List<DayHours> week = new ArrayList<>(7);
        for (DayOfWeek day : DayOfWeek.values()) {
            DayHours row = new DayHours(day, false, USUAL_OPENING, USUAL_CLOSING);
            for (BranchResponse.WorkingHours hours : branch.getWorkingHours()) {
                LocalTime opens = BranchTexts.parseTime(hours.getStartTime());
                LocalTime closes = BranchTexts.parseTime(hours.getEndTime());
                if (day.name().equals(hours.getDayOfWeek()) && opens != null && closes != null) {
                    row = new DayHours(day, true, opens, closes);
                    break;
                }
            }
            week.add(row);
        }
        return week;
    }

    @NonNull
    DayHours withOpen(boolean open) {
        return new DayHours(day, open, opens, closes);
    }

    @NonNull
    DayHours withOpens(@NonNull LocalTime opens) {
        return new DayHours(day, open, opens, closes);
    }

    @NonNull
    DayHours withCloses(@NonNull LocalTime closes) {
        return new DayHours(day, open, opens, closes);
    }
}
