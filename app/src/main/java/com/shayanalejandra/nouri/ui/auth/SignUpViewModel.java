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

/**
 * Creates the Firebase account. Shared by the client and restaurant sign-up screens:
 * the account part is the same for both roles; what differs comes after it.
 */
public class SignUpViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final MutableLiveData<SignUpUiState> state = new MutableLiveData<>(SignUpUiState.idle());

    public SignUpViewModel(@NonNull AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    @NonNull
    public LiveData<SignUpUiState> getState() {
        return state;
    }

    public void createAccount(@NonNull String email, @NonNull String password,
                              @NonNull String confirmPassword) {
        SignUpUiState current = state.getValue();
        if (current != null && current.loading) return;   // ignore double taps

        Integer emailError = null;
        if (email.isEmpty()) emailError = R.string.error_required;
        else if (!FormValidation.isValidEmail(email)) emailError = R.string.error_email_invalid;

        // Unlike login, sign-up sets the password, so it enforces the length rule.
        Integer passwordError = null;
        if (password.isEmpty()) passwordError = R.string.error_required;
        else if (password.length() < FormValidation.MIN_PASSWORD_LENGTH) {
            passwordError = R.string.error_password_too_short;
        }

        Integer confirmPasswordError = null;
        if (confirmPassword.isEmpty()) confirmPasswordError = R.string.error_required;
        else if (!confirmPassword.equals(password)) {
            confirmPasswordError = R.string.error_passwords_mismatch;
        }

        if (emailError != null || passwordError != null || confirmPasswordError != null) {
            state.setValue(SignUpUiState.fieldErrors(emailError, passwordError, confirmPasswordError));
            return;
        }

        state.setValue(SignUpUiState.loading());
        authRepository.register(email, password, new AuthCallback<String>() {
            @Override
            public void onSuccess(@NonNull String uid) {
                // TODO(backend): create the user's profile with their role (POST /api/users),
                //  then continue to that role's next onboarding step.
                state.setValue(SignUpUiState.message(R.string.sign_up_success));
            }

            @Override
            public void onError(@NonNull AuthError error) {
                state.setValue(SignUpUiState.message(AuthErrorMessages.of(error)));
            }
        });
    }

    public void onMessageShown() {
        SignUpUiState current = state.getValue();
        if (current != null && current.message != null) {
            state.setValue(current.withoutMessage());
        }
    }

    public static class Factory implements ViewModelProvider.Factory {

        private final AuthRepository authRepository;

        public Factory(@NonNull AuthRepository authRepository) {
            this.authRepository = authRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(SignUpViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new SignUpViewModel(authRepository));
        }
    }
}
