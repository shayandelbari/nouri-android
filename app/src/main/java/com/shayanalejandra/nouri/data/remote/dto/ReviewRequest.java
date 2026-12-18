package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Body of POST /api/reviews. Matches the backend's ReviewRequest. There's no restaurantId or
 * branchId: the server copies them from the order.
 */
public final class ReviewRequest {

    /** The order reviewed; also the review's id on the server (one review per order). */
    private final String transactionId;
    /** A short title, e.g. "Great value". Required. */
    private final String label;
    /** Optional longer comment. */
    private final String description;
    /** 1 to 5 stars. */
    private final int score;

    public ReviewRequest(@NonNull String transactionId, @NonNull String label,
                         @Nullable String description, int score) {
        this.transactionId = transactionId;
        this.label = label;
        this.description = description;
        this.score = score;
    }

    @NonNull public String getTransactionId() { return transactionId; }
    @NonNull public String getLabel() { return label; }
    @Nullable public String getDescription() { return description; }
    public int getScore() { return score; }
}
