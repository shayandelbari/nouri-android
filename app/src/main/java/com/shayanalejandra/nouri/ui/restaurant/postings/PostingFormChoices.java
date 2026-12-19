package com.shayanalejandra.nouri.ui.restaurant.postings;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.data.remote.dto.FoodCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.FoodItemResponse;
import com.shayanalejandra.nouri.data.remote.dto.FoodTagResponse;

import java.util.ArrayList;
import java.util.List;

/** What the posting form offers, loaded from the server before it's shown. Immutable. */
public final class PostingFormChoices {

    /** Where the food is posted. */
    @NonNull public final BranchResponse branch;
    /** The restaurant's menu, without the archived items, by name. */
    @NonNull public final List<FoodItemResponse> foodItems;
    @NonNull public final List<FoodCategoryResponse> categories;
    @NonNull public final List<FoodTagResponse> tags;
    /** False until an admin approves the restaurant: it can only save drafts. */
    public final boolean canPublish;

    PostingFormChoices(@NonNull BranchResponse branch, @NonNull List<FoodItemResponse> foodItems,
                       @NonNull List<FoodCategoryResponse> categories, @NonNull List<FoodTagResponse> tags,
                       boolean canPublish) {
        this.branch = branch;
        this.foodItems = foodItems;
        this.categories = categories;
        this.tags = tags;
        this.canPublish = canPublish;
    }

    /** The same choices with a food that was just added to the menu. */
    @NonNull
    PostingFormChoices withNewFood(@NonNull FoodItemResponse food) {
        List<FoodItemResponse> items = new ArrayList<>(foodItems.size() + 1);
        items.add(food);
        items.addAll(foodItems);
        return new PostingFormChoices(branch, items, categories, tags, canPublish);
    }

    /** The food with this id, or null. */
    @Nullable
    FoodItemResponse food(@Nullable String foodId) {
        for (FoodItemResponse food : foodItems) {
            if (food.getId() != null && food.getId().equals(foodId)) return food;
        }
        return null;
    }
}
