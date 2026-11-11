package com.shayanalejandra.nouri;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.shayanalejandra.nouri.data.auth.AuthRepository;
import com.shayanalejandra.nouri.data.auth.FirebaseAuthRepository;

/**
 * The one place that creates the app's shared objects (repositories, later the API client)
 * and decides which implementation is used. Screens ask the container instead of creating
 * them, so there is a single instance of each. This is manual dependency injection.
 */
public class AppContainer {

    private final AuthRepository authRepository =
            new FirebaseAuthRepository(FirebaseAuth.getInstance());

    @NonNull
    public AuthRepository getAuthRepository() {
        return authRepository;
    }
}
