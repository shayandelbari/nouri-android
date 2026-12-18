package com.shayanalejandra.nouri.ui.auth;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.auth.AuthCallback;
import com.shayanalejandra.nouri.data.auth.AuthError;
import com.shayanalejandra.nouri.data.auth.AuthRepository;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.dto.MeResponse;
import com.shayanalejandra.nouri.data.user.UserRepository;
import com.shayanalejandra.nouri.data.user.UserRole;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.FormValidation;
import com.shayanalejandra.nouri.ui.common.UiMessage;

/**
 * The login screen's logic and state. It survives screen rotation (the fragment does not),
 * so a sign-in in progress isn't lost. It has no Android views and no Firebase code.
 */
public class LoginViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final UserRepository userRepository;
    private final MutableLiveData<LoginUiState> state = new MutableLiveData<>(LoginUiState.idle());

    public LoginViewModel(@NonNull AuthRepository authRepository,
                          @NonNull UserRepository userRepository) {
        this.authRepository = authRepository;
        this.userRepository = userRepository;
    }

    /** Read-only for the fragment: only the ViewModel can change the state. */
    @NonNull
    public LiveData<LoginUiState> getState() {
        return state;
    }

    public void signIn(@NonNull String email, @NonNull String password) {
        LoginUiState current = state.getValue();
        if (current != null && current.loading) return;   // ignore double taps

        // 1. Check the form locally first: no point calling Firebase with an empty field.
        Integer emailError = null;
        if (email.isEmpty()) emailError = R.string.error_required;
        else if (!FormValidation.isValidEmail(email)) emailError = R.string.error_email_invalid;
        Integer passwordError = password.isEmpty() ? R.string.error_required : null;

        if (emailError != null || passwordError != null) {
            state.setValue(LoginUiState.fieldErrors(emailError, passwordError));
            return;
        }

        // 2. Ask Firebase (through the repository). The answer arrives later.
        state.setValue(LoginUiState.loading());
        authRepository.signIn(email, password, new AuthCallback<String>() {
            @Override
            public void onSuccess(@NonNull String uid) {
                loadAccount();
            }

            @Override
            public void onError(@NonNull AuthError error) {
                state.setValue(LoginUiState.message(UiMessage.error(AuthErrorMessages.of(error))));
            }
        });
    }

    /** After Firebase sign-in: ask our backend who this user is (their role). */
    private void loadAccount() {
        userRepository.getMe(new ApiCallback<MeResponse>() {
            @Override
            public void onSuccess(@NonNull MeResponse me) {
                UserRole role = me.getRole();
                // No profile yet: the backend refuses every other endpoint of the role until it
                // exists, so finish onboarding first. Same for clients and restaurants.
                if (role == UserRole.CLIENT) {
                    state.setValue(LoginUiState.goTo(me.isProfileComplete()
                            ? LoginUiState.Destination.CLIENT_HOME
                            : LoginUiState.Destination.CLIENT_PROFILE_SETUP));
                } else if (role == UserRole.RESTAURANT) {
                    // The home shows where the admin's review is at, so a PENDING profile goes there too.
                    state.setValue(LoginUiState.goTo(me.isProfileComplete()
                            ? LoginUiState.Destination.RESTAURANT_HOME
                            : LoginUiState.Destination.RESTAURANT_PROFILE_SETUP));
                } else {
                    // ADMIN, or a role this app version doesn't know: no screens for it here.
                    authRepository.signOut();
                    state.setValue(LoginUiState.message(UiMessage.error(R.string.error_admin_not_supported)));
                }
            }

            @Override
            public void onError(@NonNull ApiError error) {
                if (error == ApiError.NOT_FOUND) {
                    // Firebase account exists, backend account doesn't: sign-up stopped halfway.
                    // TODO(step 7): send them back to their role's onboarding.
                    state.setValue(LoginUiState.message(UiMessage.warning(R.string.error_account_not_set_up)));
                } else {
                    state.setValue(LoginUiState.message(UiMessage.error(ApiErrorMessages.of(error))));
                }
            }
        });
    }

    /** Called by the fragment after navigating, so it doesn't navigate twice. */
    public void onNavigated() {
        LoginUiState current = state.getValue();
        if (current != null && current.destination != null) {
            state.setValue(current.withoutDestination());
        }
    }

    /** Called by the fragment after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        LoginUiState current = state.getValue();
        if (current != null && current.message != null) {
            state.setValue(current.withoutMessage());
        }
    }

    /**
     * Tells Android how to create a LoginViewModel, since it needs an AuthRepository
     * in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final AuthRepository authRepository;
        private final UserRepository userRepository;

        public Factory(@NonNull AuthRepository authRepository,
                       @NonNull UserRepository userRepository) {
            this.authRepository = authRepository;
            this.userRepository = userRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(LoginViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new LoginViewModel(authRepository, userRepository));
        }
    }
}
