package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.time.Instant;

/**
 * Body of POST /api/postings and PUT /api/postings/{id}. Matches the backend's PostingRequest.
 * No regular price: the server copies it from the food item.
 */
public final class PostingRequest {

    private final String foodItemId;
    /** Can't change once the posting is saved. */
    private final String branchId;
    /** Cents. */
    private final long price;
    private final int inventory;
    /** Null = no limit. */
    private final Integer maxPerOrder;
    /** ISO-8601 time: end of the pickup window. */
    private final String expiryDate;

    public PostingRequest(@NonNull String foodItemId, @NonNull String branchId, long price, int inventory,
                          @Nullable Integer maxPerOrder, @NonNull Instant expiryDate) {
        this.foodItemId = foodItemId;
        this.branchId = branchId;
        this.price = price;
        this.inventory = inventory;
        this.maxPerOrder = maxPerOrder;
        this.expiryDate = expiryDate.toString();
    }

    @NonNull public String getFoodItemId() { return foodItemId; }
    @NonNull public String getBranchId() { return branchId; }
    public long getPrice() { return price; }
    public int getInventory() { return inventory; }
    @Nullable public Integer getMaxPerOrder() { return maxPerOrder; }
    @NonNull public String getExpiryDate() { return expiryDate; }
}
