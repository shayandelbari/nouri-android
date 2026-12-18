package com.shayanalejandra.nouri.data.restaurant;

/** A restaurant's review status, as stored by the backend (Restaurant.RestaurantStatus). */
public enum RestaurantStatus {
    /** Waiting for an admin. */
    PENDING,
    /** Visible to clients. GET /api/restaurants only returns these. */
    APPROVED,
    REJECTED,
    SUSPENDED
}
