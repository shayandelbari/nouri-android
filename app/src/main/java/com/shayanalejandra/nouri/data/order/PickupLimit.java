package com.shayanalejandra.nouri.data.order;

/**
 * What ends an order's pickup before the usual 30 minutes, as stored by the backend
 * (Transaction.PickupLimit): set at checkout, from the posting's expiry or the branch's closing time.
 */
public enum PickupLimit {
    /** The food expires first. */
    POSTING_EXPIRY,
    /** The branch closes first. */
    BRANCH_CLOSING
}
