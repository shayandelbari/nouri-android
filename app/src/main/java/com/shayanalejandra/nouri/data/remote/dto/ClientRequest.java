package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.shared.Allergen;
import com.shayanalejandra.nouri.data.shared.Location;

import java.util.List;

/**
 * Body of POST and PUT /api/clients/me. Matches the backend's ClientRequest.
 * No id: the server takes it from the ID token. Gson leaves null fields out of the JSON.
 */
public final class ClientRequest {

    private final String name;
    /** "yyyy-MM-dd", e.g. "2000-05-14". The backend reads it as a LocalDate. */
    private final String dob;
    private final String phone;
    private final Location location;
    private final boolean notifyFavorites;
    private final List<Allergen> allergenFilter;

    public ClientRequest(@NonNull String name, @Nullable String dob, @Nullable String phone,
                         @Nullable Location location, boolean notifyFavorites,
                         @NonNull List<Allergen> allergenFilter) {
        this.name = name;
        this.dob = dob;
        this.phone = phone;
        this.location = location;
        this.notifyFavorites = notifyFavorites;
        this.allergenFilter = allergenFilter;
    }

    @NonNull public String getName() { return name; }
    @Nullable public String getDob() { return dob; }
    @Nullable public String getPhone() { return phone; }
    @Nullable public Location getLocation() { return location; }
    public boolean isNotifyFavorites() { return notifyFavorites; }
    @NonNull public List<Allergen> getAllergenFilter() { return allergenFilter; }
}
