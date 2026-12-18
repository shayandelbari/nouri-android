package com.shayanalejandra.nouri.data.remote;

import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.data.remote.dto.CartItemRequest;
import com.shayanalejandra.nouri.data.remote.dto.CartResponse;
import com.shayanalejandra.nouri.data.remote.dto.ClientRequest;
import com.shayanalejandra.nouri.data.remote.dto.ClientResponse;
import com.shayanalejandra.nouri.data.remote.dto.CreateMeRequest;
import com.shayanalejandra.nouri.data.remote.dto.FavoriteResponse;
import com.shayanalejandra.nouri.data.remote.dto.MeResponse;
import com.shayanalejandra.nouri.data.remote.dto.PaymentResponse;
import com.shayanalejandra.nouri.data.remote.dto.PostingResponse;
import com.shayanalejandra.nouri.data.remote.dto.ReportRequest;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantResponse;
import com.shayanalejandra.nouri.data.remote.dto.ReviewRequest;
import com.shayanalejandra.nouri.data.remote.dto.ReviewResponse;
import com.shayanalejandra.nouri.data.remote.dto.TransactionResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * Our backend's endpoints, described as a Java interface. Retrofit writes the implementation:
 * each method becomes an HTTP request, and the JSON response becomes the return type.
 *
 * Paths have no leading slash, so they're added to the base URL (BuildConfig.API_BASE_URL).
 * The Authorization header is added to every request by AuthInterceptor.
 */
public interface ApiService {

    /** Creates the caller's account with their role. 201, or 409 if it already exists. */
    @POST("api/me")
    Call<MeResponse> createMe(@Body CreateMeRequest body);

    /** The caller's account. 404 if they never called createMe. */
    @GET("api/me")
    Call<MeResponse> getMe();

    // Client profile (/api/clients/me). The caller must have a CLIENT account (POST /api/me).

    /** Creates the caller's client profile. 201, or 409 if it already exists. */
    @POST("api/clients/me")
    Call<ClientResponse> createClientProfile(@Body ClientRequest body);

    /** The caller's client profile. 404 if they never created it. */
    @GET("api/clients/me")
    Call<ClientResponse> getClientProfile();

    /** Replaces the caller's client profile. 403 until the profile exists. */
    @PUT("api/clients/me")
    Call<ClientResponse> updateClientProfile(@Body ClientRequest body);

    /**
     * Deletes the caller's whole client account: profile, cart, favorites, account and sign-in.
     * 204 with no body (see ApiCalls.enqueueNoContent). 409 while an order is in progress.
     */
    @DELETE("api/clients/me")
    Call<Void> deleteClientAccount();

    // Browsing restaurants. Open to any signed-in user.

    /** Every APPROVED restaurant. */
    @GET("api/restaurants")
    Call<List<RestaurantResponse>> getApprovedRestaurants();

    /** The active restaurant categories. */
    @GET("api/restaurant-categories")
    Call<List<RestaurantCategoryResponse>> getRestaurantCategories();

    // Favorites (/api/favorites). Client accounts with a profile only.

    /** The caller's favorite branches (empty list if none). */
    @GET("api/favorites")
    Call<List<FavoriteResponse>> getFavorites();

    /** Adds a branch to the caller's favorites. 201; 404 if the branch doesn't exist, 409 if it's already one. */
    @POST("api/favorites/{branchId}")
    Call<FavoriteResponse> addFavorite(@Path("branchId") String branchId);

    /** Removes a branch from the caller's favorites. 204 with no body, 404 if it wasn't one. */
    @DELETE("api/favorites/{branchId}")
    Call<Void> removeFavorite(@Path("branchId") String branchId);

    // Branches and postings: what a client browses inside a restaurant.

    /** An APPROVED restaurant's branches that aren't CLOSED. 404 if the restaurant isn't approved. */
    @GET("api/branches/restaurant/{restaurantId}")
    Call<List<BranchResponse>> getRestaurantBranches(@Path("restaurantId") String restaurantId);

    /** One branch, in any status. 404 if it doesn't exist. */
    @GET("api/branches/{id}")
    Call<BranchResponse> getBranch(@Path("id") String id);

    /** A branch's ACTIVE postings: the food on sale there right now. */
    @GET("api/postings/branch/{branchId}")
    Call<List<PostingResponse>> getBranchPostings(@Path("branchId") String branchId);

    /** Every ACTIVE posting not expired yet, from every branch, the one expiring soonest first. Clients only. */
    @GET("api/postings/active")
    Call<List<PostingResponse>> getActivePostings();

    // Cart (/api/carts/me). Client accounts with a profile only. One cart, from ONE branch.

    /** The caller's cart with live prices. 404 when it's empty (there's no cart document). */
    @GET("api/carts/me")
    Call<CartResponse> getCart();

    /** Adds a posting (quantities add up). 409 if the cart is from another branch or it can't be bought in that quantity. */
    @POST("api/carts/me/items")
    Call<CartResponse> addCartItem(@Body CartItemRequest body);

    /** Sets the quantity of a posting already in the cart. 404 if it isn't there, 409 if it can't be bought. */
    @PUT("api/carts/me/items")
    Call<CartResponse> updateCartItem(@Body CartItemRequest body);

    /**
     * Removes a posting from the cart: 200 with the cart, or 204 when it was the last item.
     * Void because of that 204: Retrofit then ignores the body, and the caller reloads the cart.
     */
    @DELETE("api/carts/me/items/{postingId}")
    Call<Void> removeCartItem(@Path("postingId") String postingId);

    /** Empties the cart. 204, or 404 if there was no cart. */
    @DELETE("api/carts/me")
    Call<Void> clearCart();

    /**
     * Turns the cart into an order (PENDING_PAYMENT) and deletes the cart. 201.
     * 409 if another order is still in progress or an item can't be bought anymore; 404 if the cart is empty.
     */
    @POST("api/carts/me/checkout")
    Call<TransactionResponse> checkout();

    // Orders (/api/transactions). Client side only here.

    /** The caller's orders. */
    @GET("api/transactions/me")
    Call<List<TransactionResponse>> getMyOrders();

    /** The clientSecret for Stripe's payment sheet. 409 if the order isn't PENDING_PAYMENT anymore. */
    @POST("api/transactions/{id}/payment")
    Call<PaymentResponse> startPayment(@Path("id") String transactionId);

    /** PENDING_PAYMENT -> CANCELLED, and the stock goes back. 409 from any other status. */
    @PATCH("api/transactions/{id}/cancel")
    Call<TransactionResponse> cancelOrder(@Path("id") String transactionId);

    // Reviews and reports (/api/reviews, /api/reports). Client side only here.

    /** The caller's own reviews (any status). */
    @GET("api/reviews/me")
    Call<List<ReviewResponse>> getMyReviews();

    /** Reviews a PICKED_UP order. 201; 409 if it wasn't picked up or was already reviewed. */
    @POST("api/reviews")
    Call<ReviewResponse> createReview(@Body ReviewRequest request);

    /** Ids of the caller's orders it already reported. */
    @GET("api/reports/me")
    Call<List<String>> getMyReportedOrders();

    /** Reports a PICKED_UP order. 204 with no body; 409 if not picked up or already reported. */
    @POST("api/reports")
    Call<Void> createReport(@Body ReportRequest request);
}
