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
    /** Both steps succeeded: the screen moves on to the role's next onboarding step. Handled once. */
    public final boolean accountCreated;

    SignUpUiState(boolean loading, @Nullable Integer emailError, @Nullable Integer passwordError,
                  @Nullable Integer confirmPasswordError, @Nullable UiMessage message,
                  boolean accountCreated) {
        this.loading = loading;
        this.emailError = emailError;
        this.passwordError = passwordError;
        this.confirmPasswordError = confirmPasswordError;
        this.message = message;
        this.accountCreated = accountCreated;
    }

    static SignUpUiState idle() {
        return new SignUpUiState(false, null, null, null, null, false);
    }

    static SignUpUiState loading() {
        return new SignUpUiState(true, null, null, null, null, false);
    }

    static SignUpUiState fieldErrors(@Nullable Integer emailError, @Nullable Integer passwordError,
                                     @Nullable Integer confirmPasswordError) {
        return new SignUpUiState(false, emailError, passwordError, confirmPasswordError, null, false);
    }

    static SignUpUiState message(@NonNull UiMessage message) {
        return new SignUpUiState(false, null, null, null, message, false);
    }

    /** Account created, with the welcome toast. */
    static SignUpUiState created(@NonNull UiMessage message) {
        return new SignUpUiState(false, null, null, null, message, true);
    }

    SignUpUiState withoutMessage() {
        return new SignUpUiState(loading, emailError, passwordError, confirmPasswordError, null,
                accountCreated);
    }

    SignUpUiState withoutAccountCreated() {
        return new SignUpUiState(loading, emailError, passwordError, confirmPasswordError, message,
                false);
    }
}
