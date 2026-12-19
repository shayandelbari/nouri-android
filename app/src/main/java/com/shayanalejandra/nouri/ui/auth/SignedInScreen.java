package com.shayanalejandra.nouri.ui.auth;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.remote.dto.MeResponse;
import com.shayanalejandra.nouri.data.user.UserRole;

/**
 * The screens a signed-in user can start on. Used by login and by the launch screen (already signed
 * in when the app opens), so both send the same user to the same place.
 */
public enum SignedInScreen {
    /** A client whose profile exists. */
    CLIENT_HOME(R.id.action_to_client_home),
    /** A client who hasn't created their profile yet (sign-up stopped after the account). */
    CLIENT_PROFILE_SETUP(R.id.action_to_client_profile_setup),
    /** A restaurant whose profile exists, in any status (pending, approved, rejected, suspended). */
    RESTAURANT_HOME(R.id.action_to_restaurant_home),
    /** A restaurant that hasn't created its profile yet (sign-up stopped after the account). */
    RESTAURANT_PROFILE_SETUP(R.id.action_to_restaurant_profile_setup);

    /** The global action in nav_main.xml that opens it; they all clear the back stack. */
    @IdRes public final int action;

    SignedInScreen(@IdRes int action) {
        this.action = action;
    }

    /**
     * Where this account starts, or null for an admin or a role this app version doesn't know:
     * no screens for it here. Without a profile, the backend refuses every other endpoint of the
     * role, so onboarding has to be finished first.
     */
    @Nullable
    public static SignedInScreen of(@NonNull MeResponse me) {
        if (me.getRole() == UserRole.CLIENT) {
            return me.isProfileComplete() ? CLIENT_HOME : CLIENT_PROFILE_SETUP;
        }
        if (me.getRole() == UserRole.RESTAURANT) {
            // The home shows where the admin's review is at, so a PENDING profile goes there too.
            return me.isProfileComplete() ? RESTAURANT_HOME : RESTAURANT_PROFILE_SETUP;
        }
        return null;
    }
}
