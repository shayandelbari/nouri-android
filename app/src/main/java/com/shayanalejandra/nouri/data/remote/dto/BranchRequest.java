package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

/**
 * Body of POST /api/branches and PUT /api/branches/{id}. Matches the backend's BranchRequest.
 * No name, coordinates or status: the server finds the address on the map and names the branch after
 * its neighbourhood, and the status has its own endpoints. Gson leaves null fields out of the JSON.
 */
public final class BranchRequest {

    private final Address location;
    private final String phone;
    /** Only the days it's open: a day without hours is a closed day. */
    private final List<OpenDay> workingHours;
    /** Sent back as they came: PUT replaces everything, and the form doesn't show them. */
    private final List<BranchResponse.SpecialHours> specialHours;

    public BranchRequest(@NonNull String address, @Nullable String phone, @NonNull List<OpenDay> workingHours,
                         @NonNull List<BranchResponse.SpecialHours> specialHours) {
        this.location = new Address(address);
        this.phone = phone;
        this.workingHours = workingHours;
        this.specialHours = specialHours;
    }

    @NonNull public String getAddress() { return location.address; }
    @Nullable public String getPhone() { return phone; }
    @NonNull public List<OpenDay> getWorkingHours() { return workingHours; }
    @NonNull public List<BranchResponse.SpecialHours> getSpecialHours() { return specialHours; }

    /** The backend's LocationRequest. */
    private static final class Address {
        private final String address;

        Address(@NonNull String address) {
            this.address = address;
        }
    }

    /** The backend's WorkingHoursRequest. Closing before opening means after midnight. */
    public static final class OpenDay {
        /** "MONDAY". */
        private final String dayOfWeek;
        /** "HH:mm". */
        private final String startTime;
        private final String endTime;

        public OpenDay(@NonNull DayOfWeek day, @NonNull LocalTime opens, @NonNull LocalTime closes) {
            this.dayOfWeek = day.name();
            this.startTime = opens.toString();
            this.endTime = closes.toString();
        }

        @NonNull public String getDayOfWeek() { return dayOfWeek; }
        @NonNull public String getStartTime() { return startTime; }
        @NonNull public String getEndTime() { return endTime; }
    }
}
