package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.shared.Image;

/**
 * A food on the restaurant's menu, as GET /api/food-items returns it. It's described once and can be
 * posted many times. Only the fields the app uses; Gson skips the others.
 */
public final class FoodItemResponse {

    private String id;
    private String name;
    /** Cents. A posting's price must be lower. */
    private long regularPrice;
    /** Hidden from new postings. */
    private boolean archived;
    /** Null only for old items. */
    private Image image;

    @Nullable public String getId() { return id; }
    @Nullable public String getName() { return name; }
    public long getRegularPrice() { return regularPrice; }
    public boolean isArchived() { return archived; }
    @Nullable public Image getImage() { return image; }
}
