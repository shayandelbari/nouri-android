package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.shared.Allergen;
import com.shayanalejandra.nouri.data.shared.Location;

import java.util.Collections;
import java.util.List;

/**
 * What the /api/clients/me endpoints return: the client's profile. Field names must match the
 * backend's ClientResponse JSON, because Gson matches JSON keys to field names.
 */
public final class ClientResponse {

    /** The client's uid (same id as their account). */
    private String id;
    private String name;
    /** "yyyy-MM-dd", or null if they didn't give it. */
    private String dob;
    private String phone;
    private Location location;
    private boolean notifyFavorites;
    private List<Allergen> allergenFilter;

    @Nullable public String getId() { return id; }
    @Nullable public String getName() { return name; }
    @Nullable public String getDob() { return dob; }
    @Nullable public String getPhone() { return phone; }
    @Nullable public Location getLocation() { return location; }
    public boolean isNotifyFavorites() { return notifyFavorites; }

    /** Never null. An allergen this app version doesn't know arrives as null and is skipped by callers. */
    @NonNull
    public List<Allergen> getAllergenFilter() {
        return allergenFilter == null ? Collections.emptyList() : allergenFilter;
    }
}
