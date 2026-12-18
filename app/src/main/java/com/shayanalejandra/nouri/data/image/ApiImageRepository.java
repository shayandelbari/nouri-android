package com.shayanalejandra.nouri.data.image;

import android.content.ContentResolver;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.ImageApi;
import com.shayanalejandra.nouri.data.remote.dto.ImageUploadResponse;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okio.BufferedSink;
import okio.Okio;
import okio.Source;

/**
 * ImageRepository backed by our Spring Boot API. The picked file is streamed straight from the
 * phone's storage into the request (UriRequestBody), on OkHttp's background thread, so a 5 MB photo
 * is never read on the main thread or held in memory whole.
 */
public class ApiImageRepository implements ImageRepository {

    /** The multipart part name the backend's ImageController reads. */
    private static final String PART_NAME = "file";

    private final ImageApi api;
    private final ApiCalls apiCalls;
    /** Opens content:// Uris. The Application's, so it outlives every screen. */
    private final ContentResolver contentResolver;

    public ApiImageRepository(@NonNull ImageApi api, @NonNull ApiCalls apiCalls,
                              @NonNull ContentResolver contentResolver) {
        this.api = api;
        this.apiCalls = apiCalls;
        this.contentResolver = contentResolver;
    }

    @Override
    public void uploadImage(@NonNull Uri image, @NonNull ApiCallback<ImageUploadResponse> callback) {
        // The file name is only a label: the server recognizes the image by its content.
        MultipartBody.Part part = MultipartBody.Part.createFormData(PART_NAME, "image",
                new UriRequestBody(contentResolver, image));
        apiCalls.enqueue(api.uploadImage(part), callback);
    }

    /**
     * A request body that reads the picked file only when OkHttp sends it. If the file can't be
     * opened (e.g. deleted since it was picked), the request fails and ApiCalls reports an error.
     */
    private static final class UriRequestBody extends RequestBody {

        private final ContentResolver contentResolver;
        private final Uri uri;

        UriRequestBody(@NonNull ContentResolver contentResolver, @NonNull Uri uri) {
            this.contentResolver = contentResolver;
            this.uri = uri;
        }

        /** e.g. image/jpeg, as the phone knows it; null lets the server decide from the content. */
        @Nullable
        @Override
        public MediaType contentType() {
            String type = contentResolver.getType(uri);
            return type == null ? null : MediaType.parse(type);
        }

        @Override
        public void writeTo(@NonNull BufferedSink sink) throws IOException {
            InputStream input = contentResolver.openInputStream(uri);
            if (input == null) throw new FileNotFoundException(uri.toString());
            try (Source source = Okio.source(input)) {
                sink.writeAll(source);
            }
        }
    }
}
