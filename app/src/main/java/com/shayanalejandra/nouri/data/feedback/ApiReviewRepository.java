package com.shayanalejandra.nouri.data.feedback;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.FeedbackApi;
import com.shayanalejandra.nouri.data.remote.dto.ReviewRequest;
import com.shayanalejandra.nouri.data.remote.dto.ReviewResponse;

import java.util.List;

/** ReviewRepository backed by our Spring Boot API. Same shape as ApiFavoriteRepository. */
public class ApiReviewRepository implements ReviewRepository {

    private final FeedbackApi api;
    private final ApiCalls apiCalls;

    public ApiReviewRepository(@NonNull FeedbackApi api, @NonNull ApiCalls apiCalls) {
        this.api = api;
        this.apiCalls = apiCalls;
    }

    @Override
    public void getMyReviews(@NonNull ApiCallback<List<ReviewResponse>> callback) {
        apiCalls.enqueue(api.getMyReviews(), callback);
    }

    @Override
    public void createReview(@NonNull ReviewRequest request, @NonNull ApiCallback<ReviewResponse> callback) {
        apiCalls.enqueue(api.createReview(request), callback);
    }
}
