package com.shayanalejandra.nouri.data.notification;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.installations.FirebaseInstallations;
import com.google.firebase.messaging.FirebaseMessaging;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.NotificationApi;

/**
 * DeviceRepository backed by our Spring Boot API. Asks Firebase for this install's id first
 * (FirebaseInstallations), then sends it. Registering also tells Firebase Cloud Messaging (FCM) to
 * accept pushes for that id: having an id isn't enough. Needs firebase_messaging_installation_id_enabled
 * in AndroidManifest.xml.
 */
public class ApiDeviceRepository implements DeviceRepository {

    /** Logcat filter: tag:NouriPush */
    private static final String TAG = "NouriPush";

    private final NotificationApi api;
    private final ApiCalls apiCalls;
    private final FirebaseInstallations installations;
    private final FirebaseMessaging messaging;

    public ApiDeviceRepository(@NonNull NotificationApi api, @NonNull ApiCalls apiCalls,
                               @NonNull FirebaseInstallations installations, @NonNull FirebaseMessaging messaging) {
        this.api = api;
        this.apiCalls = apiCalls;
        this.installations = installations;
        this.messaging = messaging;
    }

    @Override
    public void registerThisDevice(@NonNull ApiCallback<NoContent> callback) {
        // FCM first: the backend forgets a device when FCM says it doesn't know it.
        // Firebase answers on the main thread, like ApiCalls does.
        messaging.register().addOnCompleteListener(registered -> {
            if (!registered.isSuccessful()) {
                Log.w(TAG, "FCM didn't register this phone", registered.getException());
                callback.onError(ApiError.UNKNOWN);   // e.g. Google Play services missing
                return;
            }
            installations.getId().addOnCompleteListener(task -> {
                if (!task.isSuccessful() || task.getResult() == null) {
                    callback.onError(ApiError.UNKNOWN);
                    return;
                }
                apiCalls.enqueueNoContent(api.registerDevice(task.getResult()), callback);
            });
        });
    }

    @Override
    public void removeThisDevice(@NonNull ApiCallback<NoContent> callback) {
        installations.getId().addOnCompleteListener(task -> {
            if (!task.isSuccessful() || task.getResult() == null) {
                callback.onError(ApiError.UNKNOWN);
                return;
            }
            apiCalls.enqueueNoContent(api.removeDevice(task.getResult()), callback);
        });
    }
}
