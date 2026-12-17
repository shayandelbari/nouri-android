package com.shayanalejandra.nouri.data.remote;

import com.shayanalejandra.nouri.data.remote.dto.ClientRequest;
import com.shayanalejandra.nouri.data.remote.dto.ClientResponse;
import com.shayanalejandra.nouri.data.remote.dto.CreateMeRequest;
import com.shayanalejandra.nouri.data.remote.dto.MeResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;

/**
 * Our backend's endpoints, described as a Java interface. Retrofit writes the implementation:
 * each method becomes an HTTP request, and the JSON response becomes the return type.
 *
 * Paths have no leading slash, so they're added to the base URL (BuildConfig.API_BASE_URL).
 * The Authorization header is added to every request by AuthInterceptor.
 */
public interface ApiService {

    /** Creates the caller's account with their role. 201, or 409 if it already exists. */
    @POST("api/me")
    Call<MeResponse> createMe(@Body CreateMeRequest body);

    /** The caller's account. 404 if they never called createMe. */
    @GET("api/me")
    Call<MeResponse> getMe();

    // Client profile (/api/clients/me). The caller must have a CLIENT account (POST /api/me).

    /** Creates the caller's client profile. 201, or 409 if it already exists. */
    @POST("api/clients/me")
    Call<ClientResponse> createClientProfile(@Body ClientRequest body);

    /** The caller's client profile. 404 if they never created it. */
    @GET("api/clients/me")
    Call<ClientResponse> getClientProfile();

    /** Replaces the caller's client profile. 403 until the profile exists. */
    @PUT("api/clients/me")
    Call<ClientResponse> updateClientProfile(@Body ClientRequest body);
}
