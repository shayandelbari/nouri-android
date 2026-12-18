package com.shayanalejandra.nouri.data.feedback;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.dto.ReviewRequest;
import com.shayanalejandra.nouri.data.remote.dto.ReviewResponse;

import java.util.List;

/**
 * Reviews of orders the client picked up. Same place as the backend's ReviewController
 * (controller/feedback). Only the client side here.
 */
public interface ReviewRepository {

    /** GET /api/reviews/me: the client's own reviews, to know which orders were already reviewed. */
    void getMyReviews(@NonNull ApiCallback<List<ReviewResponse>> callback);

    /**
     * POST /api/reviews. CONFLICT if the order wasn't picked up or was already reviewed;
     * FORBIDDEN if it isn't the client's.
     */
    void createReview(@NonNull ReviewRequest request, @NonNull ApiCallback<ReviewResponse> callback);
}
