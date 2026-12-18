package com.shayanalejandra.nouri.ui.client.profile;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.auth.AuthRepository;
import com.shayanalejandra.nouri.data.client.ClientRepository;
import com.shayanalejandra.nouri.data.notification.DeviceRepository;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.dto.ClientResponse;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;

/**
 * The client Profile tab's logic and state: shows who is signed in, signs out, and deletes the
 * account. Editing the profile is its own screen (ClientProfileFragment).
 */
public class ClientAccountViewModel extends ViewModel {

    private final ClientRepository clientRepository;
    private final AuthRepository authRepository;
    private final DeviceRepository deviceRepository;
    private final MutableLiveData<ClientAccountUiState> state =
            new MutableLiveData<>(ClientAccountUiState.idle());

    public ClientAccountViewModel(@NonNull ClientRepository clientRepository,
                                  @NonNull AuthRepository authRepository,
                                  @NonNull DeviceRepository deviceRepository) {
        this.clientRepository = clientRepository;
        this.authRepository = authRepository;
        this.deviceRepository = deviceRepository;
    }

    @NonNull
    public LiveData<ClientAccountUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with idle(). */
    @NonNull
    private ClientAccountUiState current() {
        ClientAccountUiState current = state.getValue();
        return current == null ? ClientAccountUiState.idle() : current;
    }

    /** Called every time the tab is shown, so the name is up to date after editing the profile. */
    public void loadName() {
        clientRepository.getProfile(new ApiCallback<ClientResponse>() {
            @Override
            public void onSuccess(@NonNull ClientResponse profile) {
                state.setValue(current().withName(profile.getName()));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // Not worth a toast: the title just stays "Your profile".
            }
        });
    }

    /**
     * Stops this phone's push notifications first (the request needs the user's token, so it must
     * come before signing out), then signs out. Signs out even if that request fails: the backend
     * forgets devices that stop answering, and the next user's sign-in registers the phone again.
     */
    public void signOut() {
        if (current().loading) return;   // ignore double taps
        state.setValue(current().withLoading(true));
        deviceRepository.removeThisDevice(new ApiCallback<NoContent>() {
            @Override
            public void onSuccess(@NonNull NoContent result) {
                finishSignOut();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                finishSignOut();
            }
        });
    }

    private void finishSignOut() {
        authRepository.signOut();
        state.setValue(ClientAccountUiState.signedOut(null));
    }

    /** Only after the user confirmed in the dialog (ClientAccountFragment): this can't be undone. */
    public void deleteAccount() {
        if (current().loading) return;   // ignore double taps
        state.setValue(current().withLoading(true));
        clientRepository.deleteAccount(new ApiCallback<NoContent>() {
            @Override
            public void onSuccess(@NonNull NoContent result) {
                // The server deleted the Firebase account too; forget it on this phone as well.
                authRepository.signOut();
                state.setValue(ClientAccountUiState.signedOut(
                        UiMessage.success(R.string.client_account_deleted)));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // 409: an order is still in progress (pending payment or paid, not picked up).
                @StringRes int text = error == ApiError.CONFLICT
                        ? R.string.client_delete_error_open_order
                        : ApiErrorMessages.of(error);
                state.setValue(current().withLoading(false).withMessage(UiMessage.error(text)));
            }
        });
    }

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        if (current().message != null) {
            state.setValue(current().withMessage(null));
        }
    }

    /** Called by the screen after it went back to login, so it doesn't go twice. */
    public void onSignedOutHandled() {
        if (current().signedOut) {
            state.setValue(current().withoutSignedOut());
        }
    }

    /**
     * Tells Android how to create a ClientAccountViewModel, since it needs repositories
     * in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final ClientRepository clientRepository;
        private final AuthRepository authRepository;
        private final DeviceRepository deviceRepository;

        public Factory(@NonNull ClientRepository clientRepository,
                       @NonNull AuthRepository authRepository,
                       @NonNull DeviceRepository deviceRepository) {
            this.clientRepository = clientRepository;
            this.authRepository = authRepository;
            this.deviceRepository = deviceRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(ClientAccountViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new ClientAccountViewModel(clientRepository, authRepository, deviceRepository));
        }
    }
}
