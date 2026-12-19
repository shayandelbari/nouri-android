package com.shayanalejandra.nouri.ui.notification;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.Collections;
import java.util.List;

/** Everything a notifications screen needs to draw itself, for every role. Immutable, like LoginUiState. */
public final class NotificationInboxUiState {

    /** A page is loading: show the progress bar. */
    public final boolean loading;

    /** Every row loaded so far, newest first. */
    @NonNull public final List<NotificationListItem> notifications;

    /** True once the first page loaded and it's empty: show the "nothing yet" text. */
    public final boolean empty;

    /** True while there may be older ones on the server (the last page was full). */
    public final boolean hasMore;

    /** A row the user tapped, for the screen to open once, or null. */
    @Nullable public final NotificationListItem open;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    NotificationInboxUiState(boolean loading, @NonNull List<NotificationListItem> notifications,
                               boolean empty, boolean hasMore, @Nullable NotificationListItem open,
                               @Nullable UiMessage message) {
        this.loading = loading;
        this.notifications = notifications;
        this.empty = empty;
        this.hasMore = hasMore;
        this.open = open;
        this.message = message;
    }

    static NotificationInboxUiState idle() {
        return new NotificationInboxUiState(false, Collections.emptyList(), false, true, null, null);
    }

    NotificationInboxUiState withLoading(boolean loading) {
        return new NotificationInboxUiState(loading, notifications, empty, hasMore, open, message);
    }

    /** A new list (a page arrived, or rows were marked read); also decides the empty text. */
    NotificationInboxUiState withNotifications(@NonNull List<NotificationListItem> notifications,
                                                 boolean hasMore) {
        return new NotificationInboxUiState(loading, notifications, notifications.isEmpty(), hasMore,
                open, message);
    }

    NotificationInboxUiState withOpen(@Nullable NotificationListItem open) {
        return new NotificationInboxUiState(loading, notifications, empty, hasMore, open, message);
    }

    NotificationInboxUiState withMessage(@Nullable UiMessage message) {
        return new NotificationInboxUiState(loading, notifications, empty, hasMore, open, message);
    }
}
