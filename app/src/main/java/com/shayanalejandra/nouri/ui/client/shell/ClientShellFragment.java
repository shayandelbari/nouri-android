package com.shayanalejandra.nouri.ui.client.shell;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.FragmentClientShellBinding;
import com.shayanalejandra.nouri.ui.client.branch.ClientBranchFragment;
import com.shayanalejandra.nouri.ui.notification.NotificationTap;
import com.shayanalejandra.nouri.ui.notification.NotificationTapViewModel;

/**
 * The client's base screen, shown after login or profile setup: the current tab, and the bottom
 * menu (Home, Favorites, Orders, Profile). It's a fragment, not a second Activity, so the app keeps
 * one Activity and one navigation flow (nav_main.xml) for every screen.
 *
 * The tabs are shown by this fragment's own NavHostFragment (nav_client_tabs.xml).
 * NavigationUI links the menu to it: tapping an item opens that tab, the selected item follows
 * Back, and each tab keeps its own history.
 *
 * It's also where notifications start for a signed-in client: it registers the phone for push
 * notifications, asks for the permission to show them (Android 13+), and opens what a tapped push
 * points to (NotificationTapViewModel, filled by MainActivity).
 */
public class ClientShellFragment extends Fragment {

    /**
     * Key another screen sets to true on this screen's back stack entry (SavedStateHandle) to have
     * the Orders tab opened when it comes back here. Used by the cart after a payment.
     */
    public static final String OPEN_ORDERS = "openOrders";

    private ClientShellViewModel viewModel;

    /** Android 13+ asks the user before an app can show notifications. The answer needs no handling:
     *  without it, Android simply doesn't show them (the in-app inbox still has everything). */
    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> { });

    public ClientShellFragment() {
        super(R.layout.fragment_client_shell);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        viewModel = new ViewModelProvider(this, new ClientShellViewModel.Factory(
                container.getDeviceRepository(), container.getNotificationRepository()))
                .get(ClientShellViewModel.class);

        // Once per shell, not each time the view comes back from a branch page or the cart.
        viewModel.registerDevice();
        if (savedInstanceState == null) askNotificationPermission();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentClientShellBinding binding = FragmentClientShellBinding.bind(view);

        // The NavHostFragment declared in the layout is a child of this fragment.
        NavHostFragment tabsHost = (NavHostFragment) getChildFragmentManager()
                .findFragmentById(R.id.client_nav_host);
        if (tabsHost != null) {
            NavigationUI.setupWithNavController(binding.bottomNav, tabsHost.getNavController());
        }

        // A screen above asked for the Orders tab (the cart, after a payment). Read once, then removed,
        // so coming back here later doesn't switch tabs again. Selecting the menu item goes through
        // NavigationUI like a tap, so the tab's history behaves as usual.
        SavedStateHandle handle = NavHostFragment.findNavController(this)
                .getBackStackEntry(R.id.clientShellFragment).getSavedStateHandle();
        handle.<Boolean>getLiveData(OPEN_ORDERS).observe(getViewLifecycleOwner(), open -> {
            if (Boolean.TRUE.equals(open)) {
                handle.remove(OPEN_ORDERS);
                binding.bottomNav.setSelectedItemId(R.id.clientOrdersFragment);
            }
        });

        // A push notification was tapped (MainActivity keeps it): open what it points to. Also right
        // after login, when the app was started by the tap.
        NotificationTapViewModel taps = new ViewModelProvider(requireActivity()).get(NotificationTapViewModel.class);
        taps.getPendingTap().observe(getViewLifecycleOwner(), tap -> {
            if (tap == null) return;
            taps.onTapHandled();
            viewModel.markRead(tap.notificationId);
            open(tap, binding);
        });

        // MainActivity already pads the whole screen for the system bars. Without this, the bottom
        // menu would add the navigation bar's height a second time, under its icons.
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNav, (v, insets) -> insets);
    }

    /**
     * Opens what a tapped notification is about: an order (cancelled, ready, pickup closing soon)
     * opens the Orders tab, a branch (a favorite posted food) opens its page. Other targets are for
     * restaurants or admins: nothing to open here.
     */
    private void open(@NonNull NotificationTap tap, @NonNull FragmentClientShellBinding binding) {
        switch (tap.targetType) {
            case ORDER:
                binding.bottomNav.setSelectedItemId(R.id.clientOrdersFragment);
                break;
            case BRANCH:
                // Same as from the Home tab, without the names (the page loads them).
                NavController main = NavHostFragment.findNavController(this);
                main.navigate(R.id.action_client_shell_to_branch,
                        ClientBranchFragment.args(tap.targetId, null, null, null));
                break;
            default:
                break;
        }
    }

    /** Android 13+: asks once for the permission to show notifications, if it isn't given yet. */
    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;   // allowed by default before
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) return;
        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
    }
}
