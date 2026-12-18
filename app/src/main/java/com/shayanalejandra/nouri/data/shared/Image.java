package com.shayanalejandra.nouri.data.shared;

import androidx.annotation.Nullable;

/**
 * An image stored by the backend in Firebase Storage (entity.shared.Image): a restaurant's logo,
 * later food pictures. The app only needs the url, which it can load directly (see Glide).
 * Field names must match the backend's JSON.
 */
public final class Image {

    /** Where the file is inside the bucket. Only sent back to the server when changing an image. */
    private String storagePath;
    /** Download URL the app can show as is. */
    private String url;

    @Nullable public String getStoragePath() { return storagePath; }
    @Nullable public String getUrl() { return url; }
}
