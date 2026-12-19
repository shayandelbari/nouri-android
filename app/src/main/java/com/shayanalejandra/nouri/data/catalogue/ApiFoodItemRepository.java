package com.shayanalejandra.nouri.data.catalogue;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.CatalogueApi;
import com.shayanalejandra.nouri.data.remote.dto.FoodCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.FoodItemRequest;
import com.shayanalejandra.nouri.data.remote.dto.FoodItemResponse;
import com.shayanalejandra.nouri.data.remote.dto.FoodTagResponse;

import java.util.List;

/** FoodItemRepository backed by our Spring Boot API. Same shape as ApiPostingRepository. */
public class ApiFoodItemRepository implements FoodItemRepository {

    private final CatalogueApi api;
    private final ApiCalls apiCalls;

    public ApiFoodItemRepository(@NonNull CatalogueApi api, @NonNull ApiCalls apiCalls) {
        this.api = api;
        this.apiCalls = apiCalls;
    }

    @Override
    public void getMyFoodItems(@NonNull ApiCallback<List<FoodItemResponse>> callback) {
        apiCalls.enqueue(api.getMyFoodItems(), callback);
    }

    @Override
    public void createFoodItem(@NonNull FoodItemRequest request, @NonNull ApiCallback<FoodItemResponse> callback) {
        apiCalls.enqueue(api.createFoodItem(request), callback);
    }

    @Override
    public void getCategories(@NonNull ApiCallback<List<FoodCategoryResponse>> callback) {
        apiCalls.enqueue(api.getFoodCategories(), callback);
    }

    @Override
    public void getTags(@NonNull ApiCallback<List<FoodTagResponse>> callback) {
        apiCalls.enqueue(api.getFoodTags(), callback);
    }
}
