package com.shayanalejandra.nouri.ui.restaurant.postings;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.catalogue.FoodItemRepository;
import com.shayanalejandra.nouri.data.catalogue.PostingRepository;
import com.shayanalejandra.nouri.data.catalogue.PostingStatus;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.data.remote.dto.FoodItemResponse;
import com.shayanalejandra.nouri.data.remote.dto.PostingResponse;
import com.shayanalejandra.nouri.data.restaurant.BranchRepository;
import com.shayanalejandra.nouri.data.restaurant.BranchStatus;
import com.shayanalejandra.nouri.ui.client.branch.PostingRules;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.LoadGroup;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The restaurant's Postings tab: what's on sale at every branch, and the drafts. Finished postings
 * (sold out, expired, cancelled) aren't listed, like on the web.
 */
public class RestaurantPostingsViewModel extends ViewModel {

    private static final Comparator<PostingResponse> ENDING_SOONEST = Comparator.comparing(
            PostingResponse::getExpiryDate, Comparator.nullsLast(Comparator.<String>naturalOrder()));

    private final PostingRepository postingRepository;
    private final FoodItemRepository foodItemRepository;
    private final BranchRepository branchRepository;
    private final MutableLiveData<RestaurantPostingsUiState> state =
            new MutableLiveData<>(RestaurantPostingsUiState.idle());

    /** As the server sent them; the rows are built from these. The postings are null until the first load. */
    @Nullable private List<PostingResponse> postings;
    private List<FoodItemResponse> foodItems = Collections.emptyList();
    private List<BranchResponse> branches = Collections.emptyList();
    /** The load that's running, if any. */
    @Nullable private LoadGroup loadGroup;
    /** A posting is being published or cancelled. */
    private boolean changing;

    public RestaurantPostingsViewModel(@NonNull PostingRepository postingRepository,
                                       @NonNull FoodItemRepository foodItemRepository,
                                       @NonNull BranchRepository branchRepository) {
        this.postingRepository = postingRepository;
        this.foodItemRepository = foodItemRepository;
        this.branchRepository = branchRepository;
    }

    @NonNull
    public LiveData<RestaurantPostingsUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with idle(). */
    @NonNull
    private RestaurantPostingsUiState current() {
        RestaurantPostingsUiState current = state.getValue();
        return current == null ? RestaurantPostingsUiState.idle() : current;
    }

    /** Called when the tab is shown, and when an order comes in (LiveUpdates): fewer are left then. */
    public void load() {
        if (loadGroup != null) loadGroup.cancel();   // its answers may already be too old
        if (postings == null) state.setValue(current().withLoading(true));

        LoadGroup group = new LoadGroup(() -> {
            loadGroup = null;
            state.setValue(current().withLoading(changing));
            show(current().showDrafts);
        }, error -> {
            loadGroup = null;
            state.setValue(current().withLoading(changing)
                    .withMessage(UiMessage.error(ApiErrorMessages.of(error))));
        });
        loadGroup = group;
        postingRepository.getMyPostings(group.add(loaded -> postings = loaded));
        foodItemRepository.getMyFoodItems(group.add(loaded -> foodItems = loaded));
        branchRepository.getMyBranches(group.add(loaded -> branches = loaded));
    }

    /** The "On sale" / "Drafts" switch. */
    public void showDrafts(boolean drafts) {
        if (current().showDrafts != drafts) show(drafts);
    }

    private void show(boolean drafts) {
        if (postings == null) {
            state.setValue(current().withShowDrafts(drafts));
            return;
        }
        Map<String, FoodItemResponse> foodById = new HashMap<>();
        for (FoodItemResponse food : foodItems) foodById.put(food.getId(), food);
        Map<String, String> branchNames = new HashMap<>();
        for (BranchResponse branch : branches) branchNames.put(branch.getId(), branch.getName());

        List<PostingResponse> sorted = new ArrayList<>(postings);
        sorted.sort(ENDING_SOONEST);
        List<RestaurantPostingItem> rows = new ArrayList<>();
        int draftCount = 0;
        for (PostingResponse posting : sorted) {
            boolean draft = posting.getStatus() == PostingStatus.DRAFT;
            if (draft) draftCount++;
            if (drafts ? !draft : !PostingRules.isAvailableNow(posting)) continue;
            RestaurantPostingItem row = RestaurantPostingItem.from(posting,
                    foodById.get(posting.getFoodItemId()), branchNames.get(posting.getBranchId()));
            if (row != null) rows.add(row);
        }
        state.setValue(current().withPostings(drafts, rows, draftCount));
    }

    /**
     * Where food can be posted now: the open branches. When there are none, it says what to do
     * first and returns an empty list.
     */
    @NonNull
    public List<BranchResponse> openBranches() {
        List<BranchResponse> open = new ArrayList<>();
        if (postings == null) {   // not loaded yet, or it failed
            if (loadGroup == null) load();
            return open;
        }
        for (BranchResponse branch : branches) {
            if (branch.getId() != null && branch.getStatus() == BranchStatus.OPEN) open.add(branch);
        }
        if (open.isEmpty()) {
            state.setValue(current().withMessage(UiMessage.warning(branches.isEmpty()
                    ? R.string.restaurant_posting_no_branch : R.string.restaurant_posting_no_open_branch)));
        }
        return open;
    }

    public void publish(@NonNull RestaurantPostingItem item) {
        if (startChange()) postingRepository.publishPosting(item.id, changed(R.string.restaurant_posting_published));
    }

    /** Takes it off sale, or discards a draft. */
    public void cancel(@NonNull RestaurantPostingItem item) {
        if (startChange()) postingRepository.cancelPosting(item.id, changed(item.draft
                ? R.string.restaurant_posting_discarded : R.string.restaurant_posting_cancelled));
    }

    /** Help function: false while another change is running (a double tap). */
    private boolean startChange() {
        if (changing) return false;
        changing = true;
        state.setValue(current().withLoading(true));
        return true;
    }

    @NonNull
    private ApiCallback<PostingResponse> changed(@StringRes int doneText) {
        return new ApiCallback<PostingResponse>() {
            @Override
            public void onSuccess(@NonNull PostingResponse posting) {
                changing = false;
                state.setValue(current().withLoading(false).withMessage(UiMessage.success(doneText)));
                load();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                onError(error, null);
            }

            @Override
            public void onError(@NonNull ApiError error, @Nullable String serverMessage) {
                changing = false;
                state.setValue(current().withLoading(false)
                        .withMessage(ApiErrorMessages.messageOf(error, serverMessage)));
                if (error == ApiError.CONFLICT) load();   // it changed meanwhile, e.g. it sold out
            }
        };
    }

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        if (current().message != null) state.setValue(current().withMessage(null));
    }

    /**
     * Tells Android how to create a RestaurantPostingsViewModel, since it needs repositories
     * in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final PostingRepository postingRepository;
        private final FoodItemRepository foodItemRepository;
        private final BranchRepository branchRepository;

        public Factory(@NonNull PostingRepository postingRepository, @NonNull FoodItemRepository foodItemRepository,
                       @NonNull BranchRepository branchRepository) {
            this.postingRepository = postingRepository;
            this.foodItemRepository = foodItemRepository;
            this.branchRepository = branchRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(RestaurantPostingsViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new RestaurantPostingsViewModel(
                    postingRepository, foodItemRepository, branchRepository));
        }
    }
}
