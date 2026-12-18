package com.shayanalejandra.nouri.data.client;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.ApiService;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.dto.FavoriteResponse;

import java.util.List;

/** FavoriteRepository backed by our Spring Boot API. Same shape as ApiClientRepository. */
public class ApiFavoriteRepository implements FavoriteRepository {

    private final ApiService api;
    private final ApiCalls apiCalls;

    public ApiFavoriteRepository(@NonNull ApiService api, @NonNull ApiCalls apiCalls) {
        this.api = api;
        this.apiCalls = apiCalls;
    }

    @Override
    public void getFavorites(@NonNull ApiCallback<List<FavoriteResponse>> callback) {
        apiCalls.enqueue(api.getFavorites(), callback);
    }

    @Override
    public void addFavorite(@NonNull String branchId, @NonNull ApiCallback<FavoriteResponse> callback) {
        apiCalls.enqueue(api.addFavorite(branchId), callback);
    }

    @Override
    public void removeFavorite(@NonNull String branchId, @NonNull ApiCallback<NoContent> callback) {
        apiCalls.enqueueNoContent(api.removeFavorite(branchId), callback);
    }
}
