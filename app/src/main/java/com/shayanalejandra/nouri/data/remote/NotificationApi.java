package com.shayanalejandra.nouri.data.remote;

import com.shayanalejandra.nouri.data.remote.dto.NotificationResponse;
import com.shayanalejandra.nouri.data.remote.dto.UnreadCountResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * The caller's notifications (/api/me/notifications, the in-app inbox) and the devices that get
 * them as push notifications (/api/me/devices). The same for every role. Used by data.notification.
 *
 * One of our backend's endpoint groups, described as a Java interface. Retrofit writes the
 * implementation: each method becomes an HTTP request, and the JSON response becomes the return type.
 * AppContainer creates every *Api from the same Retrofit instance, so they share one HTTP client.
 *
 * Paths have no leading slash, so they're added to the base URL (BuildConfig.API_BASE_URL).
 * The Authorization header is added to every request by AuthInterceptor.
 */
public interface NotificationApi {

    /**
     * One page of the caller's notifications, newest first. before: null for the first page, then
     * the createdAt of the last one received. limit: 1 to 50 (the server keeps it in that range).
     */
    @GET("api/me/notifications")
    Call<List<NotificationResponse>> getMyNotifications(@Query("before") String before,
                                                        @Query("limit") int limit);

    /** How many are unread, for the bell's badge. */
    @GET("api/me/notifications/unread-count")
    Call<UnreadCountResponse> getUnreadCount();

    /** Marks one as read. 204 with no body; 404 if it doesn't exist, 403 if it's someone else's. */
    @PATCH("api/me/notifications/{id}/read")
    Call<Void> markRead(@Path("id") String notificationId);

    /** Marks all of the caller's notifications as read. 204 with no body. */
    @PATCH("api/me/notifications/read")
    Call<Void> markAllRead();

    /**
     * Registers this phone for push notifications. deviceId: its Firebase Installation ID.
     * 204 with no body; sending it again changes nothing. 404 before POST /api/me.
     */
    @PUT("api/me/devices/{deviceId}")
    Call<Void> registerDevice(@Path("deviceId") String deviceId);

    /** Stops push notifications on this phone. 204, also if it wasn't registered. Needs the token: call before signing out. */
    @DELETE("api/me/devices/{deviceId}")
    Call<Void> removeDevice(@Path("deviceId") String deviceId);
}
