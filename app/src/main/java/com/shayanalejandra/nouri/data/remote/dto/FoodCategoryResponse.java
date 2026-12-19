package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.Nullable;

/** A food category made by an admin (e.g. "Sandwiches"), as GET /api/food-categories returns it. */
public final class FoodCategoryResponse {

    private String id;
    private String name;

    @Nullable public String getId() { return id; }
    @Nullable public String getName() { return name; }
}
