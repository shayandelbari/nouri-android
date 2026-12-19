package com.shayanalejandra.nouri.ui.restaurant.branches;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.List;

/** Everything the branch form needs to draw itself. Immutable, like LoginUiState. */
public final class RestaurantBranchFormUiState {

    /** Loading the branch or saving it: show the progress bar and disable the button. */
    public final boolean loading;

    /** The week, Monday first. */
    @NonNull public final List<DayHours> hours;

    /** The saved branch, to fill the address and phone with once (editing). See ClientProfileUiState.prefill. */
    @Nullable public final BranchResponse prefill;

    /** Error under the address, or null for none. */
    @Nullable public final UiMessage addressError;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    /** The branch was saved: the screen goes back. Handled once. */
    public final boolean saved;

    private RestaurantBranchFormUiState(boolean loading, @NonNull List<DayHours> hours,
                                        @Nullable BranchResponse prefill, @Nullable UiMessage addressError,
                                        @Nullable UiMessage message, boolean saved) {
        this.loading = loading;
        this.hours = hours;
        this.prefill = prefill;
        this.addressError = addressError;
        this.message = message;
        this.saved = saved;
    }

    static RestaurantBranchFormUiState idle() {
        return new RestaurantBranchFormUiState(false, DayHours.usualWeek(), null, null, null, false);
    }

    RestaurantBranchFormUiState withLoading(boolean loading) {
        return new RestaurantBranchFormUiState(loading, hours, prefill, addressError, message, saved);
    }

    RestaurantBranchFormUiState withHours(@NonNull List<DayHours> hours) {
        return new RestaurantBranchFormUiState(loading, hours, prefill, addressError, message, saved);
    }

    RestaurantBranchFormUiState withPrefill(@Nullable BranchResponse prefill) {
        return new RestaurantBranchFormUiState(loading, hours, prefill, addressError, message, saved);
    }

    RestaurantBranchFormUiState withAddressError(@Nullable UiMessage addressError) {
        return new RestaurantBranchFormUiState(loading, hours, prefill, addressError, message, saved);
    }

    RestaurantBranchFormUiState withMessage(@Nullable UiMessage message) {
        return new RestaurantBranchFormUiState(loading, hours, prefill, addressError, message, saved);
    }

    RestaurantBranchFormUiState withSaved(boolean saved) {
        return new RestaurantBranchFormUiState(loading, hours, prefill, addressError, message, saved);
    }
}
