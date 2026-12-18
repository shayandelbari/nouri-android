package com.shayanalejandra.nouri.ui.notification;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.notification.NotificationTargetType;
import com.shayanalejandra.nouri.data.remote.dto.NotificationResponse;

import java.util.Objects;

/**
 * One row of a notifications list, ready to draw. Built from a NotificationResponse with
 * {@link #from}. Shared by the client's notifications screen and the restaurant's home, which
 * both draw it with NotificationAdapter.
 */
public final class NotificationListItem {

    @NonNull public final String id;
    @NonNull public final String title;
    /** The text under the title; empty if the server sent none. */
    @NonNull public final String body;
    /** What the notification is about (ORDER, BRANCH, RESTAURANT...). Null: nothing to open. */
    @Nullable public final NotificationTargetType targetType;
    @Nullable public final String targetId;
    /** Read rows are shown without the dot and dimmed. */
    public final boolean read;
    /** ISO-8601 time it was sent; also the cursor for the next page. */
    @Nullable public final String createdAt;

    private NotificationListItem(@NonNull String id, @NonNull String title, @NonNull String body,
                         @Nullable NotificationTargetType targetType, @Nullable String targetId,
                         boolean read, @Nullable String createdAt) {
        this.id = id;
        this.title = title;
        this.body = body;
        this.targetType = targetType;
        this.targetId = targetId;
        this.read = read;
        this.createdAt = createdAt;
    }

    /** One row, or null if the server sent one without an id (nothing to mark read). */
    @Nullable
    public static NotificationListItem from(@NonNull NotificationResponse notification) {
        if (notification.getId() == null) return null;
        NotificationResponse.Target target = notification.getTarget();
        return new NotificationListItem(notification.getId(),
                notification.getTitle() == null ? "" : notification.getTitle(),
                notification.getBody() == null ? "" : notification.getBody(),
                target == null ? null : target.getType(),
                target == null ? null : target.getId(),
                notification.isRead(), notification.getCreatedAt());
    }

    /** The same row, marked as read (after a tap or "Mark all as read"). */
    @NonNull
    public NotificationListItem asRead() {
        return read ? this : new NotificationListItem(id, title, body, targetType, targetId, true, createdAt);
    }

    /** Same content: the row doesn't need redrawing (used by NotificationAdapter's DiffUtil). */
    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof NotificationListItem)) return false;
        NotificationListItem other = (NotificationListItem) o;
        return id.equals(other.id) && title.equals(other.title) && body.equals(other.body)
                && targetType == other.targetType && Objects.equals(targetId, other.targetId)
                && read == other.read && Objects.equals(createdAt, other.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, body, targetType, targetId, read, createdAt);
    }
}
