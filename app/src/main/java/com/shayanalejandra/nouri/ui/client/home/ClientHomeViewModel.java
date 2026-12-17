package com.shayanalejandra.nouri.ui.client.home;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.data.auth.AuthRepository;
import com.shayanalejandra.nouri.data.client.ClientRepository;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.dto.ClientResponse;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;

/**
 * The client home's logic and state: loads the profile for the greeting, and signs out.
 * Browsing food, favorites, cart and orders get added in their own steps.
 */
public class ClientHomeViewModel extends ViewModel {

    private final ClientRepository clientRepository;
    private final AuthRepository authRepository;
    private final MutableLiveData<ClientHomeUiState> state =
            new MutableLiveData<>(ClientHomeUiState.idle());

    public ClientHomeViewModel(@NonNull ClientRepository clientRepository,
                               @NonNull AuthRepository authRepository) {
        this.clientRepository = clientRepository;
        this.authRepository = authRepository;
    }

    @NonNull
    public LiveData<ClientHomeUiState> getState() {
        return state;
    }

    /**
     * Fetches the profile. The screen calls this every time it's shown, so the greeting is
     * up to date after the client edits their profile.
     */
    public void loadProfile() {
        ClientHomeUiState current = state.getValue();
        if (current == null) current = ClientHomeUiState.idle();
        if (current.loading) return;   // already on its way

        state.setValue(current.asLoading());
        clientRepository.getProfile(new ApiCallback<ClientResponse>() {
            @Override
            public void onSuccess(@NonNull ClientResponse profile) {
                state.setValue(ClientHomeUiState.loaded(profile.getName()));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // Keep the name we already had (if any); only add the error toast.
                ClientHomeUiState now = state.getValue();
                if (now == null) now = ClientHomeUiState.idle();
                state.setValue(now.withMessage(UiMessage.error(ApiErrorMessages.of(error))));
            }
        });
    }

    public void signOut() {
        authRepository.signOut();
        state.setValue(ClientHomeUiState.signedOut());
    }

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        ClientHomeUiState current = state.getValue();
        if (current != null && current.message != null) {
            state.setValue(current.withoutMessage());
        }
    }

    /** Called by the screen after it went back to login, so it doesn't go twice. */
    public void onSignedOutHandled() {
        ClientHomeUiState current = state.getValue();
        if (current != null && current.signedOut) {
            state.setValue(current.withoutSignedOut());
        }
    }

    /**
     * Tells Android how to create a ClientHomeViewModel, since it needs repositories
     * in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final ClientRepository clientRepository;
        private final AuthRepository authRepository;

        public Factory(@NonNull ClientRepository clientRepository,
                       @NonNull AuthRepository authRepository) {
            this.clientRepository = clientRepository;
            this.authRepository = authRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(ClientHomeViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new ClientHomeViewModel(clientRepository, authRepository));
        }
    }
}
