package com.shayanalejandra.nouri.ui.restaurant.shell;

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
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.bumptech.glide.Glide;
import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.notification.NotificationTargetType;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantResponse;
import com.shayanalejandra.nouri.data.restaurant.RestaurantStatus;
import com.shayanalejandra.nouri.data.shared.Image;
import com.shayanalejandra.nouri.databinding.FragmentRestaurantShellBinding;
import com.shayanalejandra.nouri.ui.common.Toaster;
import com.shayanalejandra.nouri.ui.notification.NotificationButton;
import com.shayanalejandra.nouri.ui.notification.NotificationTapViewModel;
import com.shayanalejandra.nouri.ui.restaurant.orders.RestaurantOrderFragment;

/**
 * The restaurant's base screen, shown after login or profile setup: who's signed in and the bell
 * (notifications) on top, the current tab, and the bottom menu (Orders, Postings, Branches, Account).
 * Until the restaurant is approved, a card over the tabs says where the admin's review is at.
 *
 * The tabs are shown by this fragment's own NavHostFragment (nav_restaurant_tabs.xml), and
 * NavigationUI links the menu to it, like in ClientShellFragment.
 *
 * It's also where notifications start for a signed-in restaurant: it registers the phone for push
 * notifications, asks for the permission to show them (Android 13+), and handles a tapped push
 * (NotificationTapViewModel, filled by MainActivity).
 * Draws RestaurantShellUiState and forwards what the user does to RestaurantShellViewModel.
 */
public class RestaurantShellFragment extends Fragment {

    private FragmentRestaurantShellBinding binding;
    private RestaurantShellViewModel viewModel;

    /** Android 13+ asks the user before an app can show notifications. The answer needs no handling:
     *  without it, Android simply doesn't show them (the bell's list still has everything). */
    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> { });

    public RestaurantShellFragment() {
        super(R.layout.fragment_restaurant_shell);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppContainer container = container();
        viewModel = new ViewModelProvider(this, new RestaurantShellViewModel.Factory(
                container.getRestaurantRepository(), container.getNotificationRepository(),
                container.getDeviceRepository()))
                .get(RestaurantShellViewModel.class);

        // Once per screen, not each time its view comes back.
        viewModel.registerDevice();
        if (savedInstanceState == null) askNotificationPermission();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentRestaurantShellBinding.bind(view);

        // The NavHostFragment declared in the layout is a child of this fragment.
        NavHostFragment tabsHost = (NavHostFragment) getChildFragmentManager()
                .findFragmentById(R.id.restaurant_nav_host);
        if (tabsHost != null) {
            NavigationUI.setupWithNavController(binding.bottomNav, tabsHost.getNavController());
        }
        // MainActivity already pads the whole screen for the system bars. Without this, the bottom
        // menu would add the navigation bar's height a second time, under its icons.
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNav, (v, insets) -> insets);

        binding.notificationButton.notificationIcon.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_restaurant_shell_to_notifications));

        binding.resubmitButton.setOnClickListener(v -> {
            NavController nav = NavHostFragment.findNavController(this);
            // A second, very quick tap: the first one is already opening the form.
            NavDestination current = nav.getCurrentDestination();
            if (current == null || current.getId() != R.id.restaurantShellFragment) return;
            nav.navigate(R.id.action_restaurant_shell_to_profile);
        });

        // State → screen
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);

        // Something new happened: the bell's count, and maybe the admin's answer.
        container().getLiveUpdates().observe(getViewLifecycleOwner(), viewModel::refresh);

        // A push notification was tapped (MainActivity keeps it): mark it read and reload. An order
        // also opens its page. Also when the app was started by the tap.
        NotificationTapViewModel taps = new ViewModelProvider(requireActivity()).get(NotificationTapViewModel.class);
        taps.getPendingTap().observe(getViewLifecycleOwner(), tap -> {
            if (tap == null) return;
            taps.onTapHandled();
            viewModel.openPush(tap.notificationId);
            if (tap.targetType == NotificationTargetType.ORDER) {
                NavHostFragment.findNavController(this).navigate(
                        R.id.action_restaurant_shell_to_order, RestaurantOrderFragment.args(tap.targetId));
            }
        });
    }

    @NonNull
    private AppContainer container() {
        return ((NouriApplication) requireActivity().getApplication()).getContainer();
    }

    /** Also runs when the user comes back to the app: the admin may have answered since. */
    @Override
    public void onStart() {
        super.onStart();
        viewModel.refresh();
    }

    private void render(RestaurantShellUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        NotificationButton.render(binding.notificationButton, state.unreadCount);

        binding.category.setVisibility(state.categoryName == null ? View.GONE : View.VISIBLE);
        binding.category.setText(state.categoryName);
        if (state.restaurant != null) showRestaurant(state.restaurant);

        if (state.message != null) {
            Toaster.show(binding.getRoot(), state.message);
            viewModel.onMessageShown();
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
        // Approved: nothing left to say, so the tabs get the space.
        boolean showStatus = status != null && status != RestaurantStatus.APPROVED;
        binding.statusCard.setVisibility(showStatus ? View.VISIBLE : View.GONE);
        if (!showStatus) return;
        binding.status.setText(statusText(status));
        binding.status.setTextColor(ContextCompat.getColor(requireContext(), statusColor(status)));
        binding.statusDetails.setText(statusDetails(status));

        binding.resubmitButton.setVisibility(status == RestaurantStatus.REJECTED ? View.VISIBLE : View.GONE);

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
            case REJECTED: return R.string.restaurant_status_rejected;
            case SUSPENDED: return R.string.restaurant_status_suspended;
            case PENDING:
            default: return R.string.restaurant_status_pending;
        }
    }

    @StringRes
    private static int statusDetails(@NonNull RestaurantStatus status) {
        switch (status) {
            case REJECTED: return R.string.restaurant_status_rejected_details;
            case SUSPENDED: return R.string.restaurant_status_suspended_details;
            case PENDING:
            default: return R.string.restaurant_status_pending_details;
        }
    }

    /** Our color tokens (colors.xml): amber while waiting, red when refused. */
    @ColorRes
    private static int statusColor(@NonNull RestaurantStatus status) {
        switch (status) {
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
        binding = null;
    }
}
