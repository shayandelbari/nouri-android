package com.shayanalejandra.nouri.ui.client.cart;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.Collections;
import java.util.List;

/** Everything the cart screen needs to draw itself. Immutable, like LoginUiState. */
public final class ClientCartUiState {

    /** A request is on its way: show the progress bar and block the buttons. */
    public final boolean loading;

    /** The cart's rows. */
    @NonNull public final List<CartLineItem> lines;

    /** Cents: the available lines only, before taxes. */
    public final long subtotal;

    /** Where the cart's food is picked up. Null until the branch is loaded. */
    @Nullable public final String restaurantName;
    @Nullable public final String branchName;

    /** True once the cart loaded and it's empty: show the "your cart is empty" text. */
    public final boolean cartEmpty;

    /** The order waiting for payment, or just paid; null when there's none. */
    @Nullable public final OrderSummary order;

    /** One-time event: open Stripe's payment sheet with this clientSecret, then call onPaymentSheetShown(). */
    @Nullable public final String paymentClientSecret;

    /** One-time event: the payment went through, open the Orders tab, then call onOpenOrdersHandled(). */
    public final boolean openOrders;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    ClientCartUiState(boolean loading, @NonNull List<CartLineItem> lines, long subtotal,
                      @Nullable String restaurantName, @Nullable String branchName,
                      boolean cartEmpty, @Nullable OrderSummary order,
                      @Nullable String paymentClientSecret, boolean openOrders,
                      @Nullable UiMessage message) {
        this.loading = loading;
        this.lines = lines;
        this.subtotal = subtotal;
        this.restaurantName = restaurantName;
        this.branchName = branchName;
        this.cartEmpty = cartEmpty;
        this.order = order;
        this.paymentClientSecret = paymentClientSecret;
        this.openOrders = openOrders;
        this.message = message;
    }

    static ClientCartUiState idle() {
        return new ClientCartUiState(false, Collections.emptyList(), 0, null, null, false, null,
                null, false, null);
    }

    ClientCartUiState withLoading(boolean loading) {
        return new ClientCartUiState(loading, lines, subtotal, restaurantName, branchName,
                cartEmpty, order, paymentClientSecret, openOrders, message);
    }

    /** A new cart (empty list = empty cart); also decides whether to show the empty text. */
    ClientCartUiState withCart(@NonNull List<CartLineItem> lines, long subtotal) {
        return new ClientCartUiState(loading, lines, subtotal, restaurantName, branchName,
                lines.isEmpty(), order, paymentClientSecret, openOrders, message);
    }

    ClientCartUiState withPlace(@Nullable String restaurantName, @Nullable String branchName) {
        return new ClientCartUiState(loading, lines, subtotal, restaurantName, branchName,
                cartEmpty, order, paymentClientSecret, openOrders, message);
    }

    ClientCartUiState withOrder(@Nullable OrderSummary order) {
        return new ClientCartUiState(loading, lines, subtotal, restaurantName, branchName,
                cartEmpty, order, paymentClientSecret, openOrders, message);
    }

    ClientCartUiState withPaymentClientSecret(@Nullable String paymentClientSecret) {
        return new ClientCartUiState(loading, lines, subtotal, restaurantName, branchName,
                cartEmpty, order, paymentClientSecret, openOrders, message);
    }

    ClientCartUiState withOpenOrders(boolean openOrders) {
        return new ClientCartUiState(loading, lines, subtotal, restaurantName, branchName,
                cartEmpty, order, paymentClientSecret, openOrders, message);
    }

    ClientCartUiState withMessage(@Nullable UiMessage message) {
        return new ClientCartUiState(loading, lines, subtotal, restaurantName, branchName,
                cartEmpty, order, paymentClientSecret, openOrders, message);
    }
}
