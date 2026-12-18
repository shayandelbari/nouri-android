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
    @Nullable public final Destination destination;

    /** The screens login can send a signed-in user to. */
    public enum Destination {
        /** A client whose profile exists. */
        CLIENT_HOME,
        /** A client who hasn't created their profile yet (sign-up stopped after the account). */
        CLIENT_PROFILE_SETUP,
        /** A restaurant whose profile exists, in any status (pending, approved, rejected, suspended). */
        RESTAURANT_HOME,
        /** A restaurant that hasn't created its profile yet (sign-up stopped after the account). */
        RESTAURANT_PROFILE_SETUP
    }

    LoginUiState(boolean loading, @Nullable Integer emailError, @Nullable Integer passwordError,
                 @Nullable UiMessage message, @Nullable Destination destination) {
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

    static LoginUiState goTo(@NonNull Destination destination) {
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
