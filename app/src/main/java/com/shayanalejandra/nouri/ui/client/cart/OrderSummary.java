package com.shayanalejandra.nouri.ui.client.cart;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.order.TransactionStatus;
import com.shayanalejandra.nouri.data.remote.dto.TransactionResponse;

/**
 * The order placed from the cart, as the cart screen shows it: waiting for payment (Pay or
 * Cancel), or paid (the pickup code). Built from a TransactionResponse.
 */
public final class OrderSummary {

    @NonNull public final String id;
    @Nullable public final String restaurantName;
    @Nullable public final String branchName;
    /** Cents. */
    public final long subtotal;
    /** Cents: GST + QST + the platform fee, everything checkout added to the subtotal. */
    public final long taxesAndFees;
    /** Cents: what the client pays. */
    public final long total;
    @NonNull public final TransactionStatus status;
    @Nullable public final String pickupCode;
    /** ISO-8601 time: the order must be picked up before it. */
    @Nullable public final String pickupEnd;

    private OrderSummary(@NonNull String id, @Nullable String restaurantName,
                         @Nullable String branchName, long subtotal, long taxesAndFees, long total,
                         @NonNull TransactionStatus status, @Nullable String pickupCode,
                         @Nullable String pickupEnd) {
        this.id = id;
        this.restaurantName = restaurantName;
        this.branchName = branchName;
        this.subtotal = subtotal;
        this.taxesAndFees = taxesAndFees;
        this.total = total;
        this.status = status;
        this.pickupCode = pickupCode;
        this.pickupEnd = pickupEnd;
    }

    /** Null if the response is missing its id or status (nothing could be done with it). */
    @Nullable
    static OrderSummary from(@NonNull TransactionResponse order) {
        if (order.getId() == null || order.getStatus() == null) return null;
        return new OrderSummary(order.getId(), order.getRestaurantName(), order.getBranchName(),
                order.getSubtotal(), order.getGst() + order.getQst() + order.getPlatformFee(),
                order.getTotal(), order.getStatus(), order.getPickupCode(), order.getPickupEnd());
    }

    /** The same order with another status (e.g. PAID once Stripe's sheet reports success). */
    @NonNull
    OrderSummary withStatus(@NonNull TransactionStatus status) {
        return new OrderSummary(id, restaurantName, branchName, subtotal, taxesAndFees, total,
                status, pickupCode, pickupEnd);
    }
}
