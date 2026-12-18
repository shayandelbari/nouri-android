package com.shayanalejandra.nouri.ui.restaurant.home;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.data.auth.AuthRepository;
import com.shayanalejandra.nouri.data.notification.DeviceRepository;
import com.shayanalejandra.nouri.data.notification.NotificationRepository;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.dto.NotificationResponse;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantResponse;
import com.shayanalejandra.nouri.data.restaurant.RestaurantRepository;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;
import com.shayanalejandra.nouri.ui.notification.NotificationListItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The restaurant home's logic and state:
 * - the restaurant's profile and where the admin's review is at (GET /api/restaurants/me);
 * - its newest notifications (GET /api/me/notifications), e.g. approved or rejected by the admin.
 *   Tapping one marks it read; there are no restaurant screens to open yet;
 * - push notifications: registers this phone, like ClientShellViewModel does for clients;
 * - signing out, like ClientAccountViewModel.
 */
public class RestaurantHomeViewModel extends ViewModel {

    /** Notifications shown on the home (the server allows 1 to 50). */
    private static final int NOTIFICATION_LIMIT = 20;

    private final RestaurantRepository restaurantRepository;
    private final NotificationRepository notificationRepository;
    private final DeviceRepository deviceRepository;
    private final AuthRepository authRepository;
    private final MutableLiveData<RestaurantHomeUiState> state =
            new MutableLiveData<>(RestaurantHomeUiState.idle());

    /** Requests still running; the progress bar shows while there's at least one. */
    private int pending;
    /** Counts notification loads, so the answer of an older one (still arriving) is ignored. */
    private int notificationLoad;
    /** The admin's categories, loaded once, to show the restaurant's category name. */
    @Nullable private List<RestaurantCategoryResponse> categories;
    /** Registered during this ViewModel's life (it outlives rotations): once is enough. */
    private boolean deviceRegistered;

    public RestaurantHomeViewModel(@NonNull RestaurantRepository restaurantRepository,
                                   @NonNull NotificationRepository notificationRepository,
                                   @NonNull DeviceRepository deviceRepository,
                                   @NonNull AuthRepository authRepository) {
        this.restaurantRepository = restaurantRepository;
        this.notificationRepository = notificationRepository;
        this.deviceRepository = deviceRepository;
        this.authRepository = authRepository;
    }

    @NonNull
    public LiveData<RestaurantHomeUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with idle(). */
    @NonNull
    private RestaurantHomeUiState current() {
        RestaurantHomeUiState current = state.getValue();
        return current == null ? RestaurantHomeUiState.idle() : current;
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
        loadNotifications();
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

    /** The newest notifications, replacing what was loaded. */
    private void loadNotifications() {
        int load = ++notificationLoad;
        started();
        notificationRepository.getMyNotifications(null, NOTIFICATION_LIMIT,
                new ApiCallback<List<NotificationResponse>>() {
                    @Override
                    public void onSuccess(@NonNull List<NotificationResponse> page) {
                        if (load == notificationLoad) {
                            List<NotificationListItem> rows = new ArrayList<>(page.size());
                            for (NotificationResponse notification : page) {
                                NotificationListItem item = NotificationListItem.from(notification);
                                if (item != null) rows.add(item);
                            }
                            state.setValue(current().withNotifications(rows));
                        }
                        finished();
                    }

                    @Override
                    public void onError(@NonNull ApiError error) {
                        if (load == notificationLoad) {
                            state.setValue(current().withMessage(UiMessage.error(ApiErrorMessages.of(error))));
                        }
                        finished();
                    }
                });
    }

    /** A row was tapped: shown as read right away, and on the server. */
    public void open(@NonNull NotificationListItem item) {
        if (item.read) return;
        replaceRows(item.id);
        notificationRepository.markRead(item.id, IGNORE_ERRORS);
    }

    /** "Mark all as read": on the server, then every row here. */
    public void markAllRead() {
        if (current().loading) return;
        started();
        notificationRepository.markAllRead(new ApiCallback<NoContent>() {
            @Override
            public void onSuccess(@NonNull NoContent result) {
                replaceRows(null);
                finished();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                state.setValue(current().withMessage(UiMessage.error(ApiErrorMessages.of(error))));
                finished();
            }
        });
    }

    /** Help function: marks the row with this id as read, or every row when id is null. */
    private void replaceRows(@Nullable String id) {
        List<NotificationListItem> rows = new ArrayList<>(current().notifications.size());
        for (NotificationListItem row : current().notifications) {
            rows.add(id == null || row.id.equals(id) ? row.asRead() : row);
        }
        state.setValue(current().withNotifications(rows));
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
     * Called each time the home is created; repeating it is harmless on the server.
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
                // Try again next time the home is created (e.g. next sign-in).
                deviceRegistered = false;
            }
        });
    }

    /**
     * Stops this phone's push notifications first (the request needs the user's token, so it must
     * come before signing out), then signs out. Same as ClientAccountViewModel.signOut().
     */
    public void signOut() {
        if (current().signedOut) return;   // ignore double taps
        started();
        deviceRepository.removeThisDevice(new ApiCallback<NoContent>() {
            @Override
            public void onSuccess(@NonNull NoContent result) {
                finishSignOut();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                finishSignOut();
            }
        });
    }

    private void finishSignOut() {
        authRepository.signOut();
        finished();
        state.setValue(current().withSignedOut(true));
    }

    /** Marking one row read is not worth a toast if it fails: it just stays unread on the server. */
    private static final ApiCallback<NoContent> IGNORE_ERRORS = new ApiCallback<NoContent>() {
        @Override
        public void onSuccess(@NonNull NoContent result) {
        }

        @Override
        public void onError(@NonNull ApiError error) {
        }
    };

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        if (current().message != null) {
            state.setValue(current().withMessage(null));
        }
    }

    /** Called by the screen after it went back to login, so it doesn't go twice. */
    public void onSignedOutHandled() {
        if (current().signedOut) {
            state.setValue(current().withSignedOut(false));
        }
    }

    /**
     * Tells Android how to create a RestaurantHomeViewModel, since it needs repositories
     * in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final RestaurantRepository restaurantRepository;
        private final NotificationRepository notificationRepository;
        private final DeviceRepository deviceRepository;
        private final AuthRepository authRepository;

        public Factory(@NonNull RestaurantRepository restaurantRepository,
                       @NonNull NotificationRepository notificationRepository,
                       @NonNull DeviceRepository deviceRepository,
                       @NonNull AuthRepository authRepository) {
            this.restaurantRepository = restaurantRepository;
            this.notificationRepository = notificationRepository;
            this.deviceRepository = deviceRepository;
            this.authRepository = authRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(RestaurantHomeViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new RestaurantHomeViewModel(restaurantRepository,
                    notificationRepository, deviceRepository, authRepository));
        }
    }
}
