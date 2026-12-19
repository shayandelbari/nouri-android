package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Body of POST and PUT /api/restaurants/me. Matches the backend's RestaurantRequest.
 * No id: the server takes it from the ID token. Gson leaves null fields out of the JSON.
 */
public final class RestaurantRequest {

    private final String name;
    private final String phone;
    /** The logo's storagePath, as POST /api/images returned it (ImageUploadResponse.imagePath). */
    private final String logoPath;
    /** Id of one of the admin's categories (GET /api/restaurant-categories). */
    private final String categoryId;

    public RestaurantRequest(@NonNull String name, @Nullable String phone,
                             @NonNull String logoPath, @NonNull String categoryId) {
        this.name = name;
        this.phone = phone;
        this.logoPath = logoPath;
        this.categoryId = categoryId;
    }

    @NonNull public String getName() { return name; }
    @Nullable public String getPhone() { return phone; }
    @NonNull public String getLogoPath() { return logoPath; }
    @NonNull public String getCategoryId() { return categoryId; }
}
