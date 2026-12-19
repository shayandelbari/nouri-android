package com.shayanalejandra.nouri.ui.auth;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.shayanalejandra.nouri.ui.common.UiMessage;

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

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    /** Where to go now that the user is signed in, or null to stay. Handled once. */
    @Nullable public final SignedInScreen destination;

    LoginUiState(boolean loading, @Nullable Integer emailError, @Nullable Integer passwordError,
                 @Nullable UiMessage message, @Nullable SignedInScreen destination) {
        this.loading = loading;
        this.emailError = emailError;
        this.passwordError = passwordError;
        this.message = message;
        this.destination = destination;
    }

    static LoginUiState idle() {
        return new LoginUiState(false, null, null, null, null);
    }

    static LoginUiState loading() {
        return new LoginUiState(true, null, null, null, null);
    }

    static LoginUiState fieldErrors(@Nullable Integer emailError, @Nullable Integer passwordError) {
        return new LoginUiState(false, emailError, passwordError, null, null);
    }

    static LoginUiState message(@NonNull UiMessage message) {
        return new LoginUiState(false, null, null, message, null);
    }

    static LoginUiState goTo(@NonNull SignedInScreen destination) {
        return new LoginUiState(false, null, null, null, destination);
    }

    /** The same state with the message removed, after the screen has shown it. */
    LoginUiState withoutMessage() {
        return new LoginUiState(loading, emailError, passwordError, null, destination);
    }

    /** The same state with the destination removed, after the screen has navigated. */
    LoginUiState withoutDestination() {
        return new LoginUiState(loading, emailError, passwordError, message, null);
    }
}
