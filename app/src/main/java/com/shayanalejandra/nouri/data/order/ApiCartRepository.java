package com.shayanalejandra.nouri.data.order;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.ApiService;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.dto.CartItemRequest;
import com.shayanalejandra.nouri.data.remote.dto.CartResponse;
import com.shayanalejandra.nouri.data.remote.dto.TransactionResponse;

/** CartRepository backed by our Spring Boot API. Same shape as ApiClientRepository. */
public class ApiCartRepository implements CartRepository {

    private final ApiService api;
    private final ApiCalls apiCalls;

    public ApiCartRepository(@NonNull ApiService api, @NonNull ApiCalls apiCalls) {
        this.api = api;
        this.apiCalls = apiCalls;
    }

    @Override
    public void getCart(@NonNull ApiCallback<CartResponse> callback) {
        apiCalls.enqueue(api.getCart(), callback);
    }

    @Override
    public void addItem(@NonNull String postingId, int quantity,
                        @NonNull ApiCallback<CartResponse> callback) {
        apiCalls.enqueue(api.addCartItem(new CartItemRequest(postingId, quantity)), callback);
    }

    @Override
    public void updateQuantity(@NonNull String postingId, int quantity,
                               @NonNull ApiCallback<CartResponse> callback) {
        apiCalls.enqueue(api.updateCartItem(new CartItemRequest(postingId, quantity)), callback);
    }

    @Override
    public void removeItem(@NonNull String postingId, @NonNull ApiCallback<NoContent> callback) {
        // 200 with a body or 204 without one: enqueueNoContent accepts both.
        apiCalls.enqueueNoContent(api.removeCartItem(postingId), callback);
    }

    @Override
    public void clearCart(@NonNull ApiCallback<NoContent> callback) {
        apiCalls.enqueueNoContent(api.clearCart(), callback);
    }

    @Override
    public void checkout(@NonNull ApiCallback<TransactionResponse> callback) {
        apiCalls.enqueue(api.checkout(), callback);
    }
}
