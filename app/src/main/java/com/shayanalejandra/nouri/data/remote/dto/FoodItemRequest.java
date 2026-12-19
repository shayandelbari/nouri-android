package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.shared.Allergen;

import java.util.List;

/** Body of POST /api/food-items. Matches the backend's FoodItemRequest. */
public final class FoodItemRequest {

    private final String name;
    private final String description;
    /** Cents. */
    private final long regularPrice;
    private final String categoryId;
    private final List<String> tagIds;
    /** The path from POST /api/images. */
    private final String imagePath;
    private final List<Allergen> allergens;
    private final List<Allergen> mayContain;

    public FoodItemRequest(@NonNull String name, @Nullable String description, long regularPrice,
                           @NonNull String categoryId, @NonNull List<String> tagIds, @NonNull String imagePath,
                           @NonNull List<Allergen> allergens, @NonNull List<Allergen> mayContain) {
        this.name = name;
        this.description = description;
        this.regularPrice = regularPrice;
        this.categoryId = categoryId;
        this.tagIds = tagIds;
        this.imagePath = imagePath;
        this.allergens = allergens;
        this.mayContain = mayContain;
    }

    @NonNull public String getName() { return name; }
    @Nullable public String getDescription() { return description; }
    public long getRegularPrice() { return regularPrice; }
    @NonNull public String getCategoryId() { return categoryId; }
    @NonNull public List<String> getTagIds() { return tagIds; }
    @NonNull public String getImagePath() { return imagePath; }
    @NonNull public List<Allergen> getAllergens() { return allergens; }
    @NonNull public List<Allergen> getMayContain() { return mayContain; }
}
