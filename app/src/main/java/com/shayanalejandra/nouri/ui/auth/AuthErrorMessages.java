package com.shayanalejandra.nouri.ui.auth;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.auth.AuthError;

/** Turns an AuthError from the data layer into text for the user. */
final class AuthErrorMessages {

    private AuthErrorMessages() {}

    @StringRes
    static int of(@NonNull AuthError error) {
        switch (error) {
            case INVALID_CREDENTIALS: return R.string.error_invalid_credentials;
            case EMAIL_ALREADY_IN_USE: return R.string.error_email_in_use;
            case WEAK_PASSWORD: return R.string.error_weak_password;
            case ACCOUNT_DISABLED: return R.string.error_account_disabled;
            case TOO_MANY_ATTEMPTS: return R.string.error_too_many_attempts;
            case NETWORK: return R.string.error_network;
            default: return R.string.error_unknown;
        }
    }
}
