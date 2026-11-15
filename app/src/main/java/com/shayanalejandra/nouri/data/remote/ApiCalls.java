package com.shayanalejandra.nouri.data.remote;

import androidx.annotation.NonNull;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Runs a Retrofit call in the background and reports the result as an ApiCallback. */
public final class ApiCalls {

    private ApiCalls() {}

    public static <T> void enqueue(@NonNull Call<T> call, @NonNull ApiCallback<T> callback) {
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
                // IOException = the request never got a response (offline, timeout, server down).
                // Anything else = we got a response but couldn't read it.
                callback.onError(t instanceof IOException ? ApiError.NETWORK : ApiError.UNKNOWN);
            }
        });
    }
}
