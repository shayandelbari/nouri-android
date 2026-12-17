package com.shayanalejandra.nouri.ui.common;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;

import com.shayanalejandra.nouri.R;

/**
 * The kinds of toast. Only the icon, its color and how long it stays change.
 * Same variants, colors and durations as the web toast (wwwroot/js/toast.js).
 */
public enum ToastVariant {
    INFO(R.drawable.ic_toast_info, R.color.muted_foreground, 4000),
    SUCCESS(R.drawable.ic_toast_success, R.color.primary, 4000),
    WARNING(R.drawable.ic_toast_warning, R.color.warning, 6000),
    ERROR(R.drawable.ic_toast_error, R.color.destructive, 8000);

    @DrawableRes final int icon;
    @ColorRes final int color;
    /** Milliseconds on screen before it closes on its own. */
    final int durationMs;

    ToastVariant(@DrawableRes int icon, @ColorRes int color, int durationMs) {
        this.icon = icon;
        this.color = color;
        this.durationMs = durationMs;
    }
}
