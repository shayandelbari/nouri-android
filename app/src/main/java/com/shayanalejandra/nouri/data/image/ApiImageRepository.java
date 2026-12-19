package com.shayanalejandra.nouri.data.image;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.WorkerThread;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.DownsampleStrategy;
import com.bumptech.glide.request.FutureTarget;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.ImageApi;
import com.shayanalejandra.nouri.data.remote.dto.ImageUploadResponse;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

/**
 * ImageRepository backed by our Spring Boot API. Phone photos are often bigger than the server's
 * 5 MB limit, and some are in formats it refuses (HEIC), so every image is made smaller and
 * converted to WebP first. WebP also keeps a logo's transparent background, which JPG can't.
 */
public class ApiImageRepository implements ImageRepository {

    private static final String TAG = "NouriImages";

    /** The multipart part name the backend's ImageController reads. */
    private static final String PART_NAME = "file";
    /** The longest side of an uploaded image, in pixels. Enough for a full-width photo on a phone. */
    private static final int MAX_SIDE = 1280;
    /** 0 to 100: lower makes a smaller file, but shows more. */
    private static final int QUALITY = 85;

    private final ImageApi api;
    private final ApiCalls apiCalls;
    private final Context context;
    /** Reading and shrinking a photo takes a moment: on the main thread, the screen would freeze. */
    private final ExecutorService background = Executors.newSingleThreadExecutor();
    private final Handler mainThread = new Handler(Looper.getMainLooper());

    /** @param context the Application, which lives as long as the app (never an Activity). */
    public ApiImageRepository(@NonNull ImageApi api, @NonNull ApiCalls apiCalls, @NonNull Context context) {
        this.api = api;
        this.apiCalls = apiCalls;
        this.context = context;
    }

    @Override
    public void uploadImage(@NonNull Uri image, @NonNull ApiCallback<ImageUploadResponse> callback) {
        background.execute(() -> {
            byte[] webp;
            try {
                webp = shrink(image);
            } catch (IOException e) {
                Log.w(TAG, "Couldn't read the image", e);
                // Callbacks always run on the main thread (see ApiCallback).
                mainThread.post(() -> callback.onError(ApiError.BAD_REQUEST));
                return;
            }
            // The file name is only a label: the server recognizes the image by its content.
            MultipartBody.Part part = MultipartBody.Part.createFormData(PART_NAME, "image.webp",
                    RequestBody.create(webp, MediaType.get("image/webp")));
            apiCalls.enqueue(api.uploadImage(part), callback);
        });
    }

    /**
     * The image as a WebP file of at most MAX_SIDE pixels. Glide reads it: it understands the
     * formats the phone does, and turns photos the right way up (cameras often save them sideways).
     */
    @NonNull
    @WorkerThread
    private byte[] shrink(@NonNull Uri image) throws IOException {
        FutureTarget<Bitmap> loading = Glide.with(context)
                .asBitmap()
                .load(image)
                .downsample(DownsampleStrategy.CENTER_INSIDE)   // fits inside the size, never enlarged
                .disallowHardwareConfig()                       // we need its pixels, not to draw it
                .submit(MAX_SIDE, MAX_SIDE);
        try {
            Bitmap bitmap = loading.get();   // waits: we're on the background thread
            ByteArrayOutputStream webp = new ByteArrayOutputStream();
            if (!bitmap.compress(webpFormat(), QUALITY, webp)) {
                throw new IOException("The image couldn't be converted to WebP");
            }
            return webp.toByteArray();
        } catch (ExecutionException e) {
            throw new IOException(e);   // not an image, or the file is gone
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException(e);
        } finally {
            Glide.with(context).clear(loading);   // gives the bitmap's memory back
        }
    }

    /** Android 11 renamed the format; older phones only know the first name. */
    @NonNull
    @SuppressWarnings("deprecation")
    private static Bitmap.CompressFormat webpFormat() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? Bitmap.CompressFormat.WEBP_LOSSY
                : Bitmap.CompressFormat.WEBP;
    }
}
