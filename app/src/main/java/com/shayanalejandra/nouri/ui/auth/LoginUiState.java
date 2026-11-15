package com.shayanalejandra.nouri.ui.auth;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

/**
 * Everything the login screen needs to draw itself, at one moment in time.
 * Immutable: every change creates a new LoginUiState.
 */
public final class LoginUiState {

    /** A request is in progress: show the progress bar and disable the button. */
    public final boolean loading;

    /** Error under the email field, or null for none. */
    @Nullable @StringRes public final Integer emailError;

    /** Error under the password field, or null for none. */
    @Nullable @StringRes public final Integer passwordError;

    /** A message to show once in a Snackbar, or null. */
    @Nullable @StringRes public final Integer message;

    LoginUiState(boolean loading, @Nullable Integer emailError,
                 @Nullable Integer passwordError, @Nullable Integer message) {
        this.loading = loading;
        this.emailError = emailError;
        this.passwordError = passwordError;
        this.message = message;
    }

    static LoginUiState idle() {
        return new LoginUiState(false, null, null, null);
    }

    static LoginUiState loading() {
        return new LoginUiState(true, null, null, null);
    }

    static LoginUiState fieldErrors(@Nullable Integer emailError, @Nullable Integer passwordError) {
        return new LoginUiState(false, emailError, passwordError, null);
    }

    static LoginUiState message(@StringRes int message) {
        return new LoginUiState(false, null, null, message);
    }

    /** The same state with the message removed, after the screen has shown it. */
    LoginUiState withoutMessage() {
        return new LoginUiState(loading, emailError, passwordError, null);
    }
}
