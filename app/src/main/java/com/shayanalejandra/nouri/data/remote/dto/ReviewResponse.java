package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.Nullable;

/**
 * A review, as /api/reviews returns it. Field names must match the backend's ReviewResponse
 * JSON. Fields the app doesn't use yet (status, reply, dates) are left out; Gson skips them.
 */
public final class ReviewResponse {

    private String id;
    /** The order reviewed. */
    private String transactionId;
    private String restaurantId;
    private String branchId;
    private String label;
    private String description;
    private int score;

    @Nullable public String getId() { return id; }
    @Nullable public String getTransactionId() { return transactionId; }
    @Nullable public String getRestaurantId() { return restaurantId; }
    @Nullable public String getBranchId() { return branchId; }
    @Nullable public String getLabel() { return label; }
    @Nullable public String getDescription() { return description; }
    public int getScore() { return score; }
}
