package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.order.PickupLimit;
import com.shayanalejandra.nouri.data.order.TransactionStatus;

import java.util.Collections;
import java.util.List;

/**
 * An order (backend: a transaction), as checkout and the /api/transactions endpoints return it.
 * Field names must match the backend's TransactionResponse JSON. The names and prices are copies
 * made at checkout, so they don't change afterwards. Fields the app doesn't use are left
 * out; Gson skips them.
 */
public final class TransactionResponse {

    private String id;
    private String branchId;
    private String restaurantName;
    private String branchName;
    /** What was ordered, copied at checkout. */
    private List<TransactionLine> items;
    /** All amounts in cents. total = subtotal + gst + qst + platformFee. */
    private long subtotal;
    private long gst;
    private long qst;
    private long platformFee;
    private long total;
    private TransactionStatus status;
    /** The code the client gives at pickup. Only sent to the client who placed the order. */
    private String pickupCode;
    /**
     * ISO-8601 time. Paid: the order must be picked up before it (30 minutes after payment, or sooner).
     * Not paid yet: the latest it could be picked up (the food expires or the branch closes).
     */
    private String pickupEnd;
    /** What sets the latest pickup: the food's expiry or the branch's closing time. */
    private PickupLimit pickupLimit;
    /** Cents given back to the client; 0 until a refund went through. */
    private long refundedAmount;
    /** ISO-8601 times; null for what hasn't happened. */
    private String paidAt;
    private String pickedUpAt;
    private String cancelledAt;
    private String cancellationReason;
    private String createdAt;

    @Nullable public String getId() { return id; }
    @Nullable public String getBranchId() { return branchId; }
    @Nullable public String getRestaurantName() { return restaurantName; }
    @Nullable public String getBranchName() { return branchName; }
    public long getSubtotal() { return subtotal; }
    public long getGst() { return gst; }
    public long getQst() { return qst; }
    public long getPlatformFee() { return platformFee; }
    public long getTotal() { return total; }
    @Nullable public TransactionStatus getStatus() { return status; }
    @Nullable public String getPickupCode() { return pickupCode; }
    @Nullable public String getPickupEnd() { return pickupEnd; }
    @Nullable public PickupLimit getPickupLimit() { return pickupLimit; }
    public long getRefundedAmount() { return refundedAmount; }
    @Nullable public String getPaidAt() { return paidAt; }
    @Nullable public String getPickedUpAt() { return pickedUpAt; }
    @Nullable public String getCancelledAt() { return cancelledAt; }
    @Nullable public String getCancellationReason() { return cancellationReason; }
    @Nullable public String getCreatedAt() { return createdAt; }

    /** Never null. */
    @NonNull
    public List<TransactionLine> getItems() {
        return items == null ? Collections.emptyList() : items;
    }

    /** One line of the order (backend: TransactionItem). Only what the app shows. */
    public static final class TransactionLine {
        private String itemName;
        /** Cents, for one. */
        private long unitPrice;
        private int quantity;

        @Nullable public String getItemName() { return itemName; }
        public long getUnitPrice() { return unitPrice; }
        public int getQuantity() { return quantity; }
    }
}
