package com.shayanalejandra.nouri.data.auth;

import androidx.annotation.NonNull;

/**
 * Result of an auth call that finishes later (it goes over the network).
 * Exactly one of the two methods is called, on the main thread.
 */
public interface AuthCallback<T> {

    void onSuccess(@NonNull T result);

    void onError(@NonNull AuthError error);
}
