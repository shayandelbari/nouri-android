package com.shayanalejandra.nouri.ui.common;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.remote.ApiError;

/**
 * Default text for a failed backend call. Screens handle the errors that mean something
 * specific to them (like NOT_FOUND on GET /api/me) before falling back to this.
 */
public final class ApiErrorMessages {

    private ApiErrorMessages() {}

    @StringRes
    public static int of(@NonNull ApiError error) {
        switch (error) {
            case NETWORK: return R.string.error_network;
            case UNAUTHORIZED: return R.string.error_session_expired;
            default: return R.string.error_unknown;
        }
    }
}
