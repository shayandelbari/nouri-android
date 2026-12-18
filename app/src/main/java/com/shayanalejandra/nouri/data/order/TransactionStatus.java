package com.shayanalejandra.nouri.data.order;

/** An order's status, as stored by the backend (Transaction.TransactionStatus). */
public enum TransactionStatus {
    /** Placed at checkout, waiting for the client to pay (Stripe). Cancelled if not paid in time. */
    PENDING_PAYMENT,
    /** Paid: the client picks it up with its pickup code. */
    PAID,
    PICKED_UP,
    CANCELLED,
    REFUNDED,
    /** Paid but never picked up before the pickup time ended. */
    NO_SHOW
}
