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

import java.util.regex.Pattern;

/**
 * The login screen's logic and state. It survives screen rotation (the fragment does not),
 * so a sign-in in progress isn't lost. It has no Android views and no Firebase code.
 */
public class LoginViewModel extends ViewModel {

    // Plain Java instead of android.util.Patterns, so this class can be unit tested
    // without an Android device.
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final AuthRepository authRepository;
    private final MutableLiveData<LoginUiState> state = new MutableLiveData<>(LoginUiState.idle());

    public LoginViewModel(@NonNull AuthRepository authRepository) {
        this.authRepository = authRepository;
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
        else if (!EMAIL.matcher(email).matches()) emailError = R.string.error_email_invalid;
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
                // TODO(step 7): go to the home screen instead.
                state.setValue(LoginUiState.message(R.string.login_success));
            }

            @Override
            public void onError(@NonNull AuthError error) {
                state.setValue(LoginUiState.message(AuthErrorMessages.of(error)));
            }
        });
    }

    /** Called by the fragment after showing the Snackbar, so rotation doesn't show it again. */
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

        public Factory(@NonNull AuthRepository authRepository) {
            this.authRepository = authRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(LoginViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new LoginViewModel(authRepository));
        }
    }
}
