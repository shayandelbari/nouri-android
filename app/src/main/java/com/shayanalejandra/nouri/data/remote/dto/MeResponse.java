package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.user.AccountStatus;
import com.shayanalejandra.nouri.data.user.UserRole;

/**
 * What GET/POST /api/me return. Field names must match the backend's MeResponse JSON,
 * because Gson matches JSON keys to field names.
 */
public final class MeResponse {

    private String uid;
    private String email;
    private UserRole role;
    private AccountStatus status;
    /** False until the client or restaurant profile exists: send the user to the profile form. */
    private boolean profileComplete;
    /** ISO-8601 time, e.g. "2026-11-14T03:12:45.123Z". */
    private String createdAt;

    @Nullable public String getUid() { return uid; }
    @Nullable public String getEmail() { return email; }
    /** Null if the server sent a role this app version doesn't know. */
    @Nullable public UserRole getRole() { return role; }
    @Nullable public AccountStatus getStatus() { return status; }
    public boolean isProfileComplete() { return profileComplete; }
    @Nullable public String getCreatedAt() { return createdAt; }
}
