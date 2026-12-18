package com.shayanalejandra.nouri.ui.client.shell;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.data.notification.DeviceRepository;
import com.shayanalejandra.nouri.data.notification.NotificationRepository;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.NoContent;

/**
 * The client shell's background work for notifications. Nothing to draw, so no UiState:
 * - registers this phone for push notifications once the client is in (after login or profile setup);
 * - marks a tapped push notification as read in the inbox.
 * Neither is worth bothering the client with when it fails, so errors are ignored.
 */
public class ClientShellViewModel extends ViewModel {

    private final DeviceRepository deviceRepository;
    private final NotificationRepository notificationRepository;
    /** Registered during this ViewModel's life (it outlives rotations): once is enough. */
    private boolean deviceRegistered;

    public ClientShellViewModel(@NonNull DeviceRepository deviceRepository,
                                @NonNull NotificationRepository notificationRepository) {
        this.deviceRepository = deviceRepository;
        this.notificationRepository = notificationRepository;
    }

    /**
     * PUT /api/me/devices/{id}: this phone gets the client's push notifications from now on.
     * Called each time the shell is created; repeating it is harmless on the server.
     */
    public void registerDevice() {
        if (deviceRegistered) return;
        deviceRegistered = true;
        deviceRepository.registerThisDevice(new ApiCallback<NoContent>() {
            @Override
            public void onSuccess(@NonNull NoContent result) {
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // Try again next time the shell is created (e.g. next sign-in).
                deviceRegistered = false;
            }
        });
    }

    /** The client opened this notification from the phone's notification list: mark it read in the inbox. */
    public void markRead(@NonNull String notificationId) {
        notificationRepository.markRead(notificationId, new ApiCallback<NoContent>() {
            @Override
            public void onSuccess(@NonNull NoContent result) {
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // NOT_FOUND: it expired. Anything else: it just stays unread in the inbox.
            }
        });
    }

    /**
     * Tells Android how to create a ClientShellViewModel, since it needs repositories
     * in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final DeviceRepository deviceRepository;
        private final NotificationRepository notificationRepository;

        public Factory(@NonNull DeviceRepository deviceRepository,
                       @NonNull NotificationRepository notificationRepository) {
            this.deviceRepository = deviceRepository;
            this.notificationRepository = notificationRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(ClientShellViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new ClientShellViewModel(deviceRepository, notificationRepository));
        }
    }
}
