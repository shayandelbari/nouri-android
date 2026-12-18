package com.shayanalejandra.nouri.data.remote;

import com.shayanalejandra.nouri.data.remote.dto.ClientRequest;
import com.shayanalejandra.nouri.data.remote.dto.ClientResponse;
import com.shayanalejandra.nouri.data.remote.dto.FavoriteResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * The client's own data: profile (/api/clients/me) and favorite branches (/api/favorites).
 * The caller must have a CLIENT account (POST /api/me) and, for favorites, a profile. Used by data.client.
 *
 * One of our backend's endpoint groups, described as a Java interface. Retrofit writes the
 * implementation: each method becomes an HTTP request, and the JSON response becomes the return type.
 * AppContainer creates every *Api from the same Retrofit instance, so they share one HTTP client.
 *
 * Paths have no leading slash, so they're added to the base URL (BuildConfig.API_BASE_URL).
 * The Authorization header is added to every request by AuthInterceptor.
 */
public interface ClientApi {

    /** Creates the caller's client profile. 201, or 409 if it already exists. */
    @POST("api/clients/me")
    Call<ClientResponse> createClientProfile(@Body ClientRequest body);

    /** The caller's client profile. 404 if they never created it. */
    @GET("api/clients/me")
    Call<ClientResponse> getClientProfile();

    /** Replaces the caller's client profile. 403 until the profile exists. */
    @PUT("api/clients/me")
    Call<ClientResponse> updateClientProfile(@Body ClientRequest body);

    /**
     * Deletes the caller's whole client account: profile, cart, favorites, account and sign-in.
     * 204 with no body (see ApiCalls.enqueueNoContent). 409 while an order is in progress.
     */
    @DELETE("api/clients/me")
    Call<Void> deleteClientAccount();

    /** The caller's favorite branches (empty list if none). */
    @GET("api/favorites")
    Call<List<FavoriteResponse>> getFavorites();

    /** Adds a branch to the caller's favorites. 201; 404 if the branch doesn't exist, 409 if it's already one. */
    @POST("api/favorites/{branchId}")
    Call<FavoriteResponse> addFavorite(@Path("branchId") String branchId);

    /** Removes a branch from the caller's favorites. 204 with no body, 404 if it wasn't one. */
    @DELETE("api/favorites/{branchId}")
    Call<Void> removeFavorite(@Path("branchId") String branchId);
}
