package com.shayanalejandra.nouri;

import android.app.Application;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.ui.notification.NotificationChannels;
import com.stripe.android.PaymentConfiguration;

/**
 * Created by Android once, before any screen, and lives as long as the app process.
 * It owns the AppContainer so every screen shares the same objects.
 */
public class NouriApplication extends Application {

    private AppContainer container;

    @Override
    public void onCreate() {
        super.onCreate();
        container = new AppContainer(this);
        // Stripe's payment sheet reads the publishable key from here. Empty: payments are off
        // (see STRIPE_PUBLISHABLE_KEY in app/build.gradle.kts), and the cart screen says so.
        if (!BuildConfig.STRIPE_PUBLISHABLE_KEY.isEmpty()) {
            PaymentConfiguration.init(this, BuildConfig.STRIPE_PUBLISHABLE_KEY);
        }
        // The channels the backend's push notifications are shown in (orders, updates).
        NotificationChannels.create(this);
    }

    @NonNull
    public AppContainer getContainer() {
        return container;
    }
}
