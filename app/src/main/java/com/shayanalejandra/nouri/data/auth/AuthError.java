package com.shayanalejandra.nouri.data.auth;

/**
 * The auth failures the app knows how to explain to a user.
 * Firebase's many exception types are translated into these in FirebaseAuthRepository,
 * so the rest of the app never handles Firebase exceptions.
 */
public enum AuthError {
    /** Wrong email or password, or no account with that email. */
    INVALID_CREDENTIALS,
    /** Register: an account with this email already exists. */
    EMAIL_ALREADY_IN_USE,
    /** Register: Firebase rejected the password as too weak. */
    WEAK_PASSWORD,
    /** The account was disabled in the Firebase console. */
    ACCOUNT_DISABLED,
    /** Firebase is temporarily blocking this device after many failed attempts. */
    TOO_MANY_ATTEMPTS,
    /** No internet connection or the request timed out. */
    NETWORK,
    /** Anything else. */
    UNKNOWN
}
