package com.shayanalejandra.nouri.data.restaurant;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.RestaurantApi;
import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;

import java.util.List;

/** BranchRepository backed by our Spring Boot API. Same shape as ApiRestaurantRepository. */
public class ApiBranchRepository implements BranchRepository {

    private final RestaurantApi api;
    private final ApiCalls apiCalls;

    public ApiBranchRepository(@NonNull RestaurantApi api, @NonNull ApiCalls apiCalls) {
        this.api = api;
        this.apiCalls = apiCalls;
    }

    @Override
    public void getRestaurantBranches(@NonNull String restaurantId,
                                      @NonNull ApiCallback<List<BranchResponse>> callback) {
        apiCalls.enqueue(api.getRestaurantBranches(restaurantId), callback);
    }

    @Override
    public void getBranch(@NonNull String branchId, @NonNull ApiCallback<BranchResponse> callback) {
        apiCalls.enqueue(api.getBranch(branchId), callback);
    }
}
