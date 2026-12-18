package com.shayanalejandra.nouri.ui.client.shell;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.FragmentClientShellBinding;

/**
 * The client's base screen, shown after login or profile setup: the current tab, and the bottom
 * menu (Home, Favorites, Orders, Profile). It's a fragment, not a second Activity, so the app keeps
 * one Activity and one navigation flow (nav_main.xml) for every screen.
 *
 * The tabs are shown by this fragment's own NavHostFragment (nav_client_tabs.xml).
 * NavigationUI links the menu to it: tapping an item opens that tab, the selected item follows
 * Back, and each tab keeps its own history.
 */
public class ClientShellFragment extends Fragment {

    /**
     * Key another screen sets to true on this screen's back stack entry (SavedStateHandle) to have
     * the Orders tab opened when it comes back here. Used by the cart after a payment.
     */
    public static final String OPEN_ORDERS = "openOrders";

    public ClientShellFragment() {
        super(R.layout.fragment_client_shell);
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

        // MainActivity already pads the whole screen for the system bars. Without this, the bottom
        // menu would add the navigation bar's height a second time, under its icons.
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNav, (v, insets) -> insets);
    }
}
