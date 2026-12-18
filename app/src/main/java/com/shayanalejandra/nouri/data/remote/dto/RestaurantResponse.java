package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.restaurant.RestaurantStatus;
import com.shayanalejandra.nouri.data.shared.Image;

/**
 * A restaurant's public profile, as GET /api/restaurants returns it. Field names must match the
 * backend's RestaurantResponse JSON, because Gson matches JSON keys to field names.
 */
public final class RestaurantResponse {

    private String id;
    private String name;
    private String phone;
    /** Null only for restaurants created before logos were required. */
    private Image logo;
    /** Id of a RestaurantCategoryResponse; the name comes from GET /api/restaurant-categories. */
    private String categoryId;
    private RestaurantStatus status;
    /** Why it was rejected or suspended; null otherwise. */
    private String statusReason;

    @Nullable public String getId() { return id; }
    @Nullable public String getName() { return name; }
    @Nullable public String getPhone() { return phone; }
    @Nullable public Image getLogo() { return logo; }
    @Nullable public String getCategoryId() { return categoryId; }
    @Nullable public RestaurantStatus getStatus() { return status; }
    @Nullable public String getStatusReason() { return statusReason; }
}
