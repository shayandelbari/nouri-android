package com.shayanalejandra.nouri.data.auth;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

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

    void signOut();
}
