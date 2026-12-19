package com.shayanalejandra.nouri.ui.restaurant.notifications;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.notification.NotificationTargetType;
import com.shayanalejandra.nouri.databinding.FragmentNotificationsBinding;
import com.shayanalejandra.nouri.ui.notification.NotificationInbox;
import com.shayanalejandra.nouri.ui.notification.NotificationListItem;

/**
 * The restaurant's notifications (the bell on its base screen): new orders and the admin's answers, newest
 * first. The list itself is NotificationInbox, shared with clients.
 */
public class RestaurantNotificationsFragment extends Fragment {

    public RestaurantNotificationsFragment() {
        super(R.layout.fragment_notifications);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        NotificationInbox.attach(this, FragmentNotificationsBinding.bind(view),
                R.string.restaurant_notifications_empty, this::open);
    }

    /**
     * RESTAURANT (approved, rejected, suspended): back to the shell, which shows the status and
     * the reason until it's approved. The others are only marked as read.
     * TODO: ORDER opens the order's page, once it exists.
     */
    private void open(@NonNull NotificationListItem item) {
        if (item.targetType == NotificationTargetType.RESTAURANT) {
            NavHostFragment.findNavController(this).popBackStack(R.id.restaurantShellFragment, false);
        }
    }
}
