package com.shayanalejandra.nouri.data.catalogue;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.dto.PostingResponse;

import java.util.List;

/**
 * Postings: food a branch puts on sale. Same place as the backend's PostingController
 * (controller/catalogue). Only the client side for now; creating and publishing postings
 * comes with the restaurant bundle.
 */
public interface PostingRepository {

    /** GET /api/postings/branch/{branchId}: the branch's ACTIVE postings. */
    void getBranchPostings(@NonNull String branchId,
                           @NonNull ApiCallback<List<PostingResponse>> callback);

    /** GET /api/postings/active: every ACTIVE, unexpired posting from every branch (client Home). */
    void getActivePostings(@NonNull ApiCallback<List<PostingResponse>> callback);
}
