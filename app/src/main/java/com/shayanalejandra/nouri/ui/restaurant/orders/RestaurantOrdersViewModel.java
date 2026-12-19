package com.shayanalejandra.nouri.ui.restaurant.orders;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.data.order.TransactionRepository;
import com.shayanalejandra.nouri.data.order.TransactionStatus;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.dto.TransactionResponse;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The restaurant's Orders tab: every branch's paid orders, split in two lists. Waiting for pickup
 * (the ones ending soonest first), and past ones (newest first). Unpaid orders are left out, like on
 * the web: the client is still paying, or never did, so there's nothing to prepare.
 */
public class RestaurantOrdersViewModel extends ViewModel {

    /**
     * When a pickup time runs out, the backend marks the order "not picked up" within a minute
     * (OrderScheduler) and sends a notification. In case that one gets lost, the list is loaded again
     * this long after.
     */
    private static final Duration NO_SHOW_DELAY = Duration.ofSeconds(75);

    private static final Comparator<TransactionResponse> ENDING_SOONEST = Comparator.comparing(
            (TransactionResponse order) -> OrderTexts.parse(order.getPickupEnd()),
            Comparator.nullsLast(Comparator.<Instant>naturalOrder()));
    private static final Comparator<TransactionResponse> NEWEST = Comparator.comparing(
            (TransactionResponse order) -> OrderTexts.parse(order.getPaidAt()),
            Comparator.nullsLast(Comparator.<Instant>reverseOrder()));

    private final TransactionRepository transactionRepository;
    private final MutableLiveData<RestaurantOrdersUiState> state =
            new MutableLiveData<>(RestaurantOrdersUiState.idle());

    /** As the server sent them; the rows are built from these. Null until the first load. */
    @Nullable private List<TransactionResponse> orders;
    /** When the list on screen was asked for. */
    @NonNull private Instant loadedAt = Instant.EPOCH;
    private boolean requestRunning;
    /** Something new happened while a request was running: its answer may be too old. */
    private boolean loadAgain;

    public RestaurantOrdersViewModel(@NonNull TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @NonNull
    public LiveData<RestaurantOrdersUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with idle(). */
    @NonNull
    private RestaurantOrdersUiState current() {
        RestaurantOrdersUiState current = state.getValue();
        return current == null ? RestaurantOrdersUiState.idle() : current;
    }

    /** Called when the tab is shown, and each time something new happens (LiveUpdates). */
    public void load() {
        if (requestRunning) {
            loadAgain = true;
            return;
        }
        requestRunning = true;
        Instant askedAt = Instant.now();
        if (orders == null) state.setValue(current().withLoading(true));
        transactionRepository.getRestaurantOrders(new ApiCallback<List<TransactionResponse>>() {
            @Override
            public void onSuccess(@NonNull List<TransactionResponse> result) {
                orders = result;
                loadedAt = askedAt;
                state.setValue(current().withLoading(false));
                showOrders(current().showPast);
                finished();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                state.setValue(current().withLoading(false)
                        .withMessage(UiMessage.error(ApiErrorMessages.of(error))));
                finished();
            }
        });
    }

    private void finished() {
        requestRunning = false;
        if (!loadAgain) return;
        loadAgain = false;
        load();
    }

    /** The "Waiting" / "Past" switch. */
    public void showPast(boolean past) {
        if (current().showPast != past) showOrders(past);
    }

    /** Called every few seconds: the minutes left go down, and orders whose time ran out are looked up again. */
    public void tick() {
        if (orders == null) return;
        showOrders(current().showPast);
        Instant now = Instant.now();
        for (TransactionResponse order : orders) {
            Instant end = order.getStatus() == TransactionStatus.PAID ? OrderTexts.parse(order.getPickupEnd()) : null;
            if (end == null) continue;
            Instant checkAt = end.plus(NO_SHOW_DELAY);
            // Once per order: after that load, loadedAt is later than checkAt.
            if (checkAt.isBefore(now) && checkAt.isAfter(loadedAt) && !requestRunning) {
                load();
                return;
            }
        }
    }

    private void showOrders(boolean past) {
        if (orders == null) {
            state.setValue(current().withShowPast(past));
            return;
        }
        List<TransactionResponse> shown = new ArrayList<>();
        int waitingCount = 0;
        for (TransactionResponse order : orders) {
            // Without an id or a status (unknown to this app version) there's nothing to show.
            if (order.getId() == null || order.getStatus() == null || order.getPaidAt() == null) continue;
            boolean waiting = order.getStatus() == TransactionStatus.PAID;
            if (waiting) waitingCount++;
            if (waiting != past) shown.add(order);
        }
        shown.sort(past ? NEWEST : ENDING_SOONEST);
        List<RestaurantOrderItem> rows = new ArrayList<>(shown.size());
        for (TransactionResponse order : shown) rows.add(RestaurantOrderItem.from(order));
        state.setValue(current().withOrders(past, rows, waitingCount));
    }

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        if (current().message != null) state.setValue(current().withMessage(null));
    }

    /**
     * Tells Android how to create a RestaurantOrdersViewModel, since it needs a repository
     * in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final TransactionRepository transactionRepository;

        public Factory(@NonNull TransactionRepository transactionRepository) {
            this.transactionRepository = transactionRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(RestaurantOrdersViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new RestaurantOrdersViewModel(transactionRepository));
        }
    }
}
