package com.shayanalejandra.nouri.ui.restaurant.branches;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.ui.common.UiMessage;

/** Everything the branch's page needs to draw itself. Immutable, like LoginUiState. */
public final class RestaurantBranchUiState {

    /** The first load: show the progress bar. */
    public final boolean loading;

    /** The branch, or null until it loaded. */
    @Nullable public final BranchResponse branch;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    private RestaurantBranchUiState(boolean loading, @Nullable BranchResponse branch, @Nullable UiMessage message) {
        this.loading = loading;
        this.branch = branch;
        this.message = message;
    }

    static RestaurantBranchUiState idle() {
        return new RestaurantBranchUiState(false, null, null);
    }

    RestaurantBranchUiState withLoading(boolean loading) {
        return new RestaurantBranchUiState(loading, branch, message);
    }

    RestaurantBranchUiState withBranch(@NonNull BranchResponse branch) {
        return new RestaurantBranchUiState(loading, branch, message);
    }

    RestaurantBranchUiState withMessage(@Nullable UiMessage message) {
        return new RestaurantBranchUiState(loading, branch, message);
    }
}
