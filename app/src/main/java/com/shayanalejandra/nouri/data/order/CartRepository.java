package com.shayanalejandra.nouri.data.order;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.dto.CartResponse;
import com.shayanalejandra.nouri.data.remote.dto.TransactionResponse;

/**
 * The signed-in client's cart and checkout. Same place as the backend's CartController
 * (controller/order). The cart lives on the server, so it's the same on every device and after
 * the app restarts. It only holds food from ONE branch: the server answers CONFLICT otherwise.
 */
public interface CartRepository {

    /** GET /api/carts/me. NOT_FOUND means the cart is empty (the server deletes empty carts). */
    void getCart(@NonNull ApiCallback<CartResponse> callback);

    /** POST /api/carts/me/items: adds quantity units of a posting (added to any already in the cart). */
    void addItem(@NonNull String postingId, int quantity, @NonNull ApiCallback<CartResponse> callback);

    /** PUT /api/carts/me/items: sets the quantity of a posting already in the cart. */
    void updateQuantity(@NonNull String postingId, int quantity,
                        @NonNull ApiCallback<CartResponse> callback);

    /** DELETE /api/carts/me/items/{postingId}. Reload the cart afterwards: it may be gone (last item). */
    void removeItem(@NonNull String postingId, @NonNull ApiCallback<NoContent> callback);

    /** DELETE /api/carts/me: empties the cart. NOT_FOUND means it already was empty. */
    void clearCart(@NonNull ApiCallback<NoContent> callback);

    /** POST /api/carts/me/checkout: places the order (PENDING_PAYMENT) and deletes the cart. */
    void checkout(@NonNull ApiCallback<TransactionResponse> callback);
}
