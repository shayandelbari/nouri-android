package com.shayanalejandra.nouri.ui.client.notifications;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.ui.common.UiMessage;
import com.shayanalejandra.nouri.ui.notification.NotificationListItem;

import java.util.Collections;
import java.util.List;

/** Everything the notifications screen needs to draw itself. Immutable, like LoginUiState. */
public final class ClientNotificationsUiState {

    /** A page is loading: show the progress bar. */
    public final boolean loading;

    /** Every row loaded so far, newest first. */
    @NonNull public final List<NotificationListItem> notifications;

    /** True once the first page loaded and it's empty: show the "nothing yet" text. */
    public final boolean empty;

    /** True while there may be older ones on the server (the last page was full). */
    public final boolean hasMore;

    /** A row the client tapped, for the screen to open once (Orders tab or branch page), or null. */
    @Nullable public final NotificationListItem open;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    ClientNotificationsUiState(boolean loading, @NonNull List<NotificationListItem> notifications,
                               boolean empty, boolean hasMore, @Nullable NotificationListItem open,
                               @Nullable UiMessage message) {
        this.loading = loading;
        this.notifications = notifications;
        this.empty = empty;
        this.hasMore = hasMore;
        this.open = open;
        this.message = message;
    }

    static ClientNotificationsUiState idle() {
        return new ClientNotificationsUiState(false, Collections.emptyList(), false, true, null, null);
    }

    ClientNotificationsUiState withLoading(boolean loading) {
        return new ClientNotificationsUiState(loading, notifications, empty, hasMore, open, message);
    }

    /** A new list (a page arrived, or rows were marked read); also decides the empty text. */
    ClientNotificationsUiState withNotifications(@NonNull List<NotificationListItem> notifications,
                                                 boolean hasMore) {
        return new ClientNotificationsUiState(loading, notifications, notifications.isEmpty(), hasMore,
                open, message);
    }

    ClientNotificationsUiState withOpen(@Nullable NotificationListItem open) {
        return new ClientNotificationsUiState(loading, notifications, empty, hasMore, open, message);
    }

    ClientNotificationsUiState withMessage(@Nullable UiMessage message) {
        return new ClientNotificationsUiState(loading, notifications, empty, hasMore, open, message);
    }
}
