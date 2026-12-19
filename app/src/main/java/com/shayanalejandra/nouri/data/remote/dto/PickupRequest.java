package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.NonNull;

/** Body of PATCH /api/transactions/{id}/pickup. Matches the backend's PickupRequest. */
public final class PickupRequest {

    /** The 6 digits the client shows at the counter. */
    private final String pickupCode;

    public PickupRequest(@NonNull String pickupCode) {
        this.pickupCode = pickupCode;
    }

    @NonNull public String getPickupCode() { return pickupCode; }
}
