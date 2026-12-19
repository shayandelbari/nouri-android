package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.NonNull;

/** Body of PATCH /api/transactions/{id}/restaurant-cancel. Matches the backend's CancelRequest. */
public final class CancelRequest {

    /** Sent to the client. 500 characters at most. */
    private final String reason;

    public CancelRequest(@NonNull String reason) {
        this.reason = reason;
    }

    @NonNull public String getReason() { return reason; }
}
