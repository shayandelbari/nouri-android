package com.shayanalejandra.nouri.ui.auth;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

/**
 * Everything the forgot password screen needs to draw itself, at one moment in time.
 * Immutable: every change creates a new ForgotPasswordUiState.
 */
public final class ForgotPasswordUiState {

    /** A request is in progress: show the progress bar and disable the button. */
    public final boolean loading;

    /** Error under the email field, or null for none. */
    @Nullable @StringRes public final Integer emailError;

    /** A message to show once in a Snackbar, or null. */
    @Nullable @StringRes public final Integer message;

    /** Where the link was sent: show the confirmation instead of the form. Null until then. */
    @Nullable public final String sentTo;

    private ForgotPasswordUiState(boolean loading, @Nullable Integer emailError,
                                  @Nullable Integer message, @Nullable String sentTo) {
        this.loading = loading;
        this.emailError = emailError;
        this.message = message;
        this.sentTo = sentTo;
    }

    static ForgotPasswordUiState idle() {
        return new ForgotPasswordUiState(false, null, null, null);
    }

    static ForgotPasswordUiState loading() {
        return new ForgotPasswordUiState(true, null, null, null);
    }

    static ForgotPasswordUiState emailError(@StringRes int emailError) {
        return new ForgotPasswordUiState(false, emailError, null, null);
    }

    static ForgotPasswordUiState message(@StringRes int message) {
        return new ForgotPasswordUiState(false, null, message, null);
    }

    static ForgotPasswordUiState sent(@NonNull String email) {
        return new ForgotPasswordUiState(false, null, null, email);
    }
}
