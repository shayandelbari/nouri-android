package com.shayanalejandra.nouri.ui.restaurant.branches;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.data.restaurant.BranchRepository;
import com.shayanalejandra.nouri.data.restaurant.BranchStatus;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** The Branches tab's logic and state: the restaurant's branches, and pausing, closing or reopening them. */
public class RestaurantBranchesViewModel extends ViewModel {

    /** Permanently closed ones last (false sorts before true), then by name. */
    private static final Comparator<RestaurantBranchItem> ORDER =
            Comparator.comparing((RestaurantBranchItem item) -> item.status == BranchStatus.CLOSED)
                    .thenComparing(item -> item.name == null ? "" : item.name);

    private final BranchRepository branchRepository;
    private final MutableLiveData<RestaurantBranchesUiState> state =
            new MutableLiveData<>(RestaurantBranchesUiState.idle());
    /** False until the first load worked: until then, loading shows the progress bar. */
    private boolean loaded;

    public RestaurantBranchesViewModel(@NonNull BranchRepository branchRepository) {
        this.branchRepository = branchRepository;
    }

    @NonNull
    public LiveData<RestaurantBranchesUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with idle(). */
    @NonNull
    private RestaurantBranchesUiState current() {
        RestaurantBranchesUiState current = state.getValue();
        return current == null ? RestaurantBranchesUiState.idle() : current;
    }

    /** Called every time the tab is shown, e.g. back from adding a branch. */
    public void load() {
        if (current().loading) return;
        if (!loaded) state.setValue(current().withLoading(true));
        branchRepository.getMyBranches(new ApiCallback<List<BranchResponse>>() {
            @Override
            public void onSuccess(@NonNull List<BranchResponse> branches) {
                loaded = true;
                List<RestaurantBranchItem> rows = new ArrayList<>(branches.size());
                for (BranchResponse branch : branches) {
                    RestaurantBranchItem item = RestaurantBranchItem.from(branch);
                    if (item != null) rows.add(item);
                }
                rows.sort(ORDER);
                state.setValue(current().withLoading(false).withBranches(rows));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                state.setValue(current().withLoading(false)
                        .withMessage(UiMessage.error(ApiErrorMessages.of(error))));
            }
        });
    }

    /** Reopens, pauses or closes a branch. The server refuses while it still has postings, and says so. */
    public void setStatus(@NonNull RestaurantBranchItem item, @NonNull BranchStatus status) {
        if (current().loading) return;   // one at a time
        state.setValue(current().withLoading(true));
        branchRepository.setStatus(item.id, status, new ApiCallback<BranchResponse>() {
            @Override
            public void onSuccess(@NonNull BranchResponse branch) {
                state.setValue(current().withLoading(false)
                        .withMessage(UiMessage.success(doneText(status))));
                load();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                onError(error, null);
            }

            @Override
            public void onError(@NonNull ApiError error, @Nullable String serverMessage) {
                state.setValue(current().withLoading(false)
                        .withMessage(ApiErrorMessages.messageOf(error, serverMessage)));
            }
        });
    }

    @StringRes
    private static int doneText(@NonNull BranchStatus status) {
        switch (status) {
            case OPEN: return R.string.restaurant_branch_reopened;
            case TEMPORARILY_CLOSED: return R.string.restaurant_branch_paused;
            case CLOSED:
            default: return R.string.restaurant_branch_closed;
        }
    }

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        if (current().message != null) state.setValue(current().withMessage(null));
    }

    /**
     * Tells Android how to create a RestaurantBranchesViewModel, since it needs a repository
     * in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final BranchRepository branchRepository;

        public Factory(@NonNull BranchRepository branchRepository) {
            this.branchRepository = branchRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(RestaurantBranchesViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new RestaurantBranchesViewModel(branchRepository));
        }
    }
}
