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
                callback.onError(failureError(call, t));
            }
        });
    }

    /**
     * Same as enqueue, for calls whose success has no body: 204 No Content, e.g. a DELETE.
     * enqueue would report those as an error, because it expects a body.
     */
    public void enqueueNoContent(@NonNull Call<Void> call, @NonNull ApiCallback<NoContent> callback) {
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(NoContent.INSTANCE);
                } else {
                    callback.onError(ApiError.fromStatus(response.code()));
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                callback.onError(failureError(call, t));
            }
        });
    }

    /** The ApiError for a call that got no usable response. Shared by both enqueue methods. */
    @NonNull
    private ApiError failureError(@NonNull Call<?> call, @NonNull Throwable t) {
        if (BuildConfig.DEBUG) {
            // The real reason behind the user-facing message. Logcat filter: tag:NouriApi
            Log.w(TAG, call.request().method() + " " + call.request().url() + " failed", t);
        }
        if (t instanceof IOException) {
            // No response at all. Ask Android whether the problem is on the phone's side.
            return networkStatus.isOnline() ? ApiError.SERVER_UNREACHABLE : ApiError.OFFLINE;
        }
        // We got a response but couldn't read it.
        return ApiError.UNKNOWN;
    }
}
