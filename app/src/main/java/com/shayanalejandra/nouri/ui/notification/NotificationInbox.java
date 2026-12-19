package com.shayanalejandra.nouri.ui.notification;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.databinding.FragmentNotificationsBinding;
import com.shayanalejandra.nouri.ui.common.Toaster;

/**
 * Connects the notifications screen (fragment_notifications.xml) to a NotificationInboxViewModel.
 * The client's and the restaurant's screens each call {@link #attach} once, so the inbox is written
 * once; they only differ in what a tapped notification opens. Same idea as SignUpForm.
 */
public final class NotificationInbox {

    /** Load the next page when the last visible row is this close to the end of the list. */
    private static final int LOAD_MORE_THRESHOLD = 3;

    private NotificationInbox() {}

    /**
     * Call from onViewCreated.
     *
     * @param emptyText shown when there are no notifications.
     * @param onOpen opens what a tapped notification is about. Its targetType and targetId are never
     *               null here; do nothing for a type the role has no screen for.
     */
    public static void attach(@NonNull Fragment fragment, @NonNull FragmentNotificationsBinding binding,
                              @StringRes int emptyText, @NonNull NotificationAdapter.OnOpen onOpen) {
        AppContainer container = ((NouriApplication) fragment.requireActivity().getApplication())
                .getContainer();
        NotificationInboxViewModel viewModel = new ViewModelProvider(fragment,
                new NotificationInboxViewModel.Factory(container.getNotificationRepository()))
                .get(NotificationInboxViewModel.class);

        binding.emptyText.setText(emptyText);

        // User actions → ViewModel
        binding.backButton.setOnClickListener(v -> NavHostFragment.findNavController(fragment).navigateUp());
        binding.markAllReadButton.setOnClickListener(v -> viewModel.markAllRead());
        NotificationAdapter adapter = new NotificationAdapter(viewModel::open);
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
        viewModel.getState().observe(fragment.getViewLifecycleOwner(), state -> {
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
                onOpen.open(item);
            }
        });

        // Shown again (e.g. back from what a notification opened): load the newest ones.
        viewModel.refresh();

        // A new one arrived while the list is open.
        container.getLiveUpdates().observe(fragment.getViewLifecycleOwner(), viewModel::refresh);
    }
}
