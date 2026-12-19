package com.shayanalejandra.nouri.data.restaurant;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.RestaurantApi;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantRequest;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantResponse;

import java.util.List;

/** RestaurantRepository backed by our Spring Boot API. Same shape as ApiUserRepository. */
public class ApiRestaurantRepository implements RestaurantRepository {

    private final RestaurantApi api;
    private final ApiCalls apiCalls;

    public ApiRestaurantRepository(@NonNull RestaurantApi api, @NonNull ApiCalls apiCalls) {
        this.api = api;
        this.apiCalls = apiCalls;
    }

    @Override
    public void createProfile(@NonNull RestaurantRequest request,
                              @NonNull ApiCallback<RestaurantResponse> callback) {
        apiCalls.enqueue(api.createMyRestaurant(request), callback);
    }

    @Override
    public void getProfile(@NonNull ApiCallback<RestaurantResponse> callback) {
        apiCalls.enqueue(api.getMyRestaurant(), callback);
    }

    @Override
    public void updateProfile(@NonNull RestaurantRequest request, @NonNull ApiCallback<RestaurantResponse> callback) {
        apiCalls.enqueue(api.updateMyRestaurant(request), callback);
    }

    @Override
    public void getApprovedRestaurants(@NonNull ApiCallback<List<RestaurantResponse>> callback) {
        apiCalls.enqueue(api.getApprovedRestaurants(), callback);
    }

    @Override
    public void getCategories(@NonNull ApiCallback<List<RestaurantCategoryResponse>> callback) {
        apiCalls.enqueue(api.getRestaurantCategories(), callback);
    }
}
