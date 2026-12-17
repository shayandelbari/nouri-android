package com.shayanalejandra.nouri.ui.client.profile;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.client.ClientRepository;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.dto.ClientRequest;
import com.shayanalejandra.nouri.data.remote.dto.ClientResponse;
import com.shayanalejandra.nouri.data.shared.Allergen;
import com.shayanalejandra.nouri.data.shared.Location;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.List;

/**
 * The client profile form's logic and state. Shared by the setup screen (creates the profile,
 * POST /api/clients/me) and the edit screen (loads it, then PUT /api/clients/me); each passes
 * {@code editing}. Same idea as SignUpViewModel, which both sign-up screens share.
 */
public class ClientProfileViewModel extends ViewModel {

    private final ClientRepository clientRepository;
    private final boolean editing;
    private final MutableLiveData<ClientProfileUiState> state =
            new MutableLiveData<>(ClientProfileUiState.idle());

    /**
     * The location the server last sent (edit screen). Reused when the address wasn't changed,
     * so saving doesn't erase its coordinates; the form only edits the address.
     */
    @Nullable private Location savedLocation;

    /** Edit screen: the saved profile arrived. Until then, saving would overwrite it with an empty form. */
    private boolean profileLoaded = false;

    public ClientProfileViewModel(@NonNull ClientRepository clientRepository, boolean editing) {
        this.clientRepository = clientRepository;
        this.editing = editing;
        // Created once per screen (it survives rotation), so the profile is loaded once.
        if (editing) loadProfile();
    }

    @NonNull
    public LiveData<ClientProfileUiState> getState() {
        return state;
    }

    /** Edit screen: fetch the saved profile to fill the form with. */
    private void loadProfile() {
        state.setValue(ClientProfileUiState.loading());
        clientRepository.getProfile(new ApiCallback<ClientResponse>() {
            @Override
            public void onSuccess(@NonNull ClientResponse profile) {
                savedLocation = profile.getLocation();
                profileLoaded = true;
                state.setValue(ClientProfileUiState.loaded(profile));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                state.setValue(ClientProfileUiState.message(UiMessage.error(ApiErrorMessages.of(error))));
            }
        });
    }

    /**
     * Checks the form, then creates or updates the profile. Optional fields arrive as "" when
     * empty and are sent as null (not given).
     *
     * @param dob "yyyy-MM-dd" from the date picker, or "".
     */
    public void save(@NonNull String name, @NonNull String dob, @NonNull String phone,
                     @NonNull String address, boolean notifyFavorites,
                     @NonNull List<Allergen> allergenFilter) {
        ClientProfileUiState current = state.getValue();
        if (current != null && current.loading) return;   // ignore double taps

        // Edit screen whose profile failed to load: the form is empty, so try loading it again
        // instead of replacing the saved profile with it.
        if (editing && !profileLoaded) {
            loadProfile();
            return;
        }

        // 1. Check the form locally first. The backend only requires the name.
        if (name.isEmpty()) {
            state.setValue(ClientProfileUiState.nameError(R.string.error_required));
            return;
        }

        ClientRequest request = new ClientRequest(
                name,
                emptyToNull(dob),
                emptyToNull(phone),
                locationFor(address),
                notifyFavorites,
                allergenFilter);

        // 2. Send it. The answer arrives later, on the main thread.
        state.setValue(ClientProfileUiState.loading());
        if (editing) {
            clientRepository.updateProfile(request, saveCallback(R.string.client_profile_saved));
        } else {
            clientRepository.createProfile(request, saveCallback(R.string.client_profile_created));
        }
    }

    /** Same answer handling for create and update; only the success text differs. */
    @NonNull
    private ApiCallback<ClientResponse> saveCallback(@StringRes int successText) {
        return new ApiCallback<ClientResponse>() {
            @Override
            public void onSuccess(@NonNull ClientResponse profile) {
                savedLocation = profile.getLocation();
                state.setValue(ClientProfileUiState.saved(UiMessage.success(successText)));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // Create only. 409: the profile already exists (an earlier try reached the server
                // but the answer got lost). That's the result we wanted, like in SignUpViewModel.
                if (!editing && error == ApiError.CONFLICT) {
                    state.setValue(ClientProfileUiState.saved(UiMessage.success(successText)));
                } else {
                    state.setValue(ClientProfileUiState.message(UiMessage.error(ApiErrorMessages.of(error))));
                }
            }
        };
    }

    /** The address as a Location, keeping the saved coordinates if the address didn't change. */
    @Nullable
    private Location locationFor(@NonNull String address) {
        if (address.isEmpty()) return null;
        if (savedLocation != null && address.equals(savedLocation.getAddress())) return savedLocation;
        return new Location(address);
    }

    @Nullable
    private static String emptyToNull(@NonNull String value) {
        return value.isEmpty() ? null : value;
    }

    /** Called by the screen after filling the form, so a rotation doesn't overwrite the user's edits. */
    public void onPrefilled() {
        ClientProfileUiState current = state.getValue();
        if (current != null && current.prefill != null) {
            state.setValue(current.withoutPrefill());
        }
    }

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        ClientProfileUiState current = state.getValue();
        if (current != null && current.message != null) {
            state.setValue(current.withoutMessage());
        }
    }

    /** Called by the screen after it moved on, so it doesn't move on twice. */
    public void onSavedHandled() {
        ClientProfileUiState current = state.getValue();
        if (current != null && current.saved) {
            state.setValue(current.withoutSaved());
        }
    }

    /**
     * Tells Android how to create a ClientProfileViewModel, since it needs a ClientRepository
     * in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final ClientRepository clientRepository;
        private final boolean editing;

        public Factory(@NonNull ClientRepository clientRepository, boolean editing) {
            this.clientRepository = clientRepository;
            this.editing = editing;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(ClientProfileViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new ClientProfileViewModel(clientRepository, editing));
        }
    }
}
