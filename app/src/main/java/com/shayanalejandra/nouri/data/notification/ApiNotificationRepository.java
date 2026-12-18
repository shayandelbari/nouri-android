package com.shayanalejandra.nouri.data.notification;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.NotificationApi;
import com.shayanalejandra.nouri.data.remote.dto.NotificationResponse;
import com.shayanalejandra.nouri.data.remote.dto.UnreadCountResponse;

import java.util.List;

/** NotificationRepository backed by our Spring Boot API. Same shape as ApiFavoriteRepository. */
public class ApiNotificationRepository implements NotificationRepository {

    private final NotificationApi api;
    private final ApiCalls apiCalls;

    public ApiNotificationRepository(@NonNull NotificationApi api, @NonNull ApiCalls apiCalls) {
        this.api = api;
        this.apiCalls = apiCalls;
    }

    @Override
    public void getMyNotifications(@Nullable String before, int limit,
                                   @NonNull ApiCallback<List<NotificationResponse>> callback) {
        // A null before is left out of the URL by Retrofit: the first page.
        apiCalls.enqueue(api.getMyNotifications(before, limit), callback);
    }

    @Override
    public void getUnreadCount(@NonNull ApiCallback<UnreadCountResponse> callback) {
        apiCalls.enqueue(api.getUnreadCount(), callback);
    }

    @Override
    public void markRead(@NonNull String notificationId, @NonNull ApiCallback<NoContent> callback) {
        apiCalls.enqueueNoContent(api.markRead(notificationId), callback);
    }

    @Override
    public void markAllRead(@NonNull ApiCallback<NoContent> callback) {
        apiCalls.enqueueNoContent(api.markAllRead(), callback);
    }
}
