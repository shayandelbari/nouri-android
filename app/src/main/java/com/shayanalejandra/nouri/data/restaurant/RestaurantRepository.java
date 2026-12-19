package com.shayanalejandra.nouri.data.restaurant;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantRequest;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantResponse;

import java.util.List;

/**
 * Restaurants on our backend (restaurants/{uid}). Two sides:
 * - as clients see them: browsing what's on Nouri;
 * - the signed-in restaurant's own profile: name, phone, logo and category. Created once after
 *   sign-up, then reviewed by an admin (PENDING until approved); until it exists, every other
 *   restaurant endpoint answers 403.
 */
public interface RestaurantRepository {

    /** POST /api/restaurants/me. CONFLICT: the profile already exists, or the category was deactivated. */
    void createProfile(@NonNull RestaurantRequest request, @NonNull ApiCallback<RestaurantResponse> callback);

    /** GET /api/restaurants/me. NOT_FOUND means the restaurant never created its profile. */
    void getProfile(@NonNull ApiCallback<RestaurantResponse> callback);

    /**
     * PUT /api/restaurants/me: replaces the profile. For a REJECTED restaurant it's also resubmitting: it
     * becomes PENDING again. CONFLICT: the category was deactivated.
     */
    void updateProfile(@NonNull RestaurantRequest request, @NonNull ApiCallback<RestaurantResponse> callback);

    /** GET /api/restaurants: every APPROVED restaurant. */
    void getApprovedRestaurants(@NonNull ApiCallback<List<RestaurantResponse>> callback);

    /** GET /api/restaurant-categories: the active categories, to show a restaurant's category name
     *  or let a new restaurant pick one. */
    void getCategories(@NonNull ApiCallback<List<RestaurantCategoryResponse>> callback);
}
