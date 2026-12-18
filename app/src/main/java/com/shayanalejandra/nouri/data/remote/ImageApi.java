package com.shayanalejandra.nouri.data.remote;

import com.shayanalejandra.nouri.data.remote.dto.ImageUploadResponse;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

/**
 * Uploading images (/api/images): a restaurant's logo for now. The caller must have a RESTAURANT
 * account; the profile doesn't need to exist yet, since the logo is chosen while creating it.
 * Used by data.image.
 *
 * One of our backend's endpoint groups, described as a Java interface. Retrofit writes the
 * implementation: each method becomes an HTTP request, and the JSON response becomes the return type.
 * AppContainer creates every *Api from the same Retrofit instance, so they share one HTTP client.
 *
 * Paths have no leading slash, so they're added to the base URL (BuildConfig.API_BASE_URL).
 * The Authorization header is added to every request by AuthInterceptor.
 */
public interface ImageApi {

    /**
     * Stores one image, sent as the multipart part "file". JPG, PNG or WebP up to 5 MB; the server
     * checks the file's content, not its name. 400 if it isn't one of those.
     */
    @Multipart
    @POST("api/images")
    Call<ImageUploadResponse> uploadImage(@Part MultipartBody.Part file);
}
