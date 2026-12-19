package com.shayanalejandra.nouri.ui.restaurant.branches;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.dto.BranchRequest;
import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.data.restaurant.BranchRepository;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The branch form's logic and state, to add a branch or edit one. The server finds the address on the
 * map, so only it can say that an address is wrong; its message is shown under the field.
 */
public class RestaurantBranchFormViewModel extends ViewModel {

    private final BranchRepository branchRepository;
    /** The branch being edited, or null for a new one. */
    @Nullable private final String branchId;
    private final MutableLiveData<RestaurantBranchFormUiState> state =
            new MutableLiveData<>(RestaurantBranchFormUiState.idle());

    /** Editing: the branch as it's saved. Until it loaded, saving would replace it with an empty form. */
    @Nullable private BranchResponse original;

    /** Which time the open time picker is for. Kept here, so it's still known after a rotation. */
    @Nullable private DayOfWeek pickingDay;
    private boolean pickingOpening;

    public RestaurantBranchFormViewModel(@NonNull BranchRepository branchRepository, @Nullable String branchId) {
        this.branchRepository = branchRepository;
        this.branchId = branchId;
        // Created once per screen (it survives rotation), so the branch is loaded once.
        if (branchId != null) loadBranch(branchId);
    }

    @NonNull
    public LiveData<RestaurantBranchFormUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with idle(). */
    @NonNull
    private RestaurantBranchFormUiState current() {
        RestaurantBranchFormUiState current = state.getValue();
        return current == null ? RestaurantBranchFormUiState.idle() : current;
    }

    private void loadBranch(@NonNull String id) {
        state.setValue(current().withLoading(true));
        branchRepository.getBranch(id, new ApiCallback<BranchResponse>() {
            @Override
            public void onSuccess(@NonNull BranchResponse branch) {
                original = branch;
                state.setValue(current().withLoading(false).withHours(DayHours.weekOf(branch)).withPrefill(branch));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                state.setValue(current().withLoading(false)
                        .withMessage(UiMessage.error(ApiErrorMessages.of(error))));
            }
        });
    }

    // Opening hours

    public void setOpen(@NonNull DayOfWeek day, boolean open) {
        DayHours row = current().hours.get(day.ordinal());
        if (row.open != open) replace(row.withOpen(open));
    }

    /** A time was tapped: the picker that opens is for this one. Returns the time it has now. */
    @NonNull
    public LocalTime startPicking(@NonNull DayOfWeek day, boolean opening) {
        pickingDay = day;
        pickingOpening = opening;
        DayHours row = current().hours.get(day.ordinal());
        return opening ? row.opens : row.closes;
    }

    public void onTimePicked(@NonNull LocalTime time) {
        if (pickingDay == null) return;
        DayHours row = current().hours.get(pickingDay.ordinal());
        replace(pickingOpening ? row.withOpens(time) : row.withCloses(time));
    }

    private void replace(@NonNull DayHours row) {
        List<DayHours> hours = new ArrayList<>(current().hours);
        hours.set(row.day.ordinal(), row);   // DayOfWeek's order is the list's: Monday first
        state.setValue(current().withHours(hours));
    }

    // Saving

    /** @param phone optional: "" when it's empty. */
    public void save(@NonNull String address, @NonNull String phone) {
        if (current().loading) return;   // ignore double taps
        if (branchId != null && original == null) {
            loadBranch(branchId);   // it failed to load earlier: try again instead of saving an empty form
            return;
        }
        state.setValue(current().withAddressError(
                address.isEmpty() ? UiMessage.error(R.string.error_required) : null));
        if (address.isEmpty()) return;

        List<BranchRequest.OpenDay> openDays = new ArrayList<>();
        for (DayHours row : current().hours) {
            if (!row.open) continue;
            if (row.opens.equals(row.closes)) {
                state.setValue(current().withMessage(UiMessage.error(R.string.restaurant_branch_hours_same)));
                return;
            }
            openDays.add(new BranchRequest.OpenDay(row.day, row.opens, row.closes));
        }

        BranchRequest request = new BranchRequest(address, phone.isEmpty() ? null : phone, openDays,
                original == null ? Collections.emptyList() : original.getSpecialHours());
        state.setValue(current().withLoading(true));
        if (branchId == null) branchRepository.createBranch(request, saveCallback());
        else branchRepository.updateBranch(branchId, request, saveCallback());
    }

    /** The same answer handling for adding and editing. */
    @NonNull
    private ApiCallback<BranchResponse> saveCallback() {
        return new ApiCallback<BranchResponse>() {
            @Override
            public void onSuccess(@NonNull BranchResponse branch) {
                state.setValue(current().withLoading(false).withSaved(true).withMessage(UiMessage.success(
                        branchId == null ? R.string.restaurant_branch_added : R.string.restaurant_branch_saved)));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                onError(error, null);
            }

            @Override
            public void onError(@NonNull ApiError error, @Nullable String serverMessage) {
                UiMessage message = ApiErrorMessages.messageOf(error, serverMessage);
                RestaurantBranchFormUiState now = current().withLoading(false);
                // The form already checked everything else, so a 400 is about the address: mark that field.
                state.setValue(error == ApiError.BAD_REQUEST ? now.withAddressError(message) : now.withMessage(message));
            }
        };
    }

    /** Called by the screen after filling the form, so a rotation doesn't overwrite the user's edits. */
    public void onPrefilled() {
        if (current().prefill != null) state.setValue(current().withPrefill(null));
    }

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        if (current().message != null) state.setValue(current().withMessage(null));
    }

    /** Called by the screen after it went back, so it doesn't go twice. */
    public void onSavedHandled() {
        if (current().saved) state.setValue(current().withSaved(false));
    }

    /**
     * Tells Android how to create a RestaurantBranchFormViewModel, since it needs constructor arguments
     * and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final BranchRepository branchRepository;
        @Nullable private final String branchId;

        public Factory(@NonNull BranchRepository branchRepository, @Nullable String branchId) {
            this.branchRepository = branchRepository;
            this.branchId = branchId;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(RestaurantBranchFormViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new RestaurantBranchFormViewModel(branchRepository, branchId));
        }
    }
}
