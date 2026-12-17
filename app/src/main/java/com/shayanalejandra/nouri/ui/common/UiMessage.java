package com.shayanalejandra.nouri.ui.common;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

/**
 * A one-time message a ViewModel wants shown as a toast. Holds string IDs, not text, so
 * ViewModels don't need a Context. The screen shows it with Toaster.show(view, message).
 */
public final class UiMessage {

    @NonNull public final ToastVariant variant;
    @StringRes public final int text;
    @Nullable @StringRes public final Integer title;

    private UiMessage(@NonNull ToastVariant variant, @StringRes int text, @Nullable Integer title) {
        this.variant = variant;
        this.text = text;
        this.title = title;
    }

    @NonNull public static UiMessage info(@StringRes int text) { return new UiMessage(ToastVariant.INFO, text, null); }
    @NonNull public static UiMessage success(@StringRes int text) { return new UiMessage(ToastVariant.SUCCESS, text, null); }
    @NonNull public static UiMessage warning(@StringRes int text) { return new UiMessage(ToastVariant.WARNING, text, null); }
    @NonNull public static UiMessage error(@StringRes int text) { return new UiMessage(ToastVariant.ERROR, text, null); }

    /** The same message with a bold first line. */
    @NonNull
    public UiMessage withTitle(@StringRes int title) {
        return new UiMessage(variant, text, title);
    }
}
