package com.shayanalejandra.nouri.ui.client.orders;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.Collections;
import java.util.List;

/** Everything the Orders tab needs to draw itself. Immutable, like ClientFavoritesUiState. */
public final class ClientOrdersUiState {

    /** Loading the list: show the progress bar. */
    public final boolean loading;

    /** The rows to show: orders in progress first, then the past ones, newest first. */
    @NonNull public final List<OrderListItem> orders;

    /** True once the list loaded and it's empty: show the "no orders yet" text. */
    public final boolean empty;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    ClientOrdersUiState(boolean loading, @NonNull List<OrderListItem> orders, boolean empty,
                        @Nullable UiMessage message) {
        this.loading = loading;
        this.orders = orders;
        this.empty = empty;
        this.message = message;
    }

    static ClientOrdersUiState idle() {
        return new ClientOrdersUiState(false, Collections.emptyList(), false, null);
    }

    ClientOrdersUiState withLoading(boolean loading) {
        return new ClientOrdersUiState(loading, orders, empty, message);
    }

    /** A new list; also decides whether to show the empty text. */
    ClientOrdersUiState withOrders(@NonNull List<OrderListItem> orders) {
        return new ClientOrdersUiState(loading, orders, orders.isEmpty(), message);
    }

    ClientOrdersUiState withMessage(@Nullable UiMessage message) {
        return new ClientOrdersUiState(loading, orders, empty, message);
    }
}
