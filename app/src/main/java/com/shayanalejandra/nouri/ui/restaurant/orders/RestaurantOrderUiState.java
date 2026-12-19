package com.shayanalejandra.nouri.ui.restaurant.orders;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.remote.dto.TransactionResponse;
import com.shayanalejandra.nouri.ui.common.UiMessage;

/** Everything the restaurant's order page needs to draw itself. Immutable, like LoginUiState. */
public final class RestaurantOrderUiState {

    /** The first load, or confirming / cancelling: show the progress bar and disable the buttons. */
    public final boolean loading;

    /** The order, or null until it loaded. */
    @Nullable public final TransactionResponse order;

    /** Error under the pickup code, or null for none. */
    @Nullable public final UiMessage codeError;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    /** The pickup was confirmed: the screen goes back, ready for the next client. Handled once. */
    public final boolean done;

    private RestaurantOrderUiState(boolean loading, @Nullable TransactionResponse order,
                                   @Nullable UiMessage codeError, @Nullable UiMessage message, boolean done) {
        this.loading = loading;
        this.order = order;
        this.codeError = codeError;
        this.message = message;
        this.done = done;
    }

    static RestaurantOrderUiState idle() {
        return new RestaurantOrderUiState(false, null, null, null, false);
    }

    RestaurantOrderUiState withLoading(boolean loading) {
        return new RestaurantOrderUiState(loading, order, codeError, message, done);
    }

    RestaurantOrderUiState withOrder(@NonNull TransactionResponse order) {
        return new RestaurantOrderUiState(loading, order, codeError, message, done);
    }

    RestaurantOrderUiState withCodeError(@Nullable UiMessage codeError) {
        return new RestaurantOrderUiState(loading, order, codeError, message, done);
    }

    RestaurantOrderUiState withMessage(@Nullable UiMessage message) {
        return new RestaurantOrderUiState(loading, order, codeError, message, done);
    }

    RestaurantOrderUiState withDone(boolean done) {
        return new RestaurantOrderUiState(loading, order, codeError, message, done);
    }
}
