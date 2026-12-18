package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.restaurant.BranchStatus;
import com.shayanalejandra.nouri.data.shared.Location;

/**
 * One location of a restaurant, where its food is picked up. What GET /api/branches/restaurant/{id}
 * and GET /api/branches/{id} return. Field names must match the backend's BranchResponse JSON.
 * The backend also sends workingHours and specialHours; the app doesn't show them yet, so they're
 * left out here (Gson skips JSON keys that have no field).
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

    @Nullable public String getId() { return id; }
    @Nullable public String getRestaurantId() { return restaurantId; }
    @Nullable public String getRestaurantName() { return restaurantName; }
    @Nullable public String getName() { return name; }
    @Nullable public Location getLocation() { return location; }
    @Nullable public String getPhone() { return phone; }
    @Nullable public BranchStatus getStatus() { return status; }
}
