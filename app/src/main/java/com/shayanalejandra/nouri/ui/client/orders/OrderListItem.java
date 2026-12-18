package com.shayanalejandra.nouri.ui.client.orders;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.order.TransactionStatus;

import java.util.Objects;

/** One row of the Orders tab, ready to draw. Built by the ViewModel from a TransactionResponse. */
public final class OrderListItem {

    @NonNull public final String id;
    @Nullable public final String restaurantName;
    @Nullable public final String branchName;
    /** What was ordered, one "2 × Bagel" per line. Empty if the server sent no items. */
    @NonNull public final String itemsText;
    /** Cents: what the client paid (or has to pay). */
    public final long total;
    @NonNull public final TransactionStatus status;
    /** Only shown while the order is PAID (waiting to be picked up). */
    @Nullable public final String pickupCode;
    /** ISO-8601 time: the order must be picked up before it. */
    @Nullable public final String pickupEnd;
    /** ISO-8601 time the order was placed. */
    @Nullable public final String createdAt;
    /** Show "Review": picked up and not reviewed yet (the server enforces the same rule). */
    public final boolean canReview;
    /** Show "Report": same rule as Review, picked up and not reported yet. */
    public final boolean canReport;
    /**
     * Paid, not picked up, and pickup closes within the reminder window (15 min, like the backend's
     * pickup reminder): the card warns "Pickup closes soon". Worked out when the tab loaded.
     */
    public final boolean pickupSoon;

    OrderListItem(@NonNull String id, @Nullable String restaurantName, @Nullable String branchName, @NonNull String itemsText, long total,
                  @NonNull TransactionStatus status, @Nullable String pickupCode,
                  @Nullable String pickupEnd, @Nullable String createdAt, boolean canReview,
                  boolean canReport, boolean pickupSoon) {
        this.id = id;
        this.restaurantName = restaurantName;
        this.branchName = branchName;
        this.itemsText = itemsText;
        this.total = total;
        this.status = status;
        this.pickupCode = pickupCode;
        this.pickupEnd = pickupEnd;
        this.createdAt = createdAt;
        this.canReview = canReview;
        this.canReport = canReport;
        this.pickupSoon = pickupSoon;
    }

    /** In progress: waiting for payment, or paid and waiting to be picked up. */
    public boolean isActive() {
        return status == TransactionStatus.PENDING_PAYMENT || status == TransactionStatus.PAID;
    }

    /** Same content: the row doesn't need redrawing (used by OrderAdapter's DiffUtil). */
    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderListItem)) return false;
        OrderListItem other = (OrderListItem) o;
        return id.equals(other.id)
                && total == other.total
                && status == other.status
                && canReview == other.canReview
                && canReport == other.canReport
                && pickupSoon == other.pickupSoon
                && Objects.equals(restaurantName, other.restaurantName)
                && Objects.equals(branchName, other.branchName)
                && itemsText.equals(other.itemsText)
                && Objects.equals(pickupCode, other.pickupCode)
                && Objects.equals(pickupEnd, other.pickupEnd)
                && Objects.equals(createdAt, other.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, restaurantName, branchName, itemsText, total, status,
                pickupCode, pickupEnd, createdAt, canReview, canReport, pickupSoon);
    }
}
