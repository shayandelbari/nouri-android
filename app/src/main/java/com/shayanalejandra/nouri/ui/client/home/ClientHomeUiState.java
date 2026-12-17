package com.shayanalejandra.nouri.ui.client.home;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.ui.common.UiMessage;

/** Everything the client home needs to draw itself. Immutable, like LoginUiState. */
public final class ClientHomeUiState {

    /** The profile is loading: show the progress bar. */
    public final boolean loading;

    /** The client's name for the greeting, or null until it's loaded. */
    @Nullable public final String name;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    /** Signed out: the screen goes back to login. Handled once. */
    public final boolean signedOut;

    ClientHomeUiState(boolean loading, @Nullable String name, @Nullable UiMessage message,
                      boolean signedOut) {
        this.loading = loading;
        this.name = name;
        this.message = message;
        this.signedOut = signedOut;
    }

    static ClientHomeUiState idle() {
        return new ClientHomeUiState(false, null, null, false);
    }

    /** Loading, still showing the name we already have (e.g. when coming back from editing). */
    ClientHomeUiState asLoading() {
        return new ClientHomeUiState(true, name, null, false);
    }

    static ClientHomeUiState loaded(@Nullable String name) {
        return new ClientHomeUiState(false, name, null, false);
    }

    ClientHomeUiState withMessage(@NonNull UiMessage message) {
        return new ClientHomeUiState(false, name, message, signedOut);
    }

    static ClientHomeUiState signedOut() {
        return new ClientHomeUiState(false, null, null, true);
    }

    ClientHomeUiState withoutMessage() {
        return new ClientHomeUiState(loading, name, null, signedOut);
    }

    ClientHomeUiState withoutSignedOut() {
        return new ClientHomeUiState(loading, name, message, false);
    }
}
