package com.shayanalejandra.nouri.ui.notification;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;

import com.shayanalejandra.nouri.data.notification.NotificationRepository;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.dto.NotificationResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Tells the screen that's open when something new happened (e.g. a new order), so it can reload.
 * One instance for the app (AppContainer). It finds out in two ways:
 * 1. a push notification arrives (NouriMessagingService): right away;
 * 2. the backup, since a push can be late or lost: every 15 seconds, it asks for the newest notification
 *    only, and compares it with the last one it knew. That's one small read, where reloading the
 *    orders would read all of them.
 * Every push restarts the 15 seconds. Nothing runs while no screen is listening.
 * Everything here happens on the main thread.
 */
public final class LiveUpdates {

    /** How often the backup checks. */
    private static final long CHECK_MS = 15_000;

    private final NotificationRepository notificationRepository;
    private final Handler mainThread = new Handler(Looper.getMainLooper());
    private final Runnable check = this::checkNewest;
    /** What the open screens do when something new happened. */
    private final List<Runnable> listeners = new ArrayList<>();

    /** The newest notification known, to notice a newer one. Only means something once baselineKnown. */
    @Nullable private String newestId;
    private boolean baselineKnown;
    /** Changes when a check that's still running is out of date, so its answer is ignored. */
    private int checkNumber;

    public LiveUpdates(@NonNull NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    /**
     * Runs onNews each time something new happens while this screen is visible. The screen still loads
     * its own content when it's shown (onStart); this only says when to load it again.
     *
     * @param owner the screen's getViewLifecycleOwner(): listening starts and stops with it.
     */
    public void observe(@NonNull LifecycleOwner owner, @NonNull Runnable onNews) {
        owner.getLifecycle().addObserver(new DefaultLifecycleObserver() {
            @Override
            public void onStart(@NonNull LifecycleOwner o) {
                add(onNews);
            }

            @Override
            public void onStop(@NonNull LifecycleOwner o) {
                remove(onNews);
            }
        });
    }

    /** A push arrived. Called from Firebase's background thread. */
    void onPush(@Nullable String notificationId) {
        mainThread.post(() -> {
            if (listeners.isEmpty()) return;   // whatever opens next loads its own content
            checkNumber++;
            if (notificationId != null) {
                newestId = notificationId;   // so the backup doesn't announce it a second time
                baselineKnown = true;
            }
            announce();
            scheduleCheck();
        });
    }

    private void add(@NonNull Runnable onNews) {
        listeners.add(onNews);
        if (listeners.size() > 1) return;   // already running for another screen
        baselineKnown = false;
        checkNewest();
    }

    private void remove(@NonNull Runnable onNews) {
        listeners.remove(onNews);
        if (!listeners.isEmpty()) return;
        checkNumber++;
        mainThread.removeCallbacks(check);
    }

    /** The backup. The first answer only sets the baseline: the screen has just loaded by itself. */
    private void checkNewest() {
        int number = ++checkNumber;
        notificationRepository.getMyNotifications(null, 1, new ApiCallback<List<NotificationResponse>>() {
            @Override
            public void onSuccess(@NonNull List<NotificationResponse> newest) {
                if (number != checkNumber) return;
                String id = newest.isEmpty() ? null : newest.get(0).getId();
                boolean isNew = baselineKnown && !Objects.equals(id, newestId);
                newestId = id;
                baselineKnown = true;
                scheduleCheck();
                if (isNew) announce();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // Offline, server down...: the next check may work.
                if (number == checkNumber) scheduleCheck();
            }
        });
    }

    private void scheduleCheck() {
        mainThread.removeCallbacks(check);
        mainThread.postDelayed(check, CHECK_MS);
    }

    private void announce() {
        // A copy: a listener may open another screen, which changes the list.
        for (Runnable onNews : new ArrayList<>(listeners)) onNews.run();
    }
}
