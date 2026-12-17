package com.shayanalejandra.nouri.ui.client.profile;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.shayanalejandra.nouri.data.remote.dto.ClientResponse;
import com.shayanalejandra.nouri.ui.common.UiMessage;

/**
 * Everything the client profile form needs to draw itself, at one moment in time.
 * Immutable, like LoginUiState: every change creates a new ClientProfileUiState.
 */
public final class ClientProfileUiState {

    /** Loading the profile or saving it: show the progress bar and disable the button. */
    public final boolean loading;

    /** Error under the name field, or null for none. */
    @Nullable @StringRes public final Integer nameError;

    /**
     * The saved profile, to fill the form with once (edit screen). The form then holds what the
     * user changes, so the screen calls onPrefilled() right after using it.
     */
    @Nullable public final ClientResponse prefill;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    /** The profile was saved: the screen moves on (to home, or back to it). Handled once. */
    public final boolean saved;

    ClientProfileUiState(boolean loading, @Nullable Integer nameError,
                         @Nullable ClientResponse prefill, @Nullable UiMessage message,
                         boolean saved) {
        this.loading = loading;
        this.nameError = nameError;
        this.prefill = prefill;
        this.message = message;
        this.saved = saved;
    }

    static ClientProfileUiState idle() {
        return new ClientProfileUiState(false, null, null, null, false);
    }

    static ClientProfileUiState loading() {
        return new ClientProfileUiState(true, null, null, null, false);
    }

    static ClientProfileUiState nameError(@StringRes int nameError) {
        return new ClientProfileUiState(false, nameError, null, null, false);
    }

    static ClientProfileUiState loaded(@NonNull ClientResponse profile) {
        return new ClientProfileUiState(false, null, profile, null, false);
    }

    static ClientProfileUiState message(@NonNull UiMessage message) {
        return new ClientProfileUiState(false, null, null, message, false);
    }

    /** Saved, with the toast that confirms it. */
    static ClientProfileUiState saved(@NonNull UiMessage message) {
        return new ClientProfileUiState(false, null, null, message, true);
    }

    ClientProfileUiState withoutMessage() {
        return new ClientProfileUiState(loading, nameError, prefill, null, saved);
    }

    ClientProfileUiState withoutPrefill() {
        return new ClientProfileUiState(loading, nameError, null, message, saved);
    }

    ClientProfileUiState withoutSaved() {
        return new ClientProfileUiState(loading, nameError, prefill, message, false);
    }
}
