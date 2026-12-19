package com.shayanalejandra.nouri.ui.restaurant.notifications;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.notification.NotificationTargetType;
import com.shayanalejandra.nouri.databinding.FragmentNotificationsBinding;
import com.shayanalejandra.nouri.ui.notification.NotificationInbox;
import com.shayanalejandra.nouri.ui.notification.NotificationListItem;
import com.shayanalejandra.nouri.ui.restaurant.orders.RestaurantOrderFragment;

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
     * - ORDER: the order's page, on top of this screen, so Back returns here.
     * - RESTAURANT (approved, rejected, suspended): back to the shell, which shows the status and
     *   the reason until it's approved.
     * The others are only marked as read.
     */
    private void open(@NonNull NotificationListItem item) {
        NavController navController = NavHostFragment.findNavController(this);
        if (item.targetType == NotificationTargetType.ORDER && item.targetId != null) {
            navController.navigate(R.id.action_restaurant_notifications_to_order,
                    RestaurantOrderFragment.args(item.targetId));
        } else if (item.targetType == NotificationTargetType.RESTAURANT) {
            navController.popBackStack(R.id.restaurantShellFragment, false);
        }
    }
}
