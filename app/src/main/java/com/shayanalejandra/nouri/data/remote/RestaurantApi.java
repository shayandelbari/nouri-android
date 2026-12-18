package com.shayanalejandra.nouri.data.remote;

import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

/**
 * Browsing restaurants and their branches. Open to any signed-in user. Used by data.restaurant.
 *
 * One of our backend's endpoint groups, described as a Java interface. Retrofit writes the
 * implementation: each method becomes an HTTP request, and the JSON response becomes the return type.
 * AppContainer creates every *Api from the same Retrofit instance, so they share one HTTP client.
 *
 * Paths have no leading slash, so they're added to the base URL (BuildConfig.API_BASE_URL).
 * The Authorization header is added to every request by AuthInterceptor.
 */
public interface RestaurantApi {

    /** Every APPROVED restaurant. */
    @GET("api/restaurants")
    Call<List<RestaurantResponse>> getApprovedRestaurants();

    /** The active restaurant categories. */
    @GET("api/restaurant-categories")
    Call<List<RestaurantCategoryResponse>> getRestaurantCategories();

    /** An APPROVED restaurant's branches that aren't CLOSED. 404 if the restaurant isn't approved. */
    @GET("api/branches/restaurant/{restaurantId}")
    Call<List<BranchResponse>> getRestaurantBranches(@Path("restaurantId") String restaurantId);

    /** One branch, in any status. 404 if it doesn't exist. */
    @GET("api/branches/{id}")
    Call<BranchResponse> getBranch(@Path("id") String id);
}
