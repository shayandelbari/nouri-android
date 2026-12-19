package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.Nullable;

/** A food tag made by an admin (e.g. "Vegetarian"), as GET /api/food-tags returns it. */
public final class FoodTagResponse {

    private String id;
    private String name;

    @Nullable public String getId() { return id; }
    @Nullable public String getName() { return name; }
}
