package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.Nullable;

/**
 * What POST /api/images answers once the file is stored. Matches the backend's ImageUploadResponse.
 * The path goes into the request that uses the image (e.g. RestaurantRequest.logoPath); the url can
 * be shown right away.
 */
public final class ImageUploadResponse {

    /** Where the file is inside the bucket. */
    private String imagePath;
    /** Download URL the app can show as is (with Glide). */
    private String url;

    @Nullable public String getImagePath() { return imagePath; }
    @Nullable public String getUrl() { return url; }
}
