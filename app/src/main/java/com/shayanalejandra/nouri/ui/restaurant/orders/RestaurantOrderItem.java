package com.shayanalejandra.nouri.ui.restaurant.orders;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.order.TransactionStatus;
import com.shayanalejandra.nouri.data.remote.dto.TransactionResponse;

import java.util.Objects;

/** One row of the restaurant's Orders tab, ready to draw. Built with {@link #from}. */
public final class RestaurantOrderItem {

    @NonNull public final String id;
    /** What to hand over, one "2 × Bagel" per line. */
    @NonNull public final String itemsText;
    @Nullable public final String branchName;
    /** Cents. */
    public final long total;
    @NonNull public final TransactionStatus status;
    /** ISO-8601 times. */
    @Nullable public final String pickupEnd;
    @Nullable public final String paidAt;
    /** Until pickup ends, while it's waiting; null once the order is over. */
    @Nullable public final Integer minutesLeft;

    private RestaurantOrderItem(@NonNull String id, @NonNull String itemsText, @Nullable String branchName,
                                long total, @NonNull TransactionStatus status, @Nullable String pickupEnd,
                                @Nullable String paidAt, @Nullable Integer minutesLeft) {
        this.id = id;
        this.itemsText = itemsText;
        this.branchName = branchName;
        this.total = total;
        this.status = status;
        this.pickupEnd = pickupEnd;
        this.paidAt = paidAt;
        this.minutesLeft = minutesLeft;
    }

    /** The order must have an id and a status (the ViewModel leaves the others out). */
    @NonNull
    static RestaurantOrderItem from(@NonNull TransactionResponse order) {
        StringBuilder items = new StringBuilder();
        for (TransactionResponse.TransactionLine line : order.getItems()) {
            if (items.length() > 0) items.append('\n');
            items.append(line.getQuantity()).append(" × ").append(line.getItemName());
        }
        return new RestaurantOrderItem(Objects.requireNonNull(order.getId()), items.toString(),
                order.getBranchName(), order.getTotal(), Objects.requireNonNull(order.getStatus()),
                order.getPickupEnd(), order.getPaidAt(),
                order.getStatus() == TransactionStatus.PAID ? OrderTexts.minutesLeft(order.getPickupEnd()) : null);
    }

    /** Same content: the row doesn't need redrawing (used by RestaurantOrderAdapter's DiffUtil). */
    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof RestaurantOrderItem)) return false;
        RestaurantOrderItem other = (RestaurantOrderItem) o;
        return id.equals(other.id) && itemsText.equals(other.itemsText) && total == other.total
                && status == other.status && Objects.equals(branchName, other.branchName)
                && Objects.equals(pickupEnd, other.pickupEnd) && Objects.equals(paidAt, other.paidAt)
                && Objects.equals(minutesLeft, other.minutesLeft);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, itemsText, branchName, total, status, pickupEnd, paidAt, minutesLeft);
    }
}
