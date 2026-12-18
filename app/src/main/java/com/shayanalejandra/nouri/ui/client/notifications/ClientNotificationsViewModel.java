package com.shayanalejandra.nouri.ui.client.notifications;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.data.notification.NotificationRepository;
import com.shayanalejandra.nouri.data.notification.NotificationTargetType;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.dto.NotificationResponse;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.ArrayList;
import java.util.List;

/**
 * The notifications screen's logic and state: the client's inbox (GET /api/me/notifications), newest
 * first, one page at a time as the list is scrolled. Tapping a row marks it read and opens what it's
 * about; "Mark all as read" clears the bell's badge. The backend creates the notifications.
 */
public class ClientNotificationsViewModel extends ViewModel {

    /** Rows per request (the server allows 1 to 50). */
    private static final int PAGE_SIZE = 20;

    private final NotificationRepository notificationRepository;
    private final MutableLiveData<ClientNotificationsUiState> state =
            new MutableLiveData<>(ClientNotificationsUiState.idle());
    /** Counts first-page loads, so the answer of an older one (still arriving) is ignored. */
    private int loadNumber;

    public ClientNotificationsViewModel(@NonNull NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @NonNull
    public LiveData<ClientNotificationsUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with idle(). */
    @NonNull
    private ClientNotificationsUiState current() {
        ClientNotificationsUiState current = state.getValue();
        return current == null ? ClientNotificationsUiState.idle() : current;
    }

    /** Called every time the screen is shown: the newest page, replacing what was loaded. */
    public void refresh() {
        loadPage(null);
    }

    /** Called when the list is scrolled near its end: the next older page, if there is one. */
    public void loadMore() {
        ClientNotificationsUiState now = current();
        if (now.loading || !now.hasMore || now.notifications.isEmpty()) return;
        loadPage(now.notifications.get(now.notifications.size() - 1).createdAt);
    }

    /** before: null for the newest page, else the createdAt of the last row shown. */
    private void loadPage(@Nullable String before) {
        int load = before == null ? ++loadNumber : loadNumber;
        state.setValue(current().withLoading(true));
        notificationRepository.getMyNotifications(before, PAGE_SIZE,
                new ApiCallback<List<NotificationResponse>>() {
                    @Override
                    public void onSuccess(@NonNull List<NotificationResponse> page) {
                        if (load != loadNumber) return;
                        List<NotificationListItem> rows = before == null
                                ? new ArrayList<>() : new ArrayList<>(current().notifications);
                        for (NotificationResponse notification : page) {
                            NotificationListItem item = toItem(notification);
                            if (item != null) rows.add(item);
                        }
                        // A full page means there may be more; a shorter one was the last.
                        state.setValue(current().withLoading(false)
                                .withNotifications(rows, page.size() == PAGE_SIZE));
                    }

                    @Override
                    public void onError(@NonNull ApiError error) {
                        if (load != loadNumber) return;
                        state.setValue(current().withLoading(false)
                                .withMessage(UiMessage.error(ApiErrorMessages.of(error))));
                    }
                });
    }

    /** One row, or null if the server sent one without an id (nothing to mark read). */
    @Nullable
    private static NotificationListItem toItem(@NonNull NotificationResponse notification) {
        if (notification.getId() == null) return null;
        NotificationResponse.Target target = notification.getTarget();
        return new NotificationListItem(notification.getId(),
                notification.getTitle() == null ? "" : notification.getTitle(),
                notification.getBody() == null ? "" : notification.getBody(),
                target == null ? null : target.getType(),
                target == null ? null : target.getId(),
                notification.isRead(), notification.getCreatedAt());
    }

    /**
     * A row was tapped: shown as read right away (and on the server), then the screen opens what
     * it's about, if the client app has a screen for it.
     */
    public void open(@NonNull NotificationListItem item) {
        if (!item.read) {
            replaceRows(item.id);
            notificationRepository.markRead(item.id, IGNORE_ERRORS);
        }
        boolean openable = item.targetId != null
                && (item.targetType == NotificationTargetType.ORDER
                || item.targetType == NotificationTargetType.BRANCH);
        if (openable) state.setValue(current().withOpen(item));
    }

    /** "Mark all as read": on the server, then every row here. */
    public void markAllRead() {
        if (current().loading) return;
        state.setValue(current().withLoading(true));
        notificationRepository.markAllRead(new ApiCallback<NoContent>() {
            @Override
            public void onSuccess(@NonNull NoContent result) {
                state.setValue(current().withLoading(false));
                replaceRows(null);
            }

            @Override
            public void onError(@NonNull ApiError error) {
                state.setValue(current().withLoading(false)
                        .withMessage(UiMessage.error(ApiErrorMessages.of(error))));
            }
        });
    }

    /** Help function: marks the row with this id as read, or every row when id is null. */
    private void replaceRows(@Nullable String id) {
        ClientNotificationsUiState now = current();
        List<NotificationListItem> rows = new ArrayList<>(now.notifications.size());
        for (NotificationListItem row : now.notifications) {
            rows.add(id == null || row.id.equals(id) ? row.asRead() : row);
        }
        state.setValue(now.withNotifications(rows, now.hasMore));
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

    /** Called by the screen after it opened the tapped row, so it doesn't open it twice. */
    public void onOpenHandled() {
        if (current().open != null) {
            state.setValue(current().withOpen(null));
        }
    }

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        if (current().message != null) {
            state.setValue(current().withMessage(null));
        }
    }

    /**
     * Tells Android how to create a ClientNotificationsViewModel, since it needs a repository
     * in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final NotificationRepository notificationRepository;

        public Factory(@NonNull NotificationRepository notificationRepository) {
            this.notificationRepository = notificationRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(ClientNotificationsViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new ClientNotificationsViewModel(notificationRepository));
        }
    }
}
