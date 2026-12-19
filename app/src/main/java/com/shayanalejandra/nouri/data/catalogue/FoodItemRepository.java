package com.shayanalejandra.nouri.data.catalogue;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.dto.FoodCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.FoodItemRequest;
import com.shayanalejandra.nouri.data.remote.dto.FoodItemResponse;
import com.shayanalejandra.nouri.data.remote.dto.FoodTagResponse;

import java.util.List;

/**
 * The signed-in restaurant's menu: foods described once, then posted as often as needed. Plus the
 * admin's categories and tags that describe them. Same place as the backend's FoodItemController.
 */
public interface FoodItemRepository {

    /** GET /api/food-items: the whole menu, archived items included. */
    void getMyFoodItems(@NonNull ApiCallback<List<FoodItemResponse>> callback);

    /** POST /api/food-items. Its photo is uploaded first (ImageRepository). */
    void createFoodItem(@NonNull FoodItemRequest request, @NonNull ApiCallback<FoodItemResponse> callback);

    /** GET /api/food-categories: the active ones. */
    void getCategories(@NonNull ApiCallback<List<FoodCategoryResponse>> callback);

    /** GET /api/food-tags: the active ones. */
    void getTags(@NonNull ApiCallback<List<FoodTagResponse>> callback);
}
