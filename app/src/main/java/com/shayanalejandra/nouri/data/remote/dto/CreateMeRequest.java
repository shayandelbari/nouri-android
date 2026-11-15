package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.NonNull;

/** Body of POST /api/me. Matches the backend's CreateMeRequest: {"role": "CLIENT"}. */
public final class CreateMeRequest {

    /** The roles a person can pick at sign-up. Same as the backend: no ADMIN. */
    public enum SignupRole {
        CLIENT,
        RESTAURANT
    }

    private final SignupRole role;

    public CreateMeRequest(@NonNull SignupRole role) {
        this.role = role;
    }

    @NonNull
    public SignupRole getRole() {
        return role;
    }
}
