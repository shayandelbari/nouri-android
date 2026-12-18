package com.shayanalejandra.nouri.ui.notification;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.notification.NotificationTargetType;

/**
 * A tapped push notification: which inbox entry it is and what it points to. Read from the
 * "data" part of the push, which the backend fills in PushService.toMessage. When the app is in the
 * background Android shows the push itself, and a tap starts MainActivity with these keys as extras;
 * NouriMessagingService puts the same keys on the notifications it shows itself.
 */
public final class NotificationTap {

    // Keys of the push's data, as the backend writes them (PushService.toMessage).
    static final String KEY_NOTIFICATION_ID = "notificationId";
    static final String KEY_TARGET_TYPE = "targetType";
    static final String KEY_TARGET_ID = "targetId";

    /** The inbox entry, to mark it as read. */
    @NonNull public final String notificationId;
    @NonNull public final NotificationTargetType targetType;
    @NonNull public final String targetId;

    public NotificationTap(@NonNull String notificationId, @NonNull NotificationTargetType targetType,
                           @NonNull String targetId) {
        this.notificationId = notificationId;
        this.targetType = targetType;
        this.targetId = targetId;
    }

    /** The tap carried by this intent, or null if it wasn't opened from one of our notifications. */
    @Nullable
    public static NotificationTap fromIntent(@Nullable Intent intent) {
        Bundle extras = intent == null ? null : intent.getExtras();
        if (extras == null) return null;
        String notificationId = extras.getString(KEY_NOTIFICATION_ID);
        String targetType = extras.getString(KEY_TARGET_TYPE);
        String targetId = extras.getString(KEY_TARGET_ID);
        if (notificationId == null || targetType == null || targetId == null) return null;
        try {
            return new NotificationTap(notificationId, NotificationTargetType.valueOf(targetType), targetId);
        } catch (IllegalArgumentException e) {
            return null;   // a target this app version doesn't know
        }
    }
}
