package com.shayanalejandra.nouri.ui.launch;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.auth.AuthRepository;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.dto.MeResponse;
import com.shayanalejandra.nouri.data.user.UserRepository;
import com.shayanalejandra.nouri.ui.auth.SignedInScreen;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;

/**
 * Decides where the app opens. Firebase keeps the user signed in on the phone between starts, but it
 * doesn't know their role or whether their profile exists, so our backend is asked (GET /api/me).
 */
public class LaunchViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final UserRepository userRepository;
    private final MutableLiveData<LaunchUiState> state = new MutableLiveData<>(LaunchUiState.loading());

    public LaunchViewModel(@NonNull AuthRepository authRepository, @NonNull UserRepository userRepository) {
        this.authRepository = authRepository;
        this.userRepository = userRepository;
        // Created once per screen (it survives rotation), so it's checked once.
        check();
    }

    @NonNull
    public LiveData<LaunchUiState> getState() {
        return state;
    }

    /** Called when the screen opens, and by "Try again". */
    public void check() {
        if (authRepository.getCurrentUserId() == null) {
            state.setValue(LaunchUiState.signInNeeded(null));
            return;
        }
        state.setValue(LaunchUiState.loading());
        userRepository.getMe(new ApiCallback<MeResponse>() {
            @Override
            public void onSuccess(@NonNull MeResponse me) {
                SignedInScreen screen = SignedInScreen.of(me);
                if (screen != null) {
                    state.setValue(LaunchUiState.open(screen));
                } else {
                    // No screens for this role here, same as in LoginViewModel.
                    authRepository.signOut();
                    state.setValue(LaunchUiState.signInNeeded(
                            UiMessage.error(R.string.error_admin_not_supported)));
                }
            }

            @Override
            public void onError(@NonNull ApiError error) {
                switch (error) {
                    case UNAUTHORIZED:
                        // The saved session isn't valid anymore, e.g. the account was deleted.
                        authRepository.signOut();
                        state.setValue(LaunchUiState.signInNeeded(
                                UiMessage.warning(R.string.error_session_expired)));
                        break;
                    case NOT_FOUND:
                        // Sign-up stopped before our backend's account was created. Login explains it.
                        authRepository.signOut();
                        state.setValue(LaunchUiState.signInNeeded(null));
                        break;
                    default:
                        // Offline, server down...: the session is fine, so don't make them sign in again.
                        state.setValue(LaunchUiState.error(ApiErrorMessages.of(error)));
                }
            }
        });
    }

    /**
     * Tells Android how to create a LaunchViewModel, since it needs repositories
     * in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final AuthRepository authRepository;
        private final UserRepository userRepository;

        public Factory(@NonNull AuthRepository authRepository, @NonNull UserRepository userRepository) {
            this.authRepository = authRepository;
            this.userRepository = userRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(LaunchViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new LaunchViewModel(authRepository, userRepository));
        }
    }
}
