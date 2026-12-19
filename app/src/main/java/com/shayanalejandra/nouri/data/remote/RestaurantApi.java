package com.shayanalejandra.nouri.data.remote;

import com.shayanalejandra.nouri.data.remote.dto.BranchRequest;
import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantRequest;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * Restaurants and their branches: browsing them (open to any signed-in user), and the restaurant's
 * own profile and branches (the /me ones and every change, for a RESTAURANT account). Used by data.restaurant.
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

    /**
     * Creates the caller's restaurant profile; it starts PENDING until an admin reviews it.
     * 201, or 409 if it already exists or its category was deactivated.
     */
    @POST("api/restaurants/me")
    Call<RestaurantResponse> createMyRestaurant(@Body RestaurantRequest body);

    /** The caller's restaurant profile, in any status. 404 if they never created it. */
    @GET("api/restaurants/me")
    Call<RestaurantResponse> getMyRestaurant();

    /**
     * Replaces the caller's profile. A REJECTED restaurant goes back to PENDING, so the admins review it
     * again. 409 if the category was deactivated.
     */
    @PUT("api/restaurants/me")
    Call<RestaurantResponse> updateMyRestaurant(@Body RestaurantRequest body);

    /** The active restaurant categories. */
    @GET("api/restaurant-categories")
    Call<List<RestaurantCategoryResponse>> getRestaurantCategories();

    /** An APPROVED restaurant's branches that aren't CLOSED. 404 if the restaurant isn't approved. */
    @GET("api/branches/restaurant/{restaurantId}")
    Call<List<BranchResponse>> getRestaurantBranches(@Path("restaurantId") String restaurantId);

    /** One branch, in any status. 404 if it doesn't exist. */
    @GET("api/branches/{id}")
    Call<BranchResponse> getBranch(@Path("id") String id);

    /** The caller's branches, in every status. */
    @GET("api/branches/me")
    Call<List<BranchResponse>> getMyBranches();

    /** Adds an OPEN branch to the caller's restaurant. 201; 400 if the address isn't found or isn't in Montreal. */
    @POST("api/branches")
    Call<BranchResponse> createBranch(@Body BranchRequest body);

    /** Replaces one of the caller's branches. 400 like createBranch; a new address also renames it. */
    @PUT("api/branches/{id}")
    Call<BranchResponse> updateBranch(@Path("id") String id, @Body BranchRequest body);

    /** Any status -> OPEN. */
    @PATCH("api/branches/{id}/open")
    Call<BranchResponse> openBranch(@Path("id") String id);

    /** -> TEMPORARILY_CLOSED. 409 while it has draft or active postings. */
    @PATCH("api/branches/{id}/pause")
    Call<BranchResponse> pauseBranch(@Path("id") String id);

    /** -> CLOSED, hidden from clients. 409 while it has draft or active postings. */
    @PATCH("api/branches/{id}/close")
    Call<BranchResponse> closeBranch(@Path("id") String id);
}
