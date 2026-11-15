package com.shayanalejandra.nouri.data.remote;

import androidx.annotation.NonNull;

/**
 * Result of a backend call. Exactly one method is called, on the main thread.
 * Same shape as AuthCallback, with ApiError instead of AuthError.
 */
public interface ApiCallback<T> {

    void onSuccess(@NonNull T result);

    void onError(@NonNull ApiError error);
}
