package com.shayanalejandra.nouri.ui.restaurant.shell;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.data.notification.DeviceRepository;
import com.shayanalejandra.nouri.data.notification.NotificationRepository;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantResponse;
import com.shayanalejandra.nouri.data.remote.dto.UnreadCountResponse;
import com.shayanalejandra.nouri.data.restaurant.RestaurantRepository;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.List;
import java.util.Objects;

/**
 * The restaurant shell's logic and state:
 * - the restaurant's profile and where the admin's review is at (GET /api/restaurants/me);
 * - how many notifications are unread, for the bell (GET /api/me/notifications/unread-count);
 * - push notifications: registers this phone, like ClientShellViewModel does for clients.
 */
public class RestaurantShellViewModel extends ViewModel {

    private final RestaurantRepository restaurantRepository;
    private final NotificationRepository notificationRepository;
    private final DeviceRepository deviceRepository;
    private final MutableLiveData<RestaurantShellUiState> state =
            new MutableLiveData<>(RestaurantShellUiState.idle());

    /** Requests still running; the progress bar shows while there's at least one. */
    private int pending;
    /** The admin's categories, loaded once, to show the restaurant's category name. */
    @Nullable private List<RestaurantCategoryResponse> categories;
    /** Registered during this ViewModel's life (it outlives rotations): once is enough. */
    private boolean deviceRegistered;

    public RestaurantShellViewModel(@NonNull RestaurantRepository restaurantRepository,
                                   @NonNull NotificationRepository notificationRepository,
                                   @NonNull DeviceRepository deviceRepository) {
        this.restaurantRepository = restaurantRepository;
        this.notificationRepository = notificationRepository;
        this.deviceRepository = deviceRepository;
    }

    @NonNull
    public LiveData<RestaurantShellUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with idle(). */
    @NonNull
    private RestaurantShellUiState current() {
        RestaurantShellUiState current = state.getValue();
        return current == null ? RestaurantShellUiState.idle() : current;
    }

    /** Help functions: a request starts or ends (it shows or hides the progress bar). */
    private void started() {
        pending++;
        state.setValue(current().withLoading(true));
    }

    private void finished() {
        pending = Math.max(0, pending - 1);
        state.setValue(current().withLoading(pending > 0));
    }

    /** Called every time the screen is shown: the review's status can change at any time. */
    public void refresh() {
        loadProfile();
        loadUnreadCount();
    }

    private void loadProfile() {
        started();
        restaurantRepository.getProfile(new ApiCallback<RestaurantResponse>() {
            @Override
            public void onSuccess(@NonNull RestaurantResponse restaurant) {
                state.setValue(current().withRestaurant(restaurant));
                finished();
                showCategoryName();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                state.setValue(current().withMessage(UiMessage.error(ApiErrorMessages.of(error))));
                finished();
            }
        });
    }

    /** The category's name for the restaurant's categoryId; the list is loaded the first time. */
    private void showCategoryName() {
        if (categories != null) {
            state.setValue(current().withCategoryName(categoryNameOf(current().restaurant)));
            return;
        }
        restaurantRepository.getCategories(new ApiCallback<List<RestaurantCategoryResponse>>() {
            @Override
            public void onSuccess(@NonNull List<RestaurantCategoryResponse> loaded) {
                categories = loaded;
                state.setValue(current().withCategoryName(categoryNameOf(current().restaurant)));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // Not worth a toast: the category line just stays hidden until the next refresh.
            }
        });
    }

    @Nullable
    private String categoryNameOf(@Nullable RestaurantResponse restaurant) {
        if (restaurant == null || categories == null) return null;
        for (RestaurantCategoryResponse category : categories) {
            if (Objects.equals(category.getId(), restaurant.getCategoryId())) return category.getName();
        }
        return null;   // e.g. an admin turned the category off since
    }

    /** Unread notifications, for the bell's badge (back from the notifications screen too). */
    private void loadUnreadCount() {
        notificationRepository.getUnreadCount(new ApiCallback<UnreadCountResponse>() {
            @Override
            public void onSuccess(@NonNull UnreadCountResponse unread) {
                state.setValue(current().withUnreadCount(unread.getCount()));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // Not worth a toast: the badge just keeps its last number.
            }
        });
    }

    /**
     * The restaurant opened this notification from the phone's notification list: mark it read,
     * then reload the screen, since it's usually news about the review (approved, rejected...).
     */
    public void openPush(@NonNull String notificationId) {
        notificationRepository.markRead(notificationId, new ApiCallback<NoContent>() {
            @Override
            public void onSuccess(@NonNull NoContent result) {
                refresh();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // NOT_FOUND: it expired. Anything else: it just stays unread. Show the news anyway.
                refresh();
            }
        });
    }

    /**
     * PUT /api/me/devices/{id}: this phone gets the restaurant's push notifications from now on.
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

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        if (current().message != null) {
            state.setValue(current().withMessage(null));
        }
    }

    /**
     * Tells Android how to create a RestaurantShellViewModel, since it needs repositories
     * in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final RestaurantRepository restaurantRepository;
        private final NotificationRepository notificationRepository;
        private final DeviceRepository deviceRepository;

        public Factory(@NonNull RestaurantRepository restaurantRepository,
                       @NonNull NotificationRepository notificationRepository,
                       @NonNull DeviceRepository deviceRepository) {
            this.restaurantRepository = restaurantRepository;
            this.notificationRepository = notificationRepository;
            this.deviceRepository = deviceRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(RestaurantShellViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new RestaurantShellViewModel(restaurantRepository,
                    notificationRepository, deviceRepository));
        }
    }
}
