package com.shayanalejandra.nouri;

import android.app.Application;

import androidx.annotation.NonNull;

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
    }

    @NonNull
    public AppContainer getContainer() {
        return container;
    }
}
