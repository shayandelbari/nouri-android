package com.shayanalejandra.nouri.data.remote;

import com.shayanalejandra.nouri.data.remote.dto.ReportRequest;
import com.shayanalejandra.nouri.data.remote.dto.ReviewRequest;
import com.shayanalejandra.nouri.data.remote.dto.ReviewResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

/**
 * Reviews and reports (/api/reviews, /api/reports) on the client's PICKED_UP orders.
 * Client side only here. Used by data.feedback.
 *
 * One of our backend's endpoint groups, described as a Java interface. Retrofit writes the
 * implementation: each method becomes an HTTP request, and the JSON response becomes the return type.
 * AppContainer creates every *Api from the same Retrofit instance, so they share one HTTP client.
 *
 * Paths have no leading slash, so they're added to the base URL (BuildConfig.API_BASE_URL).
 * The Authorization header is added to every request by AuthInterceptor.
 */
public interface FeedbackApi {

    /** The caller's own reviews (any status). */
    @GET("api/reviews/me")
    Call<List<ReviewResponse>> getMyReviews();

    /** Reviews a PICKED_UP order. 201; 409 if it wasn't picked up or was already reviewed. */
    @POST("api/reviews")
    Call<ReviewResponse> createReview(@Body ReviewRequest request);

    /** Ids of the caller's orders it already reported. */
    @GET("api/reports/me")
    Call<List<String>> getMyReportedOrders();

    /** Reports a PICKED_UP order. 204 with no body; 409 if not picked up or already reported. */
    @POST("api/reports")
    Call<Void> createReport(@Body ReportRequest request);
}
