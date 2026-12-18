package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.Nullable;

/**
 * One of the client's favorite places, as GET /api/favorites returns it. A favorite is a branch
 * (one location of a restaurant). Matches the backend's FavoriteResponse JSON.
 */
public final class FavoriteResponse {

    private String branchId;
    private String restaurantId;
    /** Null if the branch no longer exists. */
    private String branchName;
    /** Null if the branch no longer exists. */
    private String restaurantName;

    @Nullable public String getBranchId() { return branchId; }
    @Nullable public String getRestaurantId() { return restaurantId; }
    @Nullable public String getBranchName() { return branchName; }
    @Nullable public String getRestaurantName() { return restaurantName; }
}
