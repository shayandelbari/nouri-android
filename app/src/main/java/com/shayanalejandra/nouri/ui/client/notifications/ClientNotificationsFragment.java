package com.shayanalejandra.nouri.ui.client.notifications;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.notification.NotificationTargetType;
import com.shayanalejandra.nouri.databinding.FragmentClientNotificationsBinding;
import com.shayanalejandra.nouri.ui.client.branch.ClientBranchFragment;
import com.shayanalejandra.nouri.ui.client.shell.ClientShellFragment;
import com.shayanalejandra.nouri.ui.common.Toaster;
import com.shayanalejandra.nouri.ui.notification.NotificationAdapter;
import com.shayanalejandra.nouri.ui.notification.NotificationListItem;

/**
 * The client's notifications (the bell on the Home tab): order news and favorites' new food, newest
 * first. Tapping one opens it: an order opens the Orders tab, a branch opens its page.
 * Covers the bottom menu, like the cart: it's a screen of nav_client.xml, not a tab.
 * Draws ClientNotificationsUiState and forwards taps to ClientNotificationsViewModel.
 */
public class ClientNotificationsFragment extends Fragment {

    /** Load the next page when the last visible row is this close to the end of the list. */
    private static final int LOAD_MORE_THRESHOLD = 3;

    private FragmentClientNotificationsBinding binding;
    private ClientNotificationsViewModel viewModel;
    private NotificationAdapter adapter;

    public ClientNotificationsFragment() {
        super(R.layout.fragment_client_notifications);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentClientNotificationsBinding.bind(view);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        viewModel = new ViewModelProvider(this,
                new ClientNotificationsViewModel.Factory(container.getNotificationRepository()))
                .get(ClientNotificationsViewModel.class);

        // User actions → ViewModel
        binding.backButton.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        binding.markAllReadButton.setOnClickListener(v -> viewModel.markAllRead());
        adapter = new NotificationAdapter(item -> viewModel.open(item));
        binding.notificationList.setAdapter(adapter);

        // Scrolled near the end: ask for the older ones.
        binding.notificationList.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView list, int dx, int dy) {
                LinearLayoutManager layout = (LinearLayoutManager) list.getLayoutManager();
                if (dy > 0 && layout != null && layout.findLastVisibleItemPosition()
                        >= adapter.getItemCount() - LOAD_MORE_THRESHOLD) {
                    viewModel.loadMore();
                }
            }
        });

        // State → screen
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);

        // Shown again (e.g. back from an order or a branch): load the newest ones.
        viewModel.refresh();
    }

    private void render(ClientNotificationsUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        adapter.submitList(state.notifications);
        binding.emptyText.setVisibility(state.empty ? View.VISIBLE : View.GONE);
        binding.markAllReadButton.setEnabled(!state.loading && !state.empty);

        if (state.message != null) {
            Toaster.show(binding.getRoot(), state.message);
            viewModel.onMessageShown();
        }
        if (state.open != null) {
            NotificationListItem item = state.open;
            viewModel.onOpenHandled();
            open(item);
        }
    }

    /**
     * Opens what a tapped notification is about. The ViewModel only asks for ORDER and BRANCH
     * rows with a target id.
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

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // The adapter holds views of this layout; let both go with it.
        binding.notificationList.setAdapter(null);
        binding = null;
        adapter = null;
    }
}
