package com.shayanalejandra.nouri.data.remote;

import com.shayanalejandra.nouri.data.remote.dto.FoodCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.FoodItemRequest;
import com.shayanalejandra.nouri.data.remote.dto.FoodItemResponse;
import com.shayanalejandra.nouri.data.remote.dto.FoodTagResponse;
import com.shayanalejandra.nouri.data.remote.dto.PostingRequest;
import com.shayanalejandra.nouri.data.remote.dto.PostingResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * Postings (the food on sale at the branches) and the restaurant's menu they're made from. Used by data.catalogue.
 *
 * One of our backend's endpoint groups, described as a Java interface. Retrofit writes the
 * implementation: each method becomes an HTTP request, and the JSON response becomes the return type.
 * AppContainer creates every *Api from the same Retrofit instance, so they share one HTTP client.
 *
 * Paths have no leading slash, so they're added to the base URL (BuildConfig.API_BASE_URL).
 * The Authorization header is added to every request by AuthInterceptor.
 */
public interface CatalogueApi {

    /** A branch's ACTIVE postings: the food on sale there right now. */
    @GET("api/postings/branch/{branchId}")
    Call<List<PostingResponse>> getBranchPostings(@Path("branchId") String branchId);

    /** Every ACTIVE posting not expired yet, from every branch, the one expiring soonest first. Clients only. */
    @GET("api/postings/active")
    Call<List<PostingResponse>> getActivePostings();

    // For restaurants only

    /** The caller's postings, at every branch and in every status. */
    @GET("api/postings")
    Call<List<PostingResponse>> getMyPostings();

    /** Saves a DRAFT, which clients don't see. 201; 409 if the price isn't lower than the regular one. */
    @POST("api/postings")
    Call<PostingResponse> createPosting(@Body PostingRequest body);

    /** Replaces a DRAFT. 409 for any other status. */
    @PUT("api/postings/{id}")
    Call<PostingResponse> updatePosting(@Path("id") String id, @Body PostingRequest body);

    /** DRAFT -> ACTIVE. 403 if the restaurant isn't approved; 409 if its branch isn't open or the date has passed. */
    @PATCH("api/postings/{id}/publish")
    Call<PostingResponse> publishPosting(@Path("id") String id);

    /** DRAFT or ACTIVE -> CANCELLED. 409 from any other status. */
    @PATCH("api/postings/{id}/cancel")
    Call<PostingResponse> cancelPosting(@Path("id") String id);

    /** The caller's menu, archived items included. */
    @GET("api/food-items")
    Call<List<FoodItemResponse>> getMyFoodItems();

    /** Adds a food to the menu. 201; 404 or 409 if its category or a tag isn't available anymore. */
    @POST("api/food-items")
    Call<FoodItemResponse> createFoodItem(@Body FoodItemRequest body);

    /** The active food categories. */
    @GET("api/food-categories")
    Call<List<FoodCategoryResponse>> getFoodCategories();

    /** The active food tags. */
    @GET("api/food-tags")
    Call<List<FoodTagResponse>> getFoodTags();
}
