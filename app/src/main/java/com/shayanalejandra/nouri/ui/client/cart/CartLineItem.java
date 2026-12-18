package com.shayanalejandra.nouri.ui.client.cart;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

/** One row of the cart screen, ready to draw. Built by ClientCartViewModel from a CartResponse line. */
public final class CartLineItem {

    @NonNull public final String postingId;
    /** Null if the posting no longer exists (the row then says it's unavailable). */
    @Nullable public final String foodName;
    /** Cents, per unit, as the posting costs right now. */
    public final long price;
    public final int quantity;
    /** Cents: price * quantity. */
    public final long lineTotal;
    /** False if it sold out, expired or was cancelled: it's not counted and checkout would fail. */
    public final boolean available;

    CartLineItem(@NonNull String postingId, @Nullable String foodName, long price, int quantity,
                 long lineTotal, boolean available) {
        this.postingId = postingId;
        this.foodName = foodName;
        this.price = price;
        this.quantity = quantity;
        this.lineTotal = lineTotal;
        this.available = available;
    }

    /** Same content: the row doesn't need redrawing (used by CartLineAdapter's DiffUtil). */
    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof CartLineItem)) return false;
        CartLineItem other = (CartLineItem) o;
        return postingId.equals(other.postingId) && Objects.equals(foodName, other.foodName)
                && price == other.price && quantity == other.quantity
                && lineTotal == other.lineTotal && available == other.available;
    }

    @Override
    public int hashCode() {
        return Objects.hash(postingId, foodName, price, quantity, lineTotal, available);
    }
}
