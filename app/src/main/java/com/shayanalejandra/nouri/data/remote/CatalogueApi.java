package com.shayanalejandra.nouri.data.remote;

import com.shayanalejandra.nouri.data.remote.dto.PostingResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

/**
 * Postings: the food on sale at the branches. Used by data.catalogue.
 *
 * One of our backend's endpoint groups, described as a Java interface. Retrofit writes the
 * implementation: each method becomes an HTTP request, and the JSON response becomes the return type.
 * AppContainer creates every *Api from the same Retrofit instance, so they share one HTTP client.
 *
 * Paths have no leading slash, so they're added to the base URL (BuildConfig.API_BASE_URL).
 * The Authorization header is added to every request by AuthInterceptor.
 */
public interface CatalogueApi {

    /** A branch's ACTIVE postings: the food on sale there right now. */
    @GET("api/postings/branch/{branchId}")
    Call<List<PostingResponse>> getBranchPostings(@Path("branchId") String branchId);

    /** Every ACTIVE posting not expired yet, from every branch, the one expiring soonest first. Clients only. */
    @GET("api/postings/active")
    Call<List<PostingResponse>> getActivePostings();
}
