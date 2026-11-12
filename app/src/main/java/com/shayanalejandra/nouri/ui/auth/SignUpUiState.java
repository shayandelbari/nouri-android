package com.shayanalejandra.nouri.ui.auth;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

/** Everything the account form needs to draw itself. Immutable, like LoginUiState. */
public final class SignUpUiState {

    public final boolean loading;
    @Nullable @StringRes public final Integer emailError;
    @Nullable @StringRes public final Integer passwordError;
    @Nullable @StringRes public final Integer confirmPasswordError;
    /** A message to show once in a Snackbar, or null. */
    @Nullable @StringRes public final Integer message;

    SignUpUiState(boolean loading, @Nullable Integer emailError, @Nullable Integer passwordError,
                  @Nullable Integer confirmPasswordError, @Nullable Integer message) {
        this.loading = loading;
        this.emailError = emailError;
        this.passwordError = passwordError;
        this.confirmPasswordError = confirmPasswordError;
        this.message = message;
    }

    static SignUpUiState idle() {
        return new SignUpUiState(false, null, null, null, null);
    }

    static SignUpUiState loading() {
        return new SignUpUiState(true, null, null, null, null);
    }

    static SignUpUiState fieldErrors(@Nullable Integer emailError, @Nullable Integer passwordError,
                                     @Nullable Integer confirmPasswordError) {
        return new SignUpUiState(false, emailError, passwordError, confirmPasswordError, null);
    }

    static SignUpUiState message(@StringRes int message) {
        return new SignUpUiState(false, null, null, null, message);
    }

    SignUpUiState withoutMessage() {
        return new SignUpUiState(loading, emailError, passwordError, confirmPasswordError, null);
    }
}
