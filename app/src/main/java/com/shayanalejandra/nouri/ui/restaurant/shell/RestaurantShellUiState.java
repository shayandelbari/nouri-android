package com.shayanalejandra.nouri.ui.restaurant.shell;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.remote.dto.RestaurantResponse;
import com.shayanalejandra.nouri.ui.common.UiMessage;

/**
 * Everything the restaurant shell needs to draw itself. Immutable, like LoginUiState:
 * every change creates a new RestaurantShellUiState through one of the with...() methods.
 */
public final class RestaurantShellUiState {

    /** A request is in progress (the profile): show the progress bar. */
    public final boolean loading;

    /** The restaurant's profile (GET /api/restaurants/me), or null until it loaded. */
    @Nullable public final RestaurantResponse restaurant;

    /** The name of the restaurant's category, or null until it's known. */
    @Nullable public final String categoryName;

    /** Unread notifications, for the bell's badge. */
    public final long unreadCount;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    private RestaurantShellUiState(boolean loading, @Nullable RestaurantResponse restaurant,
                                   @Nullable String categoryName, long unreadCount,
                                   @Nullable UiMessage message) {
        this.loading = loading;
        this.restaurant = restaurant;
        this.categoryName = categoryName;
        this.unreadCount = unreadCount;
        this.message = message;
    }

    static RestaurantShellUiState idle() {
        return new RestaurantShellUiState(false, null, null, 0, null);
    }

    RestaurantShellUiState withLoading(boolean loading) {
        return new RestaurantShellUiState(loading, restaurant, categoryName, unreadCount, message);
    }

    RestaurantShellUiState withRestaurant(@NonNull RestaurantResponse restaurant) {
        return new RestaurantShellUiState(loading, restaurant, categoryName, unreadCount, message);
    }

    RestaurantShellUiState withCategoryName(@Nullable String categoryName) {
        return new RestaurantShellUiState(loading, restaurant, categoryName, unreadCount, message);
    }

    RestaurantShellUiState withUnreadCount(long unreadCount) {
        return new RestaurantShellUiState(loading, restaurant, categoryName, unreadCount, message);
    }

    /** null removes it, after the screen has shown it. */
    RestaurantShellUiState withMessage(@Nullable UiMessage message) {
        return new RestaurantShellUiState(loading, restaurant, categoryName, unreadCount, message);
    }
}
