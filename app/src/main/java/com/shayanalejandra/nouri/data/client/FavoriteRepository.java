package com.shayanalejandra.nouri.data.client;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.dto.FavoriteResponse;

import java.util.List;

/**
 * The signed-in client's favorite places (branches). Same place as the backend, which keeps
 * favorites with the client (FavoriteController in controller/client).
 * Favorites are added on the branch page (the heart).
 */
public interface FavoriteRepository {

    /** GET /api/favorites: every favorite, or an empty list. */
    void getFavorites(@NonNull ApiCallback<List<FavoriteResponse>> callback);

    /** POST /api/favorites/{branchId}. CONFLICT means it already was a favorite. */
    void addFavorite(@NonNull String branchId, @NonNull ApiCallback<FavoriteResponse> callback);

    /** DELETE /api/favorites/{branchId}. NOT_FOUND means it already wasn't a favorite. */
    void removeFavorite(@NonNull String branchId, @NonNull ApiCallback<NoContent> callback);
}
