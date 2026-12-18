package com.shayanalejandra.nouri.data.restaurant;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;

import java.util.List;

/**
 * A restaurant's branches (its pickup locations), as clients see them. Same place as the backend's
 * BranchController (controller/restaurant). Managing branches comes with the restaurant bundle.
 */
public interface BranchRepository {

    /** GET /api/branches/restaurant/{id}: an approved restaurant's branches, without the CLOSED ones. */
    void getRestaurantBranches(@NonNull String restaurantId,
                               @NonNull ApiCallback<List<BranchResponse>> callback);

    /** GET /api/branches/{id}: one branch (e.g. to name the cart's branch). */
    void getBranch(@NonNull String branchId, @NonNull ApiCallback<BranchResponse> callback);
}
