package com.shayanalejandra.nouri.data.remote;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Result of a backend call: onSuccess or onError, on the main thread.
 * Same shape as AuthCallback, with ApiError instead of AuthError.
 */
public interface ApiCallback<T> {

    void onSuccess(@NonNull T result);

    void onError(@NonNull ApiError error);

    /**
     * Same, with the server's own explanation, like "Wrong pickup code", or null if there is none.
     * Override it where the kind of error isn't enough to tell the user what's wrong; by default the
     * explanation is ignored.
     */
    default void onError(@NonNull ApiError error, @Nullable String serverMessage) {
        onError(error);
    }
}
