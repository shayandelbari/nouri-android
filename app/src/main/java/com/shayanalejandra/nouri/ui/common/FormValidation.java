package com.shayanalejandra.nouri.ui.common;

import androidx.annotation.NonNull;

import java.util.regex.Pattern;

/**
 * Checks shared by every form in the app. Plain Java (no android.util.Patterns) so the
 * ViewModels that use it can be unit tested without an Android device.
 *
 * These checks only catch typos early. The server (Firebase, our API) has the final say.
 */
public final class FormValidation {

    /** Minimum password length when creating an account. Firebase's own minimum is 6. */
    public static final int MIN_PASSWORD_LENGTH = 8;

    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private FormValidation() {}

    public static boolean isValidEmail(@NonNull String email) {
        return EMAIL.matcher(email).matches();
    }
}
