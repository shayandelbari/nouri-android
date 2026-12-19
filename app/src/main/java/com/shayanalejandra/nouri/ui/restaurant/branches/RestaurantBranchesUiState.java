package com.shayanalejandra.nouri.ui.restaurant.branches;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.Collections;
import java.util.List;

/** Everything the Branches tab needs to draw itself. Immutable, like LoginUiState. */
public final class RestaurantBranchesUiState {

    /** The first load, or changing a branch's status: show the progress bar. */
    public final boolean loading;

    /** Every branch, the permanently closed ones last. */
    @NonNull public final List<RestaurantBranchItem> branches;

    /** They loaded and there are none: show the "no branches yet" text. */
    public final boolean empty;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    private RestaurantBranchesUiState(boolean loading, @NonNull List<RestaurantBranchItem> branches,
                                      boolean empty, @Nullable UiMessage message) {
        this.loading = loading;
        this.branches = branches;
        this.empty = empty;
        this.message = message;
    }

    static RestaurantBranchesUiState idle() {
        return new RestaurantBranchesUiState(false, Collections.emptyList(), false, null);
    }

    RestaurantBranchesUiState withLoading(boolean loading) {
        return new RestaurantBranchesUiState(loading, branches, empty, message);
    }

    RestaurantBranchesUiState withBranches(@NonNull List<RestaurantBranchItem> branches) {
        return new RestaurantBranchesUiState(loading, branches, branches.isEmpty(), message);
    }

    RestaurantBranchesUiState withMessage(@Nullable UiMessage message) {
        return new RestaurantBranchesUiState(loading, branches, empty, message);
    }
}
