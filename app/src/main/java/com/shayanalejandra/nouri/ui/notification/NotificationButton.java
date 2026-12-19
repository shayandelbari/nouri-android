package com.shayanalejandra.nouri.ui.notification;

import android.view.View;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.ViewNotificationButtonBinding;

/**
 * The bell (view_notification_button.xml) at the right end of a home screen's top bar, for clients and
 * restaurants: opens the notifications, with
 * a badge counting the unread ones. Same idea as CartButton.
 */
public final class NotificationButton {

    private NotificationButton() {}

    /** Shows the count on the badge, or hides the badge when everything is read. */
    public static void render(@NonNull ViewNotificationButtonBinding button, long unread) {
        button.notificationCount.setVisibility(unread > 0 ? View.VISIBLE : View.GONE);
        // Past 99 the badge would be too wide, so it says "99+".
        button.notificationCount.setText(unread > 99 ? "99+" : String.valueOf(unread));
        int count = (int) Math.min(unread, Integer.MAX_VALUE);
        button.notificationIcon.setContentDescription(button.getRoot().getResources()
                .getQuantityString(R.plurals.notifications_button_description, count, count));
    }
}
