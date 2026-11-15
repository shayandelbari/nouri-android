package com.shayanalejandra.nouri.data.remote;

import android.util.Log;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.BuildConfig;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Runs a Retrofit call in the background and reports the result as an ApiCallback.
 * One instance for the app (built in AppContainer) and shared by every repository.
 */
public final class ApiCalls {

    private static final String TAG = "NouriApi";

    private final NetworkStatus networkStatus;

    public ApiCalls(@NonNull NetworkStatus networkStatus) {
        this.networkStatus = networkStatus;
    }

    public <T> void enqueue(@NonNull Call<T> call, @NonNull ApiCallback<T> callback) {
        // enqueue = run on a background thread. On Android, Retrofit delivers the result
        // back on the main thread, so callbacks can update the UI directly.
        call.enqueue(new Callback<T>() {
            @Override
            public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
                T body = response.body();
                if (response.isSuccessful() && body != null) {
                    callback.onSuccess(body);
                } else {
                    callback.onError(ApiError.fromStatus(response.code()));
                }
            }

            @Override
            public void onFailure(@NonNull Call<T> call, @NonNull Throwable t) {
                if (BuildConfig.DEBUG) {
                    // The real reason behind the user-facing message. Logcat filter: tag:NouriApi
                    Log.w(TAG, call.request().method() + " " + call.request().url() + " failed", t);
                }
                if (t instanceof IOException) {
                    // No response at all. Ask Android whether the problem is on the phone's side.
                    callback.onError(networkStatus.isOnline()
                            ? ApiError.SERVER_UNREACHABLE
                            : ApiError.OFFLINE);
                } else {
                    // We got a response but couldn't read it.
                    callback.onError(ApiError.UNKNOWN);
                }
            }
        });
    }
}
