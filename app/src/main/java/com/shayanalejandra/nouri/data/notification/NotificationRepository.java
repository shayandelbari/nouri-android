package com.shayanalejandra.nouri.data.notification;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.dto.NotificationResponse;
import com.shayanalejandra.nouri.data.remote.dto.UnreadCountResponse;

import java.util.List;

/**
 * The signed-in user's notification inbox (the bell). Same place as the backend's
 * NotificationController (controller/notification). The backend creates the notifications when
 * things happen (an order is cancelled, a favorite posts food...); the app only reads them.
 */
public interface NotificationRepository {

    /**
     * GET /api/me/notifications: one page, newest first. before: null for the first page, then the
     * createdAt of the last one received.
     */
    void getMyNotifications(@Nullable String before, int limit,
                            @NonNull ApiCallback<List<NotificationResponse>> callback);

    /** GET /api/me/notifications/unread-count: the bell's badge. */
    void getUnreadCount(@NonNull ApiCallback<UnreadCountResponse> callback);

    /** PATCH /api/me/notifications/{id}/read: 204. NOT_FOUND if it's gone (they expire after 30 days). */
    void markRead(@NonNull String notificationId, @NonNull ApiCallback<NoContent> callback);

    /** PATCH /api/me/notifications/read: 204. */
    void markAllRead(@NonNull ApiCallback<NoContent> callback);
}
