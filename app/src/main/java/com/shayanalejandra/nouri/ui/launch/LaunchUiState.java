package com.shayanalejandra.nouri.ui.launch;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.shayanalejandra.nouri.ui.auth.SignedInScreen;
import com.shayanalejandra.nouri.ui.common.UiMessage;

/** Everything the launch screen needs to draw itself. Immutable, like LoginUiState. */
public final class LaunchUiState {

    /** Asking the server who's signed in: show the progress bar. */
    public final boolean loading;

    /** Why it couldn't be checked, shown with a "Try again" button, or null. */
    @Nullable @StringRes public final Integer error;

    /** The user is signed in: the screen to open, or null. Handled once. */
    @Nullable public final SignedInScreen open;

    /** Nobody is signed in (anymore): go to login. Handled once. */
    public final boolean signInNeeded;

    /** Shown as a toast on the way to login (why the user has to sign in again), or null. */
    @Nullable public final UiMessage message;

    private LaunchUiState(boolean loading, @Nullable Integer error, @Nullable SignedInScreen open,
                          boolean signInNeeded, @Nullable UiMessage message) {
        this.loading = loading;
        this.error = error;
        this.open = open;
        this.signInNeeded = signInNeeded;
        this.message = message;
    }

    static LaunchUiState loading() {
        return new LaunchUiState(true, null, null, false, null);
    }

    static LaunchUiState error(@StringRes int error) {
        return new LaunchUiState(false, error, null, false, null);
    }

    static LaunchUiState open(@NonNull SignedInScreen screen) {
        return new LaunchUiState(false, null, screen, false, null);
    }

    static LaunchUiState signInNeeded(@Nullable UiMessage message) {
        return new LaunchUiState(false, null, null, true, message);
    }
}
