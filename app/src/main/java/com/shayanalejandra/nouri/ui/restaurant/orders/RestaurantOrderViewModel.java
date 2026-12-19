package com.shayanalejandra.nouri.ui.restaurant.orders;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.order.TransactionRepository;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.dto.TransactionResponse;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;

/**
 * The restaurant's order page: loads the order, confirms its pickup with the client's code, or
 * cancels it. The app never knows the right code: only the server can compare it.
 */
public class RestaurantOrderViewModel extends ViewModel {

    private static final String CODE_FORMAT = "[0-9]{6}";

    private final TransactionRepository transactionRepository;
    private final String orderId;
    private final MutableLiveData<RestaurantOrderUiState> state =
            new MutableLiveData<>(RestaurantOrderUiState.idle());
    /** Changes when confirming or cancelling starts: a reload that began before it is then too old. */
    private int actionNumber;

    public RestaurantOrderViewModel(@NonNull TransactionRepository transactionRepository, @NonNull String orderId) {
        this.transactionRepository = transactionRepository;
        this.orderId = orderId;
    }

    @NonNull
    public LiveData<RestaurantOrderUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with idle(). */
    @NonNull
    private RestaurantOrderUiState current() {
        RestaurantOrderUiState current = state.getValue();
        return current == null ? RestaurantOrderUiState.idle() : current;
    }

    /** Called when the page is shown, and when something new happens. Silent once the order is on screen. */
    public void load() {
        if (current().loading) return;   // an answer with the newest order is already on its way
        boolean first = current().order == null;
        int action = actionNumber;
        if (first) state.setValue(current().withLoading(true));
        transactionRepository.getOrder(orderId, new ApiCallback<TransactionResponse>() {
            @Override
            public void onSuccess(@NonNull TransactionResponse order) {
                if (action != actionNumber) return;
                state.setValue(current().withLoading(false).withOrder(order));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                if (!first) return;   // the order on screen stays
                state.setValue(current().withLoading(false)
                        .withMessage(UiMessage.error(error == ApiError.NOT_FOUND
                                ? R.string.restaurant_order_not_found : ApiErrorMessages.of(error))));
            }
        });
    }

    /** The client said its code. */
    public void confirmPickup(@NonNull String code) {
        if (current().loading) return;   // ignore double taps
        if (!code.matches(CODE_FORMAT)) {
            state.setValue(current().withCodeError(UiMessage.error(R.string.restaurant_order_code_invalid)));
            return;
        }
        actionNumber++;
        state.setValue(current().withCodeError(null).withLoading(true));
        transactionRepository.confirmPickup(orderId, code, new ApiCallback<TransactionResponse>() {
            @Override
            public void onSuccess(@NonNull TransactionResponse order) {
                state.setValue(current().withLoading(false).withOrder(order).withDone(true)
                        .withMessage(UiMessage.success(R.string.restaurant_order_picked_up)));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                onError(error, null);
            }

            @Override
            public void onError(@NonNull ApiError error, @Nullable String serverMessage) {
                UiMessage message = ApiErrorMessages.messageOf(error, serverMessage);
                if (error == ApiError.CONFLICT) {
                    // A wrong code, or the order isn't waiting anymore: the reload then removes the field.
                    state.setValue(current().withLoading(false).withCodeError(message));
                    load();
                } else {
                    state.setValue(current().withLoading(false).withMessage(message));
                }
            }
        });
    }

    /** Only after the user confirmed in the dialog: the client is refunded, and it can't be undone. */
    public void cancel(@NonNull String reason) {
        if (current().loading) return;
        String trimmed = reason.trim();
        if (trimmed.isEmpty()) {
            state.setValue(current().withMessage(UiMessage.error(R.string.restaurant_order_cancel_reason_required)));
            return;
        }
        actionNumber++;
        state.setValue(current().withLoading(true));
        transactionRepository.cancelByRestaurant(orderId, trimmed, new ApiCallback<TransactionResponse>() {
            @Override
            public void onSuccess(@NonNull TransactionResponse order) {
                state.setValue(current().withLoading(false).withOrder(order)
                        .withMessage(UiMessage.success(R.string.restaurant_order_cancelled)
                                .withTitle(R.string.restaurant_order_cancelled_title)));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                onError(error, null);
            }

            @Override
            public void onError(@NonNull ApiError error, @Nullable String serverMessage) {
                state.setValue(current().withLoading(false)
                        .withMessage(ApiErrorMessages.messageOf(error, serverMessage)));
                if (error == ApiError.CONFLICT) load();   // it changed meanwhile, e.g. picked up
            }
        });
    }

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        if (current().message != null) state.setValue(current().withMessage(null));
    }

    /** Called by the screen after it went back, so it doesn't go twice. */
    public void onDoneHandled() {
        if (current().done) state.setValue(current().withDone(false));
    }

    /**
     * Tells Android how to create a RestaurantOrderViewModel, since it needs constructor arguments
     * and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final TransactionRepository transactionRepository;
        private final String orderId;

        public Factory(@NonNull TransactionRepository transactionRepository, @NonNull String orderId) {
            this.transactionRepository = transactionRepository;
            this.orderId = orderId;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(RestaurantOrderViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new RestaurantOrderViewModel(transactionRepository, orderId));
        }
    }
}
