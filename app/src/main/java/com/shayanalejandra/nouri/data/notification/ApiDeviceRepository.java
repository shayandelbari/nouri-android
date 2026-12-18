package com.shayanalejandra.nouri.data.notification;

import androidx.annotation.NonNull;

import com.google.firebase.installations.FirebaseInstallations;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.NotificationApi;

/**
 * DeviceRepository backed by our Spring Boot API. Asks Firebase for this install's id first
 * (FirebaseInstallations, which Firebase Cloud Messaging uses to reach the phone), then sends it.
 */
public class ApiDeviceRepository implements DeviceRepository {

    private final NotificationApi api;
    private final ApiCalls apiCalls;
    private final FirebaseInstallations installations;

    public ApiDeviceRepository(@NonNull NotificationApi api, @NonNull ApiCalls apiCalls,
                               @NonNull FirebaseInstallations installations) {
        this.api = api;
        this.apiCalls = apiCalls;
        this.installations = installations;
    }

    @Override
    public void registerThisDevice(@NonNull ApiCallback<NoContent> callback) {
        // Firebase answers on the main thread, like ApiCalls does.
        installations.getId().addOnCompleteListener(task -> {
            if (!task.isSuccessful() || task.getResult() == null) {
                callback.onError(ApiError.UNKNOWN);   // e.g. Google Play services missing
                return;
            }
            apiCalls.enqueueNoContent(api.registerDevice(task.getResult()), callback);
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
