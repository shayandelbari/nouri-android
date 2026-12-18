package com.shayanalejandra.nouri.data.order;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.ApiService;
import com.shayanalejandra.nouri.data.remote.dto.PaymentResponse;
import com.shayanalejandra.nouri.data.remote.dto.TransactionResponse;

import java.util.List;

/** TransactionRepository backed by our Spring Boot API. Same shape as ApiClientRepository. */
public class ApiTransactionRepository implements TransactionRepository {

    private final ApiService api;
    private final ApiCalls apiCalls;

    public ApiTransactionRepository(@NonNull ApiService api, @NonNull ApiCalls apiCalls) {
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
}
