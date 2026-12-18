package com.shayanalejandra.nouri.ui.client.favorites;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

/** One row of the Favorites tab, ready to draw. Built by the ViewModel from a FavoriteResponse. */
public final class FavoriteListItem {

    /** The favorite's id on the server: removing it uses this. */
    @NonNull public final String branchId;
    /** Copied onto the branch document by the server; null if the branch is gone or the copy is missing. */
    @Nullable public final String restaurantName;
    /** Null only when the branch no longer exists (the row then says "No longer available"). */
    @Nullable public final String branchName;

    FavoriteListItem(@NonNull String branchId, @Nullable String restaurantName,
                     @Nullable String branchName) {
        this.branchId = branchId;
        this.restaurantName = restaurantName;
        this.branchName = branchName;
    }

    /** Same content: the row doesn't need redrawing (used by FavoriteAdapter's DiffUtil). */
    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof FavoriteListItem)) return false;
        FavoriteListItem other = (FavoriteListItem) o;
        return branchId.equals(other.branchId)
                && Objects.equals(restaurantName, other.restaurantName)
                && Objects.equals(branchName, other.branchName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(branchId, restaurantName, branchName);
    }
}
