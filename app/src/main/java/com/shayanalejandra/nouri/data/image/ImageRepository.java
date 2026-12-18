package com.shayanalejandra.nouri.data.image;

import android.net.Uri;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.dto.ImageUploadResponse;

/**
 * Images the user picks on the phone and the backend stores (Firebase Storage): a restaurant's logo
 * for now, later food pictures. Uploading only stores the file; the request that uses it (e.g.
 * creating the restaurant) sends back its path.
 */
public interface ImageRepository {

    /**
     * POST /api/images. {@code image} is what the photo picker returned (a content:// Uri).
     * BAD_REQUEST means the server refused the file (not a JPG, PNG or WebP, or over 5 MB).
     */
    void uploadImage(@NonNull Uri image, @NonNull ApiCallback<ImageUploadResponse> callback);
}
