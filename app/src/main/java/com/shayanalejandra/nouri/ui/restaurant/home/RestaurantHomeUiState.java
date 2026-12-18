package com.shayanalejandra.nouri.ui.restaurant.home;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.remote.dto.RestaurantResponse;
import com.shayanalejandra.nouri.ui.common.UiMessage;
import com.shayanalejandra.nouri.ui.notification.NotificationListItem;

import java.util.Collections;
import java.util.List;

/**
 * Everything the restaurant home needs to draw itself. Immutable, like ClientNotificationsUiState:
 * every change creates a new RestaurantHomeUiState through one of the with...() methods.
 */
public final class RestaurantHomeUiState {

    /** A request is in progress (profile, notifications, sign out): show the progress bar. */
    public final boolean loading;

    /** The restaurant's profile (GET /api/restaurants/me), or null until it loaded. */
    @Nullable public final RestaurantResponse restaurant;

    /** The name of the restaurant's category, or null until it's known. */
    @Nullable public final String categoryName;

    /** The newest notifications, newest first. */
    @NonNull public final List<NotificationListItem> notifications;

    /** True once the notifications loaded and there are none: show the "nothing yet" text. */
    public final boolean empty;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    /** Signed out: the screen goes back to login. Handled once. */
    public final boolean signedOut;

    private RestaurantHomeUiState(boolean loading, @Nullable RestaurantResponse restaurant,
                                  @Nullable String categoryName,
                                  @NonNull List<NotificationListItem> notifications, boolean empty,
                                  @Nullable UiMessage message, boolean signedOut) {
        this.loading = loading;
        this.restaurant = restaurant;
        this.categoryName = categoryName;
        this.notifications = notifications;
        this.empty = empty;
        this.message = message;
        this.signedOut = signedOut;
    }

    static RestaurantHomeUiState idle() {
        return new RestaurantHomeUiState(false, null, null, Collections.emptyList(), false, null, false);
    }

    RestaurantHomeUiState withLoading(boolean loading) {
        return new RestaurantHomeUiState(loading, restaurant, categoryName, notifications, empty,
                message, signedOut);
    }

    RestaurantHomeUiState withRestaurant(@NonNull RestaurantResponse restaurant) {
        return new RestaurantHomeUiState(loading, restaurant, categoryName, notifications, empty,
                message, signedOut);
    }

    RestaurantHomeUiState withCategoryName(@Nullable String categoryName) {
        return new RestaurantHomeUiState(loading, restaurant, categoryName, notifications, empty,
                message, signedOut);
    }

    /** The loaded rows; an empty list shows the "nothing yet" text. */
    RestaurantHomeUiState withNotifications(@NonNull List<NotificationListItem> notifications) {
        return new RestaurantHomeUiState(loading, restaurant, categoryName, notifications,
                notifications.isEmpty(), message, signedOut);
    }

    /** null removes it, after the screen has shown it. */
    RestaurantHomeUiState withMessage(@Nullable UiMessage message) {
        return new RestaurantHomeUiState(loading, restaurant, categoryName, notifications, empty,
                message, signedOut);
    }

    RestaurantHomeUiState withSignedOut(boolean signedOut) {
        return new RestaurantHomeUiState(loading, restaurant, categoryName, notifications, empty,
                message, signedOut);
    }
}
