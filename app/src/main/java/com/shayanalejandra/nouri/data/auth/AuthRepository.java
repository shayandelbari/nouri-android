package com.shayanalejandra.nouri.data.auth;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.WorkerThread;

import java.io.IOException;

/**
 * Everything the app can do with authentication. Screens and ViewModels depend on this
 * interface, never on Firebase, so the implementation can be swapped (e.g. a fake in tests).
 */
public interface AuthRepository {

    /** The signed-in user's uid, or null if nobody is signed in. */
    @Nullable
    String getCurrentUserId();

    /** Signs in an existing account. On success, the callback receives the user's uid. */
    void signIn(@NonNull String email, @NonNull String password, @NonNull AuthCallback<String> callback);

    /** Creates an account and signs it in. On success, the callback receives the new uid. */
    void register(@NonNull String email, @NonNull String password, @NonNull AuthCallback<String> callback);

    /**
     * Emails a link to choose a new password, on a page hosted by Firebase. On success, the callback
     * receives the email. Also succeeds if no usable account has this email: saying so would let
     * anyone check who uses Nouri.
     */
    void sendPasswordReset(@NonNull String email, @NonNull AuthCallback<String> callback);

    void signOut();

    /**
     * The signed-in user's Firebase ID token, to prove who they are to our backend, or null if
     * nobody is signed in. Also null (and signs out) if the saved account no longer exists,
     * e.g. it was deleted in the Firebase console. Firebase refreshes it when it's about to expire (they last an hour).
     *
     * Blocks until the token is ready, so it must not run on the main thread. It's meant for
     * the network layer (AuthInterceptor), which already runs on a background thread.
     */
    @Nullable
    @WorkerThread
    String getIdTokenBlocking() throws IOException;
}
