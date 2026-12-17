package com.shayanalejandra.nouri.data.shared;

import androidx.annotation.Nullable;

/**
 * A place, as stored by the backend (entity.shared.Location). Shared by clients and branches.
 * Field names must match the backend's JSON.
 *
 * For now the app only fills in the address. The coordinates (lat, lng) and the geohash are kept
 * when they come from the server, so saving a profile doesn't erase them.
 */
public final class Location {

    private String address;
    private Double lat;
    private Double lng;
    private String geohash;

    /** Gson needs an empty constructor to read a Location from JSON. */
    public Location() {}

    /** A new location with only an address: the server has no coordinates for it yet. */
    public Location(@Nullable String address) {
        this.address = address;
    }

    @Nullable public String getAddress() { return address; }
    @Nullable public Double getLat() { return lat; }
    @Nullable public Double getLng() { return lng; }
    @Nullable public String getGeohash() { return geohash; }
}
