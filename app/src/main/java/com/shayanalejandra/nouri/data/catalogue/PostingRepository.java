package com.shayanalejandra.nouri.data.catalogue;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.dto.PostingRequest;
import com.shayanalejandra.nouri.data.remote.dto.PostingResponse;

import java.util.List;

/**
 * Postings: food a branch puts on sale. Same place as the backend's PostingController
 * (controller/catalogue). Clients browse them; the signed-in restaurant manages its own.
 * A posting starts as a DRAFT, and can't be edited anymore once it's published.
 */
public interface PostingRepository {

    /** GET /api/postings/branch/{branchId}: the branch's ACTIVE postings. */
    void getBranchPostings(@NonNull String branchId,
                           @NonNull ApiCallback<List<PostingResponse>> callback);

    /** GET /api/postings/active: every ACTIVE, unexpired posting from every branch (client Home). */
    void getActivePostings(@NonNull ApiCallback<List<PostingResponse>> callback);

    /** GET /api/postings: the signed-in restaurant's postings, at every branch and in every status. */
    void getMyPostings(@NonNull ApiCallback<List<PostingResponse>> callback);

    /** POST /api/postings: saves a DRAFT. */
    void createPosting(@NonNull PostingRequest request, @NonNull ApiCallback<PostingResponse> callback);

    /** PUT /api/postings/{id}: replaces a DRAFT. */
    void updatePosting(@NonNull String postingId, @NonNull PostingRequest request,
                       @NonNull ApiCallback<PostingResponse> callback);

    /** PATCH /api/postings/{id}/publish: puts a DRAFT on sale. The server's message says why when it refuses. */
    void publishPosting(@NonNull String postingId, @NonNull ApiCallback<PostingResponse> callback);

    /** PATCH /api/postings/{id}/cancel: takes it off sale for good, or discards a DRAFT. */
    void cancelPosting(@NonNull String postingId, @NonNull ApiCallback<PostingResponse> callback);
}
