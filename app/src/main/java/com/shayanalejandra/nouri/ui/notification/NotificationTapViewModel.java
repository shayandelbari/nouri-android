package com.shayanalejandra.nouri.ui.notification;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

/**
 * Holds a tapped push notification until a screen can open what it points to. It belongs to
 * MainActivity (new ViewModelProvider(requireActivity())), so it survives the login screen: when
 * the app was closed, the tap arrives before the user is signed in, and the client shell (or the
 * restaurant shell) handles it once it's shown. No Factory needed: it has no constructor arguments.
 */
public class NotificationTapViewModel extends ViewModel {

    private final MutableLiveData<NotificationTap> pendingTap = new MutableLiveData<>(null);

    /** The tap waiting to be opened, or null. */
    @NonNull
    public LiveData<NotificationTap> getPendingTap() {
        return pendingTap;
    }

    /** Called by MainActivity with the tap from its intent (nothing happens for null). */
    public void setPendingTap(@Nullable NotificationTap tap) {
        if (tap != null) pendingTap.setValue(tap);
    }

    /** Called by the screen that opened it, so it isn't opened again (e.g. after rotation). */
    public void onTapHandled() {
        pendingTap.setValue(null);
    }
}
