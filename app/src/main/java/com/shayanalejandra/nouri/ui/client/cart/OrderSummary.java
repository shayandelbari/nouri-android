package com.shayanalejandra.nouri.ui.client.cart;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.order.PickupLimit;
import com.shayanalejandra.nouri.data.order.TransactionStatus;
import com.shayanalejandra.nouri.data.remote.dto.TransactionResponse;

import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;

/**
 * The order placed from the cart, as the cart screen shows it: waiting for payment (Pay or
 * Cancel), or paid (the pickup code). Built from a TransactionResponse.
 */
public final class OrderSummary {

    /**
     * How long a paid order can usually be picked up. Same value as the backend's orders.pickup-window
     * (application.yaml): keep both in sync. Less time left than this before the latest pickup: heads-up.
     */
    private static final Duration PICKUP_WINDOW = Duration.ofMinutes(30);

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
    /** ISO-8601 time. Paid: the order must be picked up before it. Not paid: the latest pickup. */
    @Nullable public final String pickupEnd;
    /**
     * Not paid yet and less than the usual 30 minutes left to pick it up: why (the food expires or the
     * branch closes at pickupEnd), for a heads-up before paying. Null otherwise.
     */
    @Nullable public final PickupLimit shortPickup;

    private OrderSummary(@NonNull String id, @Nullable String restaurantName,
                         @Nullable String branchName, long subtotal, long taxesAndFees, long total,
                         @NonNull TransactionStatus status, @Nullable String pickupCode,
                         @Nullable String pickupEnd, @Nullable PickupLimit shortPickup) {
        this.id = id;
        this.restaurantName = restaurantName;
        this.branchName = branchName;
        this.subtotal = subtotal;
        this.taxesAndFees = taxesAndFees;
        this.total = total;
        this.status = status;
        this.pickupCode = pickupCode;
        this.pickupEnd = pickupEnd;
        this.shortPickup = shortPickup;
    }

    /** Null if the response is missing its id or status (nothing could be done with it). */
    @Nullable
    static OrderSummary from(@NonNull TransactionResponse order) {
        if (order.getId() == null || order.getStatus() == null) return null;
        return new OrderSummary(order.getId(), order.getRestaurantName(), order.getBranchName(),
                order.getSubtotal(), order.getGst() + order.getQst() + order.getPlatformFee(),
                order.getTotal(), order.getStatus(), order.getPickupCode(), order.getPickupEnd(),
                shortPickup(order));
    }

    /** Help function: the limit, if the order isn't paid and pickupEnd is less than PICKUP_WINDOW away. */
    @Nullable
    private static PickupLimit shortPickup(@NonNull TransactionResponse order) {
        if (order.getStatus() != TransactionStatus.PENDING_PAYMENT || order.getPickupEnd() == null
                || order.getPickupLimit() == null) return null;
        try {
            Instant latest = Instant.parse(order.getPickupEnd());
            return Instant.now().plus(PICKUP_WINDOW).isAfter(latest) ? order.getPickupLimit() : null;
        } catch (DateTimeException e) {
            return null;
        }
    }

    /** The same order with another status (e.g. PAID once Stripe's sheet reports success). */
    @NonNull
    OrderSummary withStatus(@NonNull TransactionStatus status) {
        // Once paid, the server sets the real pickup time; until it's loaded, there's none to show.
        boolean stillUnpaid = status == TransactionStatus.PENDING_PAYMENT;
        return new OrderSummary(id, restaurantName, branchName, subtotal, taxesAndFees, total,
                status, pickupCode, stillUnpaid ? pickupEnd : null, stillUnpaid ? shortPickup : null);
    }
}
