package com.shayanalejandra.nouri.data.order;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.dto.PaymentResponse;
import com.shayanalejandra.nouri.data.remote.dto.TransactionResponse;

import java.util.List;

/**
 * The client's orders (the backend calls them transactions) and paying for them. Same place as
 * the backend's TransactionController (controller/order). Orders are created by
 * CartRepository.checkout. A client has one order in progress at a time.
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
}
