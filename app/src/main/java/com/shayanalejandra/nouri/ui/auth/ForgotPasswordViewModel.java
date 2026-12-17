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
import com.shayanalejandra.nouri.ui.common.FormValidation;
import com.shayanalejandra.nouri.ui.common.UiMessage;

/**
 * The forgot password screen's logic and state. Firebase sends the email and hosts the page where
 * the new password is chosen, so the app's part ends once the email is requested.
 */
public class ForgotPasswordViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final MutableLiveData<ForgotPasswordUiState> state =
            new MutableLiveData<>(ForgotPasswordUiState.idle());

    public ForgotPasswordViewModel(@NonNull AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    @NonNull
    public LiveData<ForgotPasswordUiState> getState() {
        return state;
    }

    public void sendResetLink(@NonNull String email) {
        ForgotPasswordUiState current = state.getValue();
        if (current != null && current.loading) return;   // ignore double taps

        if (email.isEmpty()) {
            state.setValue(ForgotPasswordUiState.emailError(R.string.error_required));
            return;
        }
        if (!FormValidation.isValidEmail(email)) {
            state.setValue(ForgotPasswordUiState.emailError(R.string.error_email_invalid));
            return;
        }

        state.setValue(ForgotPasswordUiState.loading());
        authRepository.sendPasswordReset(email, new AuthCallback<String>() {
            @Override
            public void onSuccess(@NonNull String sentTo) {
                state.setValue(ForgotPasswordUiState.sent(sentTo));
            }

            @Override
            public void onError(@NonNull AuthError error) {
                // There's no password here, so "invalid credentials" can only mean that
                // Firebase rejected the email's format.
                state.setValue(error == AuthError.INVALID_CREDENTIALS
                        ? ForgotPasswordUiState.emailError(R.string.error_email_invalid)
                        : ForgotPasswordUiState.message(UiMessage.error(AuthErrorMessages.of(error))));
            }
        });
    }

    /** "Nothing arrived? Try again": back to the form. */
    public void onTryAgain() {
        state.setValue(ForgotPasswordUiState.idle());
    }

    /** Called by the fragment after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        ForgotPasswordUiState current = state.getValue();
        if (current != null && current.message != null) {
            state.setValue(ForgotPasswordUiState.idle());
        }
    }

    /** Tells Android how to create this ViewModel with its repository (see LoginViewModel.Factory). */
    public static class Factory implements ViewModelProvider.Factory {

        private final AuthRepository authRepository;

        public Factory(@NonNull AuthRepository authRepository) {
            this.authRepository = authRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(ForgotPasswordViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new ForgotPasswordViewModel(authRepository));
        }
    }
}
