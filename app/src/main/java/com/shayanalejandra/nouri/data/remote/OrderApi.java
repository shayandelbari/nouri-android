package com.shayanalejandra.nouri.data.remote;

import com.shayanalejandra.nouri.data.remote.dto.CancelRequest;
import com.shayanalejandra.nouri.data.remote.dto.CartItemRequest;
import com.shayanalejandra.nouri.data.remote.dto.CartResponse;
import com.shayanalejandra.nouri.data.remote.dto.PaymentResponse;
import com.shayanalejandra.nouri.data.remote.dto.PickupRequest;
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
 * The client's cart (/api/carts/me, one cart from ONE branch), and orders (/api/transactions) for
 * both sides: the client who placed them and the restaurant that hands them over. Used by data.order.
 *
 * One of our backend's endpoint groups, described as a Java interface. Retrofit writes the
 * implementation: each method becomes an HTTP request, and the JSON response becomes the return type.
 * AppContainer creates every *Api from the same Retrofit instance, so they share one HTTP client.
 *
 * Paths have no leading slash, so they're added to the base URL (BuildConfig.API_BASE_URL).
 * The Authorization header is added to every request by AuthInterceptor.
 */
public interface OrderApi {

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

    /** The caller's orders. */
    @GET("api/transactions/me")
    Call<List<TransactionResponse>> getMyOrders();

    /** The clientSecret for Stripe's payment sheet. 409 if the order isn't PENDING_PAYMENT anymore. */
    @POST("api/transactions/{id}/payment")
    Call<PaymentResponse> startPayment(@Path("id") String transactionId);

    /** PENDING_PAYMENT -> CANCELLED, and the stock goes back. 409 from any other status. */
    @PATCH("api/transactions/{id}/cancel")
    Call<TransactionResponse> cancelOrder(@Path("id") String transactionId);

    /** Restaurant: every order from all of its branches, unpaid and finished ones included. No pickup codes. */
    @GET("api/transactions/restaurant")
    Call<List<TransactionResponse>> getRestaurantOrders();

    /** One order, for its client (with the pickup code) or its restaurant (without). 403 for anyone else. */
    @GET("api/transactions/{id}")
    Call<TransactionResponse> getOrder(@Path("id") String transactionId);

    /** Restaurant: PAID -> PICKED_UP. 409 if the code is wrong or the order isn't PAID. */
    @PATCH("api/transactions/{id}/pickup")
    Call<TransactionResponse> confirmPickup(@Path("id") String transactionId, @Body PickupRequest body);

    /** Restaurant: cancels an order before pickup, with a full refund if it was paid. 409 once it's over. */
    @PATCH("api/transactions/{id}/restaurant-cancel")
    Call<TransactionResponse> cancelByRestaurant(@Path("id") String transactionId, @Body CancelRequest body);
}
