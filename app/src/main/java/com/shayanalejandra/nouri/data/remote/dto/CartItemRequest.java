package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.NonNull;

/**
 * Body of POST /api/carts/me/items (add a posting) and PUT /api/carts/me/items (set its quantity).
 * Matches the backend's CartItemRequest. There's no branchId: the server reads it from the posting.
 */
public final class CartItemRequest {

    private final String postingId;
    /** For POST: how many to add. For PUT: the new quantity. At least 1. */
    private final int quantity;

    public CartItemRequest(@NonNull String postingId, int quantity) {
        this.postingId = postingId;
        this.quantity = quantity;
    }

    @NonNull public String getPostingId() { return postingId; }
    public int getQuantity() { return quantity; }
}
