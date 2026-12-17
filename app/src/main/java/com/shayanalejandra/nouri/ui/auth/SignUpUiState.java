package com.shayanalejandra.nouri.ui.auth;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.shayanalejandra.nouri.ui.common.UiMessage;

/** Everything the account form needs to draw itself. Immutable, like LoginUiState. */
public final class SignUpUiState {

    public final boolean loading;
    @Nullable @StringRes public final Integer emailError;
    @Nullable @StringRes public final Integer passwordError;
    @Nullable @StringRes public final Integer confirmPasswordError;
    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    SignUpUiState(boolean loading, @Nullable Integer emailError, @Nullable Integer passwordError,
                  @Nullable Integer confirmPasswordError, @Nullable UiMessage message) {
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

    static SignUpUiState message(@NonNull UiMessage message) {
        return new SignUpUiState(false, null, null, null, message);
    }

    SignUpUiState withoutMessage() {
        return new SignUpUiState(loading, emailError, passwordError, confirmPasswordError, null);
    }
}
