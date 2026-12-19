package com.shayanalejandra.nouri.data.notification;

/**
 * What a notification is about, as stored by the backend (Notification.NotificationType).
 * The backend sends one list for every role; the client app gets the "to clients" ones.
 */
public enum NotificationType {
    // -- to restaurants (not shown by the client app, listed so Gson can read every value) --
    NEW_ORDER,
    NEW_REVIEW,
    RESTAURANT_APPROVED,
    RESTAURANT_REJECTED,
    RESTAURANT_SUSPENDED,
    CATEGORY_REQUEST_ANSWERED,

    // -- to clients --
    /** The payment went through. */
    ORDER_CONFIRMED,
    /** The restaurant cancelled the order (a paid one is refunded in full), or it wasn't paid in time. */
    ORDER_CANCELLED,
    /** The payment arrived after the order was cancelled, so it's refunded. */
    ORDER_REFUNDED,
    /** A paid order isn't picked up yet and pickup closes in 15 minutes (orders.pickup-reminder). */
    PICKUP_ENDING_SOON,
    /** The restaurant confirmed the pickup code. */
    ORDER_PICKED_UP,
    /** The pickup time is over and nobody came. Sent to the restaurant too. */
    ORDER_NO_SHOW,
    /** A favorite branch posted food. */
    FAVORITE_POSTED,

    // -- to admins --
    RESTAURANT_FLAGGED
}
