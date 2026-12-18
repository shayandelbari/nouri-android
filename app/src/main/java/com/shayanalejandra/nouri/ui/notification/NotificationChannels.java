package com.shayanalejandra.nouri.ui.notification;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.R;

/**
 * The Android notification channels: the groups a user can turn on or off in the phone's settings.
 * Every push from the backend names one of them (PushService.channelOf), so the ids here must be
 * exactly the backend's ORDERS_CHANNEL and UPDATES_CHANNEL.
 */
public final class NotificationChannels {

    private NotificationChannels() {}

    /** Order news: confirmed, cancelled, refunded, pickup closing soon. Same id as the backend. */
    public static final String ORDERS = "orders";
    /** Everything else, e.g. a favorite branch posted food. Same id as the backend. */
    public static final String UPDATES = "updates";

    /**
     * Creates the channels. Called at every app start (NouriApplication); creating a channel that
     * exists only updates its name, and never the settings the user changed.
     */
    public static void create(@NonNull Context context) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) return;
        // HIGH: sound and a banner on screen, since an order is time-sensitive (like the backend's HIGH priority).
        manager.createNotificationChannel(new NotificationChannel(ORDERS,
                context.getString(R.string.notification_channel_orders), NotificationManager.IMPORTANCE_HIGH));
        manager.createNotificationChannel(new NotificationChannel(UPDATES,
                context.getString(R.string.notification_channel_updates), NotificationManager.IMPORTANCE_DEFAULT));
    }
}
