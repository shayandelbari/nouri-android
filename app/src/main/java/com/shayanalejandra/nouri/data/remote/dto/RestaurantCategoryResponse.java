package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.Nullable;

/**
 * A restaurant category (e.g. "Bakery"), as GET /api/restaurant-categories returns it.
 * Matches the backend's RestaurantCategoryResponse JSON.
 */
public final class RestaurantCategoryResponse {

    private String id;
    private String name;
    private boolean active;

    @Nullable public String getId() { return id; }
    @Nullable public String getName() { return name; }
    public boolean isActive() { return active; }
}
