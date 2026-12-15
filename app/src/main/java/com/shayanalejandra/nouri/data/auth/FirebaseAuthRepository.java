package com.shayanalejandra.nouri.data.auth;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;

import java.io.IOException;
import java.util.concurrent.ExecutionException;

/** AuthRepository backed by Firebase Authentication (email and password). */
public class FirebaseAuthRepository implements AuthRepository {

    private final FirebaseAuth auth;

    public FirebaseAuthRepository(@NonNull FirebaseAuth auth) {
        this.auth = auth;
    }

    @Nullable
    @Override
    public String getCurrentUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user == null ? null : user.getUid();
    }

    @Override
    public void signIn(@NonNull String email, @NonNull String password,
                       @NonNull AuthCallback<String> callback) {
        deliver(auth.signInWithEmailAndPassword(email, password), callback);
    }

    @Override
    public void register(@NonNull String email, @NonNull String password,
                         @NonNull AuthCallback<String> callback) {
        deliver(auth.createUserWithEmailAndPassword(email, password), callback);
    }

    @Override
    public void sendPasswordReset(@NonNull String email, @NonNull AuthCallback<String> callback) {
        auth.sendPasswordResetEmail(email).addOnCompleteListener(done -> {
            // InvalidUser = no account with this email, or a disabled one. Firebase only says so
            // when email enumeration protection is off; either way we don't pass it on.
            if (done.isSuccessful()
                    || done.getException() instanceof FirebaseAuthInvalidUserException) {
                callback.onSuccess(email);
            } else {
                callback.onError(toAuthError(done.getException()));
            }
        });
    }

    @Override
    public void signOut() {
        auth.signOut();
    }

    @Nullable
    @Override
    public String getIdTokenBlocking() throws IOException {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return null;
        try {
            // false = reuse the cached token unless it's about to expire.
            return Tasks.await(user.getIdToken(false)).getToken();
        } catch (ExecutionException e) {
            if (e.getCause() instanceof FirebaseAuthInvalidUserException) {
                // The account was deleted or disabled in Firebase, but this phone still had it
                // saved. Forget it here too: the request then goes out without a token and the
                // server answers 401, which the app shows as "please sign in again".
                auth.signOut();
                return null;
            }
            throw new IOException("Couldn't get a Firebase ID token", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();   // keep the "interrupted" flag for the caller
            throw new IOException("Interrupted while getting a Firebase ID token", e);
        }
    }

    /** Waits for Firebase's Task to finish, then reports the uid or a translated error. */
    private static void deliver(Task<AuthResult> task, AuthCallback<String> callback) {
        task.addOnCompleteListener(done -> {
            FirebaseUser user = done.isSuccessful() ? done.getResult().getUser() : null;
            if (user != null) {
                callback.onSuccess(user.getUid());
            } else {
                callback.onError(toAuthError(done.getException()));
            }
        });
    }

    private static AuthError toAuthError(@Nullable Exception e) {
        // Order matters: WeakPassword is a subclass of InvalidCredentials, so check it first.
        if (e instanceof FirebaseAuthWeakPasswordException) return AuthError.WEAK_PASSWORD;
        if (e instanceof FirebaseAuthInvalidCredentialsException) return AuthError.INVALID_CREDENTIALS;
        if (e instanceof FirebaseAuthUserCollisionException) return AuthError.EMAIL_ALREADY_IN_USE;
        if (e instanceof FirebaseAuthInvalidUserException invalidUser) {
            return "ERROR_USER_DISABLED".equals(invalidUser.getErrorCode())
                    ? AuthError.ACCOUNT_DISABLED
                    : AuthError.INVALID_CREDENTIALS;
        }
        if (e instanceof FirebaseTooManyRequestsException) return AuthError.TOO_MANY_ATTEMPTS;
        if (e instanceof FirebaseNetworkException) return AuthError.NETWORK;
        return AuthError.UNKNOWN;
    }
}
