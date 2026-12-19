package com.shayanalejandra.nouri.ui.restaurant.account;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.data.auth.AuthRepository;
import com.shayanalejandra.nouri.data.notification.DeviceRepository;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.NoContent;

/** The restaurant Account tab's logic and state: signing out, for now. */
public class RestaurantAccountViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final DeviceRepository deviceRepository;
    private final MutableLiveData<RestaurantAccountUiState> state =
            new MutableLiveData<>(RestaurantAccountUiState.idle());

    public RestaurantAccountViewModel(@NonNull AuthRepository authRepository,
                                      @NonNull DeviceRepository deviceRepository) {
        this.authRepository = authRepository;
        this.deviceRepository = deviceRepository;
    }

    @NonNull
    public LiveData<RestaurantAccountUiState> getState() {
        return state;
    }

    /**
     * Stops this phone's push notifications first (the request needs the user's token, so it must
     * come before signing out), then signs out, even if that request fails. Same as
     * ClientAccountViewModel.signOut().
     */
    public void signOut() {
        RestaurantAccountUiState current = state.getValue();
        if (current != null && (current.loading || current.signedOut)) return;   // ignore double taps
        state.setValue(RestaurantAccountUiState.loading());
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
        state.setValue(RestaurantAccountUiState.signedOut());
    }

    /** Called by the screen after it went back to login, so it doesn't go twice. */
    public void onSignedOutHandled() {
        state.setValue(RestaurantAccountUiState.idle());
    }

    /**
     * Tells Android how to create a RestaurantAccountViewModel, since it needs repositories
     * in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final AuthRepository authRepository;
        private final DeviceRepository deviceRepository;

        public Factory(@NonNull AuthRepository authRepository, @NonNull DeviceRepository deviceRepository) {
            this.authRepository = authRepository;
            this.deviceRepository = deviceRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(RestaurantAccountViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new RestaurantAccountViewModel(authRepository, deviceRepository));
        }
    }
}
