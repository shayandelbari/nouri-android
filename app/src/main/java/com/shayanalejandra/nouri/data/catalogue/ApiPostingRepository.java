package com.shayanalejandra.nouri.data.catalogue;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.CatalogueApi;
import com.shayanalejandra.nouri.data.remote.dto.PostingResponse;

import java.util.List;

/** PostingRepository backed by our Spring Boot API. Same shape as ApiRestaurantRepository. */
public class ApiPostingRepository implements PostingRepository {

    private final CatalogueApi api;
    private final ApiCalls apiCalls;

    public ApiPostingRepository(@NonNull CatalogueApi api, @NonNull ApiCalls apiCalls) {
        this.api = api;
        this.apiCalls = apiCalls;
    }

    @Override
    public void getBranchPostings(@NonNull String branchId,
                                  @NonNull ApiCallback<List<PostingResponse>> callback) {
        apiCalls.enqueue(api.getBranchPostings(branchId), callback);
    }

    @Override
    public void getActivePostings(@NonNull ApiCallback<List<PostingResponse>> callback) {
        apiCalls.enqueue(api.getActivePostings(), callback);
    }
}
