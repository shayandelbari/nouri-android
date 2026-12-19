package com.shayanalejandra.nouri.data.restaurant;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.dto.BranchRequest;
import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;

import java.util.List;

/**
 * A restaurant's branches (its pickup locations). Same place as the backend's BranchController
 * (controller/restaurant). Clients browse them; the signed-in restaurant manages its own. They're never
 * deleted, since postings and orders point at them: they're CLOSED instead.
 */
public interface BranchRepository {

    /** GET /api/branches/restaurant/{id}: an approved restaurant's branches, without the CLOSED ones. */
    void getRestaurantBranches(@NonNull String restaurantId,
                               @NonNull ApiCallback<List<BranchResponse>> callback);

    /** GET /api/branches/{id}: one branch (e.g. to name the cart's branch). */
    void getBranch(@NonNull String branchId, @NonNull ApiCallback<BranchResponse> callback);

    /** GET /api/branches/me: the signed-in restaurant's branches, in every status. */
    void getMyBranches(@NonNull ApiCallback<List<BranchResponse>> callback);

    /** POST /api/branches. BAD_REQUEST: the address isn't found or isn't in Montreal; the server's message says which. */
    void createBranch(@NonNull BranchRequest request, @NonNull ApiCallback<BranchResponse> callback);

    /** PUT /api/branches/{id}: replaces everything. BAD_REQUEST like createBranch. */
    void updateBranch(@NonNull String branchId, @NonNull BranchRequest request,
                      @NonNull ApiCallback<BranchResponse> callback);

    /**
     * PATCH /api/branches/{id}/open, /pause or /close. CONFLICT when pausing or closing a branch that
     * still has draft or active postings.
     */
    void setStatus(@NonNull String branchId, @NonNull BranchStatus status,
                   @NonNull ApiCallback<BranchResponse> callback);
}
