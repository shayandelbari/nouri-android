package com.shayanalejandra.nouri.ui.common;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.snackbar.Snackbar;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.ViewToastBinding;

/**
 * Shows a toast: a Snackbar restyled to look like the web app's toast (wwwroot/js/toast.js).
 * <pre>{@code
 * Toaster.make(view, ToastVariant.SUCCESS, "Your account is ready.")
 *         .title("Welcome to Nouri!")
 *         .show();
 * }</pre>
 * Options mirror the web's toast.show({...}): title, an action (the web's "View" link) and
 * duration. Like every Snackbar, a toast attaches to the Activity's content, not to the screen
 * that showed it, so it stays visible while the app navigates. One shows at a time: a new toast
 * replaces the current one (Android's usual behavior, instead of the web's stack).
 */
public final class Toaster {

    private final View anchor;
    private final ToastVariant variant;
    private final CharSequence message;
    @Nullable private CharSequence title;
    @Nullable private CharSequence actionLabel;
    @Nullable private Runnable onAction;
    @Nullable private Integer durationMs;

    private Toaster(@NonNull View anchor, @NonNull ToastVariant variant, @NonNull CharSequence message) {
        this.anchor = anchor;
        this.variant = variant;
        this.message = message;
    }

    /** @param anchor any view on the current screen; the toast finds the Activity's content from it. */
    @NonNull
    public static Toaster make(@NonNull View anchor, @NonNull ToastVariant variant,
                               @NonNull CharSequence message) {
        return new Toaster(anchor, variant, message);
    }

    /** Shows a message a ViewModel prepared (see UiMessage). */
    public static void show(@NonNull View anchor, @NonNull UiMessage message) {
        Context context = anchor.getContext();
        Toaster toast = make(anchor, message.variant, context.getString(message.text));
        if (message.title != null) toast.title(context.getString(message.title));
        toast.show();
    }

    /** Optional bold first line. */
    @NonNull
    public Toaster title(@Nullable CharSequence title) {
        this.title = title;
        return this;
    }

    /** Optional button under the message, e.g. "View" to open the order. Closes the toast. */
    @NonNull
    public Toaster action(@NonNull CharSequence label, @NonNull Runnable onClick) {
        this.actionLabel = label;
        this.onAction = onClick;
        return this;
    }

    /** Milliseconds before it closes on its own; 0 = stays until dismissed. Default depends on the variant. */
    @NonNull
    public Toaster duration(int ms) {
        this.durationMs = ms;
        return this;
    }

    public void show() {
        Context context = anchor.getContext();
        int ms = durationMs != null ? durationMs : variant.durationMs;
        Snackbar snackbar = Snackbar.make(anchor, message, ms == 0 ? Snackbar.LENGTH_INDEFINITE : ms);

        // Swap Material's dark bar for our card. Clearing the tint keeps Snackbar from recoloring it.
        ViewGroup bar = (ViewGroup) snackbar.getView();
        bar.setBackgroundTintList(null);
        bar.setBackgroundResource(R.drawable.bg_toast);
        bar.setPadding(0, 0, 0, 0);
        bar.getChildAt(0).setVisibility(View.GONE);   // Snackbar's own text + action row

        ViewToastBinding toast = ViewToastBinding.inflate(LayoutInflater.from(context), bar, false);
        toast.icon.setImageResource(variant.icon);
        toast.icon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, variant.color)));

        toast.message.setText(message);
        if (title != null) {
            toast.title.setText(title);
            toast.title.setVisibility(View.VISIBLE);
            // Like the web: with a title, the message becomes the quieter second line.
            toast.message.setTextColor(ContextCompat.getColor(context, R.color.muted_foreground));
        }

        if (actionLabel != null && onAction != null) {
            Runnable action = onAction;
            toast.action.setText(actionLabel);
            toast.action.setVisibility(View.VISIBLE);
            toast.action.setOnClickListener(v -> {
                snackbar.dismiss();
                action.run();
            });
        }

        toast.close.setOnClickListener(v -> snackbar.dismiss());
        bar.addView(toast.getRoot());

        // Screen readers: errors interrupt right away, everything else waits its turn (web: role="alert").
        bar.setAccessibilityLiveRegion(variant == ToastVariant.ERROR
                ? View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE
                : View.ACCESSIBILITY_LIVE_REGION_POLITE);

        snackbar.show();
    }
}
