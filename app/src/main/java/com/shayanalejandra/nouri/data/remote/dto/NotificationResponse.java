package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.notification.NotificationTargetType;
import com.shayanalejandra.nouri.data.notification.NotificationType;

/**
 * One entry of the caller's inbox, as GET /api/me/notifications returns it. Field names must
 * match the backend's NotificationResponse JSON. createdAt is also the cursor for the next page.
 */
public final class NotificationResponse {

    private String id;
    /** Null if this app version doesn't know the type (Gson leaves unknown enum values null). */
    private NotificationType type;
    private String title;
    private String body;
    /** What to open when it's tapped. */
    private Target target;
    private boolean read;
    /** ISO-8601 time. */
    private String createdAt;

    @Nullable public String getId() { return id; }
    @Nullable public NotificationType getType() { return type; }
    @Nullable public String getTitle() { return title; }
    @Nullable public String getBody() { return body; }
    @Nullable public Target getTarget() { return target; }
    public boolean isRead() { return read; }
    @Nullable public String getCreatedAt() { return createdAt; }

    /** The order, branch... the notification is about: its type and its id. */
    public static final class Target {
        private NotificationTargetType type;
        private String id;

        @Nullable public NotificationTargetType getType() { return type; }
        @Nullable public String getId() { return id; }
    }
}
