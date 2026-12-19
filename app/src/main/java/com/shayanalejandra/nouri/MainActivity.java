package com.shayanalejandra.nouri;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.shayanalejandra.nouri.ui.notification.NotificationTap;
import com.shayanalejandra.nouri.ui.notification.NotificationTapViewModel;

public class MainActivity extends AppCompatActivity {

    /** Holds a tapped push notification until the signed-in screens open it. */
    private NotificationTapViewModel notificationTaps;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.nav_host_fragment), (v, insets) -> {
            // ime() = the on-screen keyboard, so it pushes content up instead of covering it.
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        notificationTaps = new ViewModelProvider(this).get(NotificationTapViewModel.class);
        // Started by a tap on a notification (the app was closed). Not again after a rotation.
        if (savedInstanceState == null) onNotificationTap(getIntent());
    }

    /**
     * A tap on a notification while the app is already open (launchMode singleTop in the manifest):
     * Android reuses this Activity instead of starting a new one.
     */
    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        onNotificationTap(intent);
    }

    /**
     * Keeps the tap for the signed-in user's base screen: the client shell (ClientShellFragment opens
     * what it points to) or the restaurant shell (RestaurantShellFragment). If a screen covers it (a
     * branch page, the cart...), goes back to it so it can do it now. Before sign-in neither is in
     * the back stack: nothing to go back to, the tap is handled after login.
     */
    private void onNotificationTap(@Nullable Intent intent) {
        NotificationTap tap = NotificationTap.fromIntent(intent);
        if (tap == null) return;
        notificationTaps.setPendingTap(tap);
        NavHostFragment host = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (host == null) return;
        NavController navController = host.getNavController();
        // popBackStack does nothing (returns false) when that screen isn't in the back stack, so
        // only the signed-in role's one is affected.
        if (!navController.popBackStack(R.id.clientShellFragment, false)) {
            navController.popBackStack(R.id.restaurantShellFragment, false);
        }
    }
}
