package com.shayanalejandra.nouri.ui.restaurant.home;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.bumptech.glide.Glide;
import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantResponse;
import com.shayanalejandra.nouri.data.restaurant.RestaurantStatus;
import com.shayanalejandra.nouri.data.shared.Image;
import com.shayanalejandra.nouri.databinding.FragmentRestaurantHomeBinding;
import com.shayanalejandra.nouri.ui.common.Toaster;
import com.shayanalejandra.nouri.ui.notification.NotificationAdapter;
import com.shayanalejandra.nouri.ui.notification.NotificationTapViewModel;

/**
 * The restaurant's base screen, shown after login or profile setup. For now: the restaurant's
 * name, logo and category, where the admin's review is at (pending, approved, rejected, suspended),
 * and its newest notifications. Branches, postings and orders get added later.
 *
 * It's also where notifications start for a signed-in restaurant, like ClientShellFragment for
 * clients: it registers the phone for push notifications, asks for the permission to show them
 * (Android 13+), and handles a tapped push (NotificationTapViewModel, filled by MainActivity).
 * Draws RestaurantHomeUiState and forwards what the user does to RestaurantHomeViewModel.
 */
public class RestaurantHomeFragment extends Fragment {

    private FragmentRestaurantHomeBinding binding;
    private RestaurantHomeViewModel viewModel;
    private NotificationAdapter adapter;

    /** Android 13+ asks the user before an app can show notifications. The answer needs no handling:
     *  without it, Android simply doesn't show them (the list here still has everything). */
    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> { });

    public RestaurantHomeFragment() {
        super(R.layout.fragment_restaurant_home);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        viewModel = new ViewModelProvider(this, new RestaurantHomeViewModel.Factory(
                container.getRestaurantRepository(), container.getNotificationRepository(),
                container.getDeviceRepository(), container.getAuthRepository()))
                .get(RestaurantHomeViewModel.class);

        // Once per screen, not each time its view comes back.
        viewModel.registerDevice();
        if (savedInstanceState == null) askNotificationPermission();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentRestaurantHomeBinding.bind(view);

        // User actions → ViewModel
        binding.signOutButton.setOnClickListener(v -> viewModel.signOut());
        binding.markAllReadButton.setOnClickListener(v -> viewModel.markAllRead());
        adapter = new NotificationAdapter(item -> viewModel.open(item));
        binding.notificationList.setAdapter(adapter);

        // State → screen
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);

        // A push notification was tapped (MainActivity keeps it): mark it read and reload, since
        // it's usually the admin's answer. Also right after login, when the app was started by the tap.
        NotificationTapViewModel taps = new ViewModelProvider(requireActivity()).get(NotificationTapViewModel.class);
        taps.getPendingTap().observe(getViewLifecycleOwner(), tap -> {
            if (tap == null) return;
            taps.onTapHandled();
            viewModel.openPush(tap.notificationId);
        });

        // Shown again (e.g. back from the background): the admin may have answered since.
        viewModel.refresh();
    }

    private void render(RestaurantHomeUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        binding.signOutButton.setEnabled(!state.signedOut);
        binding.markAllReadButton.setEnabled(!state.loading && !state.empty);
        adapter.submitList(state.notifications);
        binding.emptyText.setVisibility(state.empty ? View.VISIBLE : View.GONE);

        binding.category.setVisibility(state.categoryName == null ? View.GONE : View.VISIBLE);
        binding.category.setText(state.categoryName);
        if (state.restaurant != null) showRestaurant(state.restaurant);

        if (state.message != null) {
            Toaster.show(binding.getRoot(), state.message);
            viewModel.onMessageShown();
        }
        if (state.signedOut) {
            viewModel.onSignedOutHandled();
            NavHostFragment.findNavController(this).navigate(R.id.action_restaurant_home_to_login);
        }
    }

    /** The top bar and the review's card. */
    private void showRestaurant(@NonNull RestaurantResponse restaurant) {
        binding.name.setText(restaurant.getName());

        // Same as the restaurant logos elsewhere: Glide loads it; null shows the placeholder.
        Image logo = restaurant.getLogo();
        Glide.with(binding.logo)
                .load(logo == null ? null : logo.getUrl())
                .placeholder(R.drawable.bg_logo_placeholder)
                .into(binding.logo);

        RestaurantStatus status = restaurant.getStatus();
        binding.statusCard.setVisibility(status == null ? View.GONE : View.VISIBLE);
        if (status == null) return;
        binding.status.setText(statusText(status));
        binding.status.setTextColor(ContextCompat.getColor(requireContext(), statusColor(status)));
        binding.statusDetails.setText(statusDetails(status));

        // The admin's reason, only for the statuses that have one.
        String reason = restaurant.getStatusReason();
        boolean showReason = reason != null && !reason.isEmpty()
                && (status == RestaurantStatus.REJECTED || status == RestaurantStatus.SUSPENDED);
        binding.statusReason.setVisibility(showReason ? View.VISIBLE : View.GONE);
        binding.statusReason.setText(showReason ? getString(R.string.restaurant_status_reason, reason) : null);
    }

    @StringRes
    private static int statusText(@NonNull RestaurantStatus status) {
        switch (status) {
            case APPROVED: return R.string.restaurant_status_approved;
            case REJECTED: return R.string.restaurant_status_rejected;
            case SUSPENDED: return R.string.restaurant_status_suspended;
            case PENDING:
            default: return R.string.restaurant_status_pending;
        }
    }

    @StringRes
    private static int statusDetails(@NonNull RestaurantStatus status) {
        switch (status) {
            case APPROVED: return R.string.restaurant_status_approved_details;
            case REJECTED: return R.string.restaurant_status_rejected_details;
            case SUSPENDED: return R.string.restaurant_status_suspended_details;
            case PENDING:
            default: return R.string.restaurant_status_pending_details;
        }
    }

    /** Our color tokens (colors.xml): green when live, amber while waiting, red when refused. */
    @ColorRes
    private static int statusColor(@NonNull RestaurantStatus status) {
        switch (status) {
            case APPROVED: return R.color.primary;
            case REJECTED:
            case SUSPENDED: return R.color.destructive;
            case PENDING:
            default: return R.color.warning;
        }
    }

    /** Android 13+: asks once for the permission to show notifications, if it isn't given yet. */
    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;   // allowed by default before
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) return;
        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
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
