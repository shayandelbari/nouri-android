package com.shayanalejandra.nouri.ui.client.profile;

import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.ui.common.UiMessage;

/** Everything the client Profile tab needs to draw itself. Immutable, like LoginUiState. */
public final class ClientAccountUiState {

    /** Deleting the account: show the progress bar and disable the buttons. */
    public final boolean loading;

    /** The client's name for the title, or null until it's loaded. */
    @Nullable public final String name;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    /** Signed out (or the account was deleted): the screen goes back to login. Handled once. */
    public final boolean signedOut;

    ClientAccountUiState(boolean loading, @Nullable String name, @Nullable UiMessage message,
                         boolean signedOut) {
        this.loading = loading;
        this.name = name;
        this.message = message;
        this.signedOut = signedOut;
    }

    static ClientAccountUiState idle() {
        return new ClientAccountUiState(false, null, null, false);
    }

    ClientAccountUiState withLoading(boolean loading) {
        return new ClientAccountUiState(loading, name, message, signedOut);
    }

    ClientAccountUiState withName(@Nullable String name) {
        return new ClientAccountUiState(loading, name, message, signedOut);
    }

    ClientAccountUiState withMessage(@Nullable UiMessage message) {
        return new ClientAccountUiState(loading, name, message, signedOut);
    }

    /** Signed out, with an optional toast (e.g. "Your account was deleted."). */
    static ClientAccountUiState signedOut(@Nullable UiMessage message) {
        return new ClientAccountUiState(false, null, message, true);
    }

    ClientAccountUiState withoutSignedOut() {
        return new ClientAccountUiState(loading, name, message, false);
    }
}
