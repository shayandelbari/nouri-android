package com.shayanalejandra.nouri.data.notification;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.NoContent;

/**
 * This phone as a receiver of push notifications (/api/me/devices). The backend sends pushes to
 * every device registered for the signed-in user. A device is identified by its Firebase
 * Installation ID: one install of the app, not a person, so it stays the same when someone else
 * signs in on this phone.
 */
public interface DeviceRepository {

    /** PUT /api/me/devices/{id}: call after every sign-in and app start; repeating it changes nothing. */
    void registerThisDevice(@NonNull ApiCallback<NoContent> callback);

    /** DELETE /api/me/devices/{id}: call BEFORE signing out, the request needs the user's token. */
    void removeThisDevice(@NonNull ApiCallback<NoContent> callback);
}
