package com.shayanalejandra.nouri.data.order;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.dto.PaymentResponse;
import com.shayanalejandra.nouri.data.remote.dto.TransactionResponse;

import java.util.List;

/**
 * Orders (the backend calls them transactions). Same place as the backend's TransactionController
 * (controller/order). Two sides:
 * - the client's: paying for its orders. They're created by CartRepository.checkout, and a client has
 *   one order in progress at a time;
 * - the restaurant's: handing orders over at its branches, or cancelling them.
 */
public interface TransactionRepository {

    /** GET /api/transactions/me: the client's orders. */
    void getMyOrders(@NonNull ApiCallback<List<TransactionResponse>> callback);

    /**
     * POST /api/transactions/{id}/payment: the clientSecret for Stripe's payment sheet.
     * Call it right after checkout, and again to retry. CONFLICT if the order isn't waiting for payment.
     */
    void startPayment(@NonNull String transactionId, @NonNull ApiCallback<PaymentResponse> callback);

    /** PATCH /api/transactions/{id}/cancel: cancels an unpaid order; its food goes back on sale. */
    void cancelOrder(@NonNull String transactionId, @NonNull ApiCallback<TransactionResponse> callback);

    /** GET /api/transactions/restaurant: every order at the signed-in restaurant's branches. */
    void getRestaurantOrders(@NonNull ApiCallback<List<TransactionResponse>> callback);

    /** GET /api/transactions/{id}: one of the signed-in user's orders. */
    void getOrder(@NonNull String transactionId, @NonNull ApiCallback<TransactionResponse> callback);

    /**
     * PATCH /api/transactions/{id}/pickup: the client got its food. CONFLICT if the code is wrong or
     * the order isn't waiting for pickup; the server's message says which.
     */
    void confirmPickup(@NonNull String transactionId, @NonNull String pickupCode,
                       @NonNull ApiCallback<TransactionResponse> callback);

    /** PATCH /api/transactions/{id}/restaurant-cancel: the client is refunded and told the reason. */
    void cancelByRestaurant(@NonNull String transactionId, @NonNull String reason,
                            @NonNull ApiCallback<TransactionResponse> callback);
}
