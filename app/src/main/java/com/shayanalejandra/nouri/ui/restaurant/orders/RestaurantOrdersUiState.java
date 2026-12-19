package com.shayanalejandra.nouri.ui.restaurant.orders;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.Collections;
import java.util.List;

/** Everything the restaurant's Orders tab needs to draw itself. Immutable, like LoginUiState. */
public final class RestaurantOrdersUiState {

    /** The first load: show the progress bar. Reloads are silent, since they happen by themselves. */
    public final boolean loading;

    /** Which list is shown: the past orders, or the ones waiting for pickup. */
    public final boolean showPast;

    /** The rows of that list. */
    @NonNull public final List<RestaurantOrderItem> orders;

    /** How many are waiting, whichever list is shown. */
    public final int waitingCount;

    /** The orders loaded and this list has none: show its "nothing here" text. */
    public final boolean empty;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    private RestaurantOrdersUiState(boolean loading, boolean showPast, @NonNull List<RestaurantOrderItem> orders,
                                    int waitingCount, boolean empty, @Nullable UiMessage message) {
        this.loading = loading;
        this.showPast = showPast;
        this.orders = orders;
        this.waitingCount = waitingCount;
        this.empty = empty;
        this.message = message;
    }

    static RestaurantOrdersUiState idle() {
        return new RestaurantOrdersUiState(false, false, Collections.emptyList(), 0, false, null);
    }

    RestaurantOrdersUiState withLoading(boolean loading) {
        return new RestaurantOrdersUiState(loading, showPast, orders, waitingCount, empty, message);
    }

    /** Switches lists before the orders loaded: nothing to show yet. */
    RestaurantOrdersUiState withShowPast(boolean showPast) {
        return new RestaurantOrdersUiState(loading, showPast, orders, waitingCount, empty, message);
    }

    RestaurantOrdersUiState withOrders(boolean showPast, @NonNull List<RestaurantOrderItem> orders, int waitingCount) {
        return new RestaurantOrdersUiState(loading, showPast, orders, waitingCount, orders.isEmpty(), message);
    }

    RestaurantOrdersUiState withMessage(@Nullable UiMessage message) {
        return new RestaurantOrdersUiState(loading, showPast, orders, waitingCount, empty, message);
    }
}
