package com.shayanalejandra.nouri.data.restaurant;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.RestaurantApi;
import com.shayanalejandra.nouri.data.remote.dto.BranchRequest;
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

    @Override
    public void getMyBranches(@NonNull ApiCallback<List<BranchResponse>> callback) {
        apiCalls.enqueue(api.getMyBranches(), callback);
    }

    @Override
    public void createBranch(@NonNull BranchRequest request, @NonNull ApiCallback<BranchResponse> callback) {
        apiCalls.enqueue(api.createBranch(request), callback);
    }

    @Override
    public void updateBranch(@NonNull String branchId, @NonNull BranchRequest request,
                             @NonNull ApiCallback<BranchResponse> callback) {
        apiCalls.enqueue(api.updateBranch(branchId, request), callback);
    }

    @Override
    public void setStatus(@NonNull String branchId, @NonNull BranchStatus status,
                          @NonNull ApiCallback<BranchResponse> callback) {
        switch (status) {
            case OPEN:
                apiCalls.enqueue(api.openBranch(branchId), callback);
                break;
            case TEMPORARILY_CLOSED:
                apiCalls.enqueue(api.pauseBranch(branchId), callback);
                break;
            case CLOSED:
                apiCalls.enqueue(api.closeBranch(branchId), callback);
                break;
        }
    }
}
