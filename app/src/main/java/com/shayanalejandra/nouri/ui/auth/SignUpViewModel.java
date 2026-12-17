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
import com.shayanalejandra.nouri.data.remote.dto.CreateMeRequest.SignupRole;
import com.shayanalejandra.nouri.data.remote.dto.MeResponse;
import com.shayanalejandra.nouri.data.user.UserRepository;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.FormValidation;
import com.shayanalejandra.nouri.ui.common.UiMessage;

/**
 * Creates the account in two steps: the Firebase login, then our backend's account record
 * with the role (POST /api/me). Shared by the client and restaurant sign-up screens; each
 * passes its own role.
 */
public class SignUpViewModel extends ViewModel {

    /** Same as the web app's welcome toast after sign-up. */
    private static final UiMessage SIGNED_UP =
            UiMessage.success(R.string.sign_up_success).withTitle(R.string.sign_up_success_title);

    private final AuthRepository authRepository;
    private final UserRepository userRepository;
    private final SignupRole role;
    private final MutableLiveData<SignUpUiState> state = new MutableLiveData<>(SignUpUiState.idle());

    /** Step 1 succeeded on this screen: a retry should only redo step 2. */
    private boolean firebaseAccountCreated = false;

    public SignUpViewModel(@NonNull AuthRepository authRepository,
                           @NonNull UserRepository userRepository,
                           @NonNull SignupRole role) {
        this.authRepository = authRepository;
        this.userRepository = userRepository;
        this.role = role;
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

        // Step 1 already done: an earlier try on this screen created the Firebase account but
        // step 2 failed (e.g. no connection). Creating it again would fail with "email already
        // in use", so retry only step 2. (Not "is anyone signed in?": that could be an old
        // session from another account, or one deleted in the Firebase console.)
        if (firebaseAccountCreated) {
            createBackendAccount();
            return;
        }

        // Step 1: the Firebase account (email + password). Firebase signs the user in.
        authRepository.register(email, password, new AuthCallback<String>() {
            @Override
            public void onSuccess(@NonNull String uid) {
                firebaseAccountCreated = true;
                createBackendAccount();
            }

            @Override
            public void onError(@NonNull AuthError error) {
                state.setValue(SignUpUiState.message(UiMessage.error(AuthErrorMessages.of(error))));
            }
        });
    }

    /** Step 2: our backend's account record, with the role. The request carries the ID token. */
    private void createBackendAccount() {
        userRepository.createMe(role, new ApiCallback<MeResponse>() {
            @Override
            public void onSuccess(@NonNull MeResponse me) {
                state.setValue(SignUpUiState.created(SIGNED_UP));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // 409: the record already exists (an earlier try reached the server but the
                // answer got lost). That's the result we wanted.
                if (error == ApiError.CONFLICT) {
                    state.setValue(SignUpUiState.created(SIGNED_UP));
                } else {
                    state.setValue(SignUpUiState.message(UiMessage.error(ApiErrorMessages.of(error))));
                }
            }
        });
    }

    /** Called by the screen after it moved on, so it doesn't move on twice. */
    public void onAccountCreatedHandled() {
        SignUpUiState current = state.getValue();
        if (current != null && current.accountCreated) {
            state.setValue(current.withoutAccountCreated());
        }
    }

    public void onMessageShown() {
        SignUpUiState current = state.getValue();
        if (current != null && current.message != null) {
            state.setValue(current.withoutMessage());
        }
    }

    public static class Factory implements ViewModelProvider.Factory {

        private final AuthRepository authRepository;
        private final UserRepository userRepository;
        private final SignupRole role;

        public Factory(@NonNull AuthRepository authRepository,
                       @NonNull UserRepository userRepository,
                       @NonNull SignupRole role) {
            this.authRepository = authRepository;
            this.userRepository = userRepository;
            this.role = role;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(SignUpViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new SignUpViewModel(authRepository, userRepository, role));
        }
    }
}
