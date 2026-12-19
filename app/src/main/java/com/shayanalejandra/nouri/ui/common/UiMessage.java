package com.shayanalejandra.nouri.ui.common;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

/**
 * A one-time message a ViewModel wants shown as a toast. Holds string IDs, not text, so
 * ViewModels don't need a Context; the exception is a text that came from the server.
 * The screen shows it with Toaster.show(view, message).
 */
public final class UiMessage {

    @NonNull public final ToastVariant variant;
    @StringRes private final int text;
    /** Shown instead of text when it's not null. */
    @Nullable private final String serverText;
    @Nullable @StringRes public final Integer title;

    private UiMessage(@NonNull ToastVariant variant, @StringRes int text, @Nullable String serverText,
                      @Nullable Integer title) {
        this.variant = variant;
        this.text = text;
        this.serverText = serverText;
        this.title = title;
    }

    @NonNull public static UiMessage info(@StringRes int text) { return new UiMessage(ToastVariant.INFO, text, null, null); }
    @NonNull public static UiMessage success(@StringRes int text) { return new UiMessage(ToastVariant.SUCCESS, text, null, null); }
    @NonNull public static UiMessage warning(@StringRes int text) { return new UiMessage(ToastVariant.WARNING, text, null, null); }
    @NonNull public static UiMessage error(@StringRes int text) { return new UiMessage(ToastVariant.ERROR, text, null, null); }

    /** The server's own explanation, as it sent it. See ApiErrorMessages.messageOf. */
    @NonNull public static UiMessage serverError(@NonNull String text) { return new UiMessage(ToastVariant.ERROR, 0, text, null); }

    /** The same message with a bold first line. */
    @NonNull
    public UiMessage withTitle(@StringRes int title) {
        return new UiMessage(variant, text, serverText, title);
    }

    /** The text to show. */
    @NonNull
    public String textIn(@NonNull Context context) {
        return serverText != null ? serverText : context.getString(text);
    }
}
