package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.restaurant.BranchStatus;
import com.shayanalejandra.nouri.data.shared.Location;

import java.util.Collections;
import java.util.List;

/**
 * One location of a restaurant, where its food is picked up. What GET /api/branches/restaurant/{id}
 * and GET /api/branches/{id} return. Field names must match the backend's BranchResponse JSON.
 * The hours are sent as the restaurant stored them: "HH:mm" and "yyyy-MM-dd", in the restaurant's
 * local time (Montreal). The Home tab reads them to show when the branch closes (BranchHours).
 */
public final class BranchResponse {

    private String id;
    private String restaurantId;
    /** Copied from the restaurant when the branch was created. */
    private String restaurantName;
    private String name;
    private Location location;
    private String phone;
    private BranchStatus status;
    /** The usual hours, one entry per day of the week (a day can have several). Null if never set. */
    private List<WorkingHours> workingHours;
    /** Days that differ from the usual hours (holidays...): closed, or other hours. Null if none. */
    private List<SpecialHours> specialHours;

    @Nullable public String getId() { return id; }
    @Nullable public String getRestaurantId() { return restaurantId; }
    @Nullable public String getRestaurantName() { return restaurantName; }
    @Nullable public String getName() { return name; }
    @Nullable public Location getLocation() { return location; }
    @Nullable public String getPhone() { return phone; }
    @Nullable public BranchStatus getStatus() { return status; }

    @NonNull
    public List<WorkingHours> getWorkingHours() {
        return workingHours == null ? Collections.emptyList() : workingHours;
    }

    @NonNull
    public List<SpecialHours> getSpecialHours() {
        return specialHours == null ? Collections.emptyList() : specialHours;
    }

    /**
     * The usual opening hours for one day of the week (the backend's WorkingHours).
     * dayOfWeek is kept as text ("MONDAY") and read with java.time.DayOfWeek.valueOf where it's used.
     */
    public static final class WorkingHours {
        private String dayOfWeek;
        /** "HH:mm". */
        private String startTime;
        /** "HH:mm". Earlier than startTime = closes after midnight. */
        private String endTime;
        /** "yyyy-MM-dd", or null: these hours apply from / until that date. */
        private String validStartDate;
        private String validEndDate;

        @Nullable public String getDayOfWeek() { return dayOfWeek; }
        @Nullable public String getStartTime() { return startTime; }
        @Nullable public String getEndTime() { return endTime; }
        @Nullable public String getValidStartDate() { return validStartDate; }
        @Nullable public String getValidEndDate() { return validEndDate; }
    }

    /** One date with other hours than usual, or closed (the backend's SpecialHours). */
    public static final class SpecialHours {
        /** "yyyy-MM-dd". */
        private String date;
        private boolean closed;
        /** "HH:mm", null when closed. */
        private String startTime;
        private String endTime;
        private String reason;

        @Nullable public String getDate() { return date; }
        public boolean isClosed() { return closed; }
        @Nullable public String getStartTime() { return startTime; }
        @Nullable public String getEndTime() { return endTime; }
        @Nullable public String getReason() { return reason; }
    }
}
