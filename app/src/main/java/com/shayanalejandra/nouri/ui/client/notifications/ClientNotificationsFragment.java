package com.shayanalejandra.nouri.ui.client.notifications;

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
import com.shayanalejandra.nouri.ui.client.branch.ClientBranchFragment;
import com.shayanalejandra.nouri.ui.client.shell.ClientShellFragment;
import com.shayanalejandra.nouri.ui.notification.NotificationInbox;
import com.shayanalejandra.nouri.ui.notification.NotificationListItem;

/**
 * The client's notifications (the bell on the Home tab): order news and favorites' new food, newest
 * first. Tapping one opens it: an order opens the Orders tab, a branch opens its page.
 * Covers the bottom menu, like the cart: it's a screen of nav_client.xml, not a tab.
 * The list itself is NotificationInbox, shared with restaurants.
 */
public class ClientNotificationsFragment extends Fragment {

    public ClientNotificationsFragment() {
        super(R.layout.fragment_notifications);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        NotificationInbox.attach(this, FragmentNotificationsBinding.bind(view),
                R.string.client_notifications_empty, this::open);
    }

    /**
     * Opens what a tapped notification is about.
     * - ORDER: back to the shell, which switches to the Orders tab (same handoff as the cart after a payment).
     * - BRANCH: the branch page, on top of this screen, so Back returns here.
     */
    private void open(@NonNull NotificationListItem item) {
        NavController navController = NavHostFragment.findNavController(this);
        if (item.targetType == NotificationTargetType.ORDER) {
            navController.getBackStackEntry(R.id.clientShellFragment).getSavedStateHandle()
                    .set(ClientShellFragment.OPEN_ORDERS, true);
            navController.popBackStack(R.id.clientShellFragment, false);
        } else if (item.targetType == NotificationTargetType.BRANCH && item.targetId != null) {
            // No names here (null): the branch page loads them.
            navController.navigate(R.id.action_client_notifications_to_branch,
                    ClientBranchFragment.args(item.targetId, null, null, null));
        }
    }
}
