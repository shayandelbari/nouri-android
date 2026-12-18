package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.List;

/**
 * The client's cart, as the /api/carts/me endpoints return it. Matches the backend's CartResponse.
 * A cart only holds food from ONE branch (the first item decides it). The server stores no prices
 * in the cart: every line comes with the posting's price as it is right now.
 */
public final class CartResponse {

    /** Same as the client's uid. */
    private String id;
    /** The branch every item comes from. */
    private String branchId;
    private List<CartLine> items;
    /** Cents. Only counts the lines that can still be bought (available). Taxes are added at checkout. */
    private long subtotal;

    @Nullable public String getId() { return id; }
    @Nullable public String getBranchId() { return branchId; }
    public long getSubtotal() { return subtotal; }

    /** Never null. */
    @NonNull
    public List<CartLine> getItems() {
        return items == null ? Collections.emptyList() : items;
    }

    /** One line of the cart (backend: CartResponse.CartLine). */
    public static final class CartLine {

        private String postingId;
        /** Null if the posting no longer exists. */
        private String foodName;
        /** Cents, per unit. */
        private long price;
        private int quantity;
        /** Cents: price * quantity. */
        private long lineTotal;
        /** False if the posting sold out, expired or was cancelled since it was added. */
        private boolean available;

        @Nullable public String getPostingId() { return postingId; }
        @Nullable public String getFoodName() { return foodName; }
        public long getPrice() { return price; }
        public int getQuantity() { return quantity; }
        public long getLineTotal() { return lineTotal; }
        public boolean isAvailable() { return available; }
    }
}
