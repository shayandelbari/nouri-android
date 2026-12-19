package com.shayanalejandra.nouri.ui.common;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;

import java.util.function.Consumer;

/**
 * Waits for several requests that run at the same time, when a screen needs all their answers.
 * Use: make one, pass {@code group.add(value -> ...)} as the callback of each request, and
 * onLoaded runs once, after the last answer. If one fails, onFailed runs once instead.
 * Everything happens on the main thread, like every ApiCallback.
 */
public final class LoadGroup {

    private final Runnable onLoaded;
    private final Consumer<ApiError> onFailed;
    private int waitingFor;
    /** It failed or was cancelled: the answers still on their way are ignored. */
    private boolean stopped;

    public LoadGroup(@NonNull Runnable onLoaded, @NonNull Consumer<ApiError> onFailed) {
        this.onLoaded = onLoaded;
        this.onFailed = onFailed;
    }

    /** One more answer to wait for. @param keep stores it. */
    @NonNull
    public <T> ApiCallback<T> add(@NonNull Consumer<T> keep) {
        waitingFor++;
        return new ApiCallback<T>() {
            @Override
            public void onSuccess(@NonNull T value) {
                if (stopped) return;
                keep.accept(value);
                waitingFor--;
                if (waitingFor == 0) onLoaded.run();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                if (stopped) return;
                stopped = true;
                onFailed.accept(error);
            }
        };
    }

    /** A newer group replaces this one. */
    public void cancel() {
        stopped = true;
    }
}
