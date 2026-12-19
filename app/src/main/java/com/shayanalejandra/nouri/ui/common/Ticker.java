package com.shayanalejandra.nouri.ui.common;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;

/** Runs something again and again while a screen is visible, e.g. to keep "12 minutes left" right. */
public final class Ticker {

    private Ticker() {}

    /** @param owner the screen's getViewLifecycleOwner(): it starts and stops with it. */
    public static void start(@NonNull LifecycleOwner owner, long everyMs, @NonNull Runnable onTick) {
        Handler mainThread = new Handler(Looper.getMainLooper());
        Runnable tick = new Runnable() {
            @Override
            public void run() {
                onTick.run();
                mainThread.postDelayed(this, everyMs);
            }
        };
        owner.getLifecycle().addObserver(new DefaultLifecycleObserver() {
            @Override
            public void onStart(@NonNull LifecycleOwner o) {
                mainThread.postDelayed(tick, everyMs);
            }

            @Override
            public void onStop(@NonNull LifecycleOwner o) {
                mainThread.removeCallbacks(tick);
            }
        });
    }
}
