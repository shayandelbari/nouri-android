package com.shayanalejandra.nouri.data.restaurant;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantResponse;

import java.util.List;

/**
 * Restaurants as clients see them: browsing what's on Nouri. The restaurant's own profile
 * (creating and editing it) gets added here with the restaurant bundle.
 */
public interface RestaurantRepository {

    /** GET /api/restaurants: every APPROVED restaurant. */
    void getApprovedRestaurants(@NonNull ApiCallback<List<RestaurantResponse>> callback);

    /** GET /api/restaurant-categories: the active categories, to show a restaurant's category name. */
    void getCategories(@NonNull ApiCallback<List<RestaurantCategoryResponse>> callback);
}
