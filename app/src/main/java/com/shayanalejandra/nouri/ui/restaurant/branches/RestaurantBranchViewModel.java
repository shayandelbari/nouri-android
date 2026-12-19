package com.shayanalejandra.nouri.ui.restaurant.branches;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.data.restaurant.BranchRepository;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;

/** The branch page's logic and state: loads one of the restaurant's branches. */
public class RestaurantBranchViewModel extends ViewModel {

    private final BranchRepository branchRepository;
    private final String branchId;
    private final MutableLiveData<RestaurantBranchUiState> state =
            new MutableLiveData<>(RestaurantBranchUiState.idle());

    public RestaurantBranchViewModel(@NonNull BranchRepository branchRepository, @NonNull String branchId) {
        this.branchRepository = branchRepository;
        this.branchId = branchId;
    }

    @NonNull
    public LiveData<RestaurantBranchUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with idle(). */
    @NonNull
    private RestaurantBranchUiState current() {
        RestaurantBranchUiState current = state.getValue();
        return current == null ? RestaurantBranchUiState.idle() : current;
    }

    /** Called every time the page is shown, e.g. back from editing the branch. */
    public void load() {
        if (current().loading) return;
        if (current().branch == null) state.setValue(current().withLoading(true));
        branchRepository.getBranch(branchId, new ApiCallback<BranchResponse>() {
            @Override
            public void onSuccess(@NonNull BranchResponse branch) {
                state.setValue(current().withLoading(false).withBranch(branch));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                state.setValue(current().withLoading(false).withMessage(UiMessage.error(
                        error == ApiError.NOT_FOUND
                                ? R.string.restaurant_branch_not_found : ApiErrorMessages.of(error))));
            }
        });
    }

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        if (current().message != null) state.setValue(current().withMessage(null));
    }

    /**
     * Tells Android how to create a RestaurantBranchViewModel, since it needs constructor arguments
     * and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final BranchRepository branchRepository;
        private final String branchId;

        public Factory(@NonNull BranchRepository branchRepository, @NonNull String branchId) {
            this.branchRepository = branchRepository;
            this.branchId = branchId;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(RestaurantBranchViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new RestaurantBranchViewModel(branchRepository, branchId));
        }
    }
}
