package com.shayanalejandra.nouri.ui.client.favorites;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.Collections;
import java.util.List;

/** Everything the Favorites tab needs to draw itself. Immutable, like LoginUiState. */
public final class ClientFavoritesUiState {

    /** Loading the list or removing a favorite: show the progress bar. */
    public final boolean loading;

    /** The rows to show. */
    @NonNull public final List<FavoriteListItem> favorites;

    /** True once the list loaded and it's empty: show the "nothing saved yet" text. */
    public final boolean empty;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    ClientFavoritesUiState(boolean loading, @NonNull List<FavoriteListItem> favorites,
                           boolean empty, @Nullable UiMessage message) {
        this.loading = loading;
        this.favorites = favorites;
        this.empty = empty;
        this.message = message;
    }

    static ClientFavoritesUiState idle() {
        return new ClientFavoritesUiState(false, Collections.emptyList(), false, null);
    }

    ClientFavoritesUiState withLoading(boolean loading) {
        return new ClientFavoritesUiState(loading, favorites, empty, message);
    }

    /** A new list (after loading or removing one); also decides whether to show the empty text. */
    ClientFavoritesUiState withFavorites(@NonNull List<FavoriteListItem> favorites) {
        return new ClientFavoritesUiState(loading, favorites, favorites.isEmpty(), message);
    }

    ClientFavoritesUiState withMessage(@Nullable UiMessage message) {
        return new ClientFavoritesUiState(loading, favorites, empty, message);
    }
}
