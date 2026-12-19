package com.shayanalejandra.nouri.ui.common;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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
            case OFFLINE: return R.string.error_offline;
            case SERVER_UNREACHABLE: return R.string.error_server_unreachable;
            case UNAUTHORIZED: return R.string.error_session_expired;
            default: return R.string.error_unknown;
        }
    }

    /**
     * The server's explanation when it refused what the user asked for (e.g. "Wrong pickup code"),
     * or else the default text. For ApiCallback.onError(error, serverMessage).
     */
    @NonNull
    public static UiMessage messageOf(@NonNull ApiError error, @Nullable String serverMessage) {
        boolean refused = error == ApiError.CONFLICT || error == ApiError.BAD_REQUEST || error == ApiError.FORBIDDEN;
        return refused && serverMessage != null
                ? UiMessage.serverError(serverMessage)
                : UiMessage.error(of(error));
    }
}
