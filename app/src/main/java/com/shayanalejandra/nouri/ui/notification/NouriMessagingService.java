package com.shayanalejandra.nouri.ui.notification;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.shayanalejandra.nouri.MainActivity;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;

import java.util.Map;

/**
 * Receives the backend's push notifications (Firebase Cloud Messaging) while the app is OPEN.
 * When the app is closed or in the background, Android shows them by itself and this isn't called;
 * when it's open, Android shows nothing, so this shows the same notification, and tells
 * the open screen to reload (LiveUpdates). Declared in AndroidManifest.xml.
 *
 * No onNewToken: the backend addresses this phone by its Firebase Installation ID
 * (DeviceRepository), which doesn't change when FCM renews its token.
 */
public class NouriMessagingService extends FirebaseMessagingService {

    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        // First the open screen, which reloads (LiveUpdates). It doesn't need the permission below.
        String notificationId = message.getData().get(NotificationTap.KEY_NOTIFICATION_ID);
        ((NouriApplication) getApplication()).getContainer().getLiveUpdates().onPush(notificationId);

        // Nothing to show: it only says that something changed, e.g. the restaurant confirmed a pickup
        // on the website (the backend's PushService.pushRefresh).
        RemoteMessage.Notification content = message.getNotification();
        if (content == null) return;

        // Android 13+: no permission (the user said no), no notification.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        String channel = content.getChannelId() != null ? content.getChannelId() : NotificationChannels.UPDATES;
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channel)
                .setSmallIcon(R.drawable.ic_bell)
                .setContentTitle(content.getTitle())
                .setContentText(content.getBody())
                // The full text, as Android shows it for the backend's pushes.
                .setStyle(new NotificationCompat.BigTextStyle().bigText(content.getBody()))
                .setAutoCancel(true)
                .setContentIntent(openApp(message.getData()));

        // Each entry has its own id, so a newer notification doesn't replace an older one.
        int id = notificationId == null ? (int) System.currentTimeMillis() : notificationId.hashCode();
        NotificationManagerCompat.from(this).notify(id, builder.build());
    }

    /**
     * Help function: what a tap does. Opens MainActivity with the push's data as extras, the same
     * keys Android puts there for the pushes it shows itself, so NotificationTap reads both.
     * SINGLE_TOP + CLEAR_TOP: reuses the open MainActivity (onNewIntent) instead of starting a second one.
     */
    @NonNull
    private PendingIntent openApp(@NonNull Map<String, String> data) {
        Intent intent = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        for (Map.Entry<String, String> entry : data.entrySet()) {
            intent.putExtra(entry.getKey(), entry.getValue());
        }
        String notificationId = data.get(NotificationTap.KEY_NOTIFICATION_ID);
        return PendingIntent.getActivity(this, notificationId == null ? 0 : notificationId.hashCode(),
                intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
