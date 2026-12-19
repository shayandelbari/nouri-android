package com.shayanalejandra.nouri.data.order;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.OrderApi;
import com.shayanalejandra.nouri.data.remote.dto.CancelRequest;
import com.shayanalejandra.nouri.data.remote.dto.PaymentResponse;
import com.shayanalejandra.nouri.data.remote.dto.PickupRequest;
import com.shayanalejandra.nouri.data.remote.dto.TransactionResponse;

import java.util.List;

/** TransactionRepository backed by our Spring Boot API. Same shape as ApiClientRepository. */
public class ApiTransactionRepository implements TransactionRepository {

    private final OrderApi api;
    private final ApiCalls apiCalls;

    public ApiTransactionRepository(@NonNull OrderApi api, @NonNull ApiCalls apiCalls) {
        this.api = api;
        this.apiCalls = apiCalls;
    }

    @Override
    public void getMyOrders(@NonNull ApiCallback<List<TransactionResponse>> callback) {
        apiCalls.enqueue(api.getMyOrders(), callback);
    }

    @Override
    public void startPayment(@NonNull String transactionId,
                             @NonNull ApiCallback<PaymentResponse> callback) {
        apiCalls.enqueue(api.startPayment(transactionId), callback);
    }

    @Override
    public void cancelOrder(@NonNull String transactionId,
                            @NonNull ApiCallback<TransactionResponse> callback) {
        apiCalls.enqueue(api.cancelOrder(transactionId), callback);
    }

    @Override
    public void getRestaurantOrders(@NonNull ApiCallback<List<TransactionResponse>> callback) {
        apiCalls.enqueue(api.getRestaurantOrders(), callback);
    }

    @Override
    public void getOrder(@NonNull String transactionId, @NonNull ApiCallback<TransactionResponse> callback) {
        apiCalls.enqueue(api.getOrder(transactionId), callback);
    }

    @Override
    public void confirmPickup(@NonNull String transactionId, @NonNull String pickupCode,
                              @NonNull ApiCallback<TransactionResponse> callback) {
        apiCalls.enqueue(api.confirmPickup(transactionId, new PickupRequest(pickupCode)), callback);
    }

    @Override
    public void cancelByRestaurant(@NonNull String transactionId, @NonNull String reason,
                                   @NonNull ApiCallback<TransactionResponse> callback) {
        apiCalls.enqueue(api.cancelByRestaurant(transactionId, new CancelRequest(reason)), callback);
    }
}
