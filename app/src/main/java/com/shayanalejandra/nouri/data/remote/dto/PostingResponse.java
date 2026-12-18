package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.catalogue.PostingStatus;
import com.shayanalejandra.nouri.data.shared.Allergen;
import com.shayanalejandra.nouri.data.shared.Image;

import java.util.Collections;
import java.util.List;

/**
 * Food a branch has on sale, as GET /api/postings/branch/{branchId} returns it. Field names must
 * match the backend's PostingResponse JSON. The food, restaurant and branch fields are copies made
 * when the restaurant published it. Fields the app doesn't use yet (categoryId, tagIds, location)
 * are left out; Gson skips them.
 */
public final class PostingResponse {

    private String id;
    private String foodItemId;
    private String branchId;
    private String restaurantId;

    /** Cents. The usual price, shown crossed out next to price. */
    private long originalPrice;
    /** Cents, per unit. */
    private long price;
    /** How many are left. */
    private int inventory;
    /** Most units in one order; null = no limit. */
    private Integer maxPerOrder;

    private PostingStatus status;
    /** ISO-8601 time the restaurant published it (put it on sale). */
    private String publishedAt;
    /** ISO-8601 time: end of the pickup window. The posting can't be bought after it. */
    private String expiryDate;

    private String foodName;
    private String foodDescription;
    private String restaurantName;
    private String branchName;
    private List<Allergen> allergens;
    private List<Allergen> mayContain;
    /** Null when the food has no picture. */
    private Image image;

    @Nullable public String getId() { return id; }
    @Nullable public String getFoodItemId() { return foodItemId; }
    @Nullable public String getBranchId() { return branchId; }
    @Nullable public String getRestaurantId() { return restaurantId; }
    public long getOriginalPrice() { return originalPrice; }
    public long getPrice() { return price; }
    public int getInventory() { return inventory; }
    @Nullable public Integer getMaxPerOrder() { return maxPerOrder; }
    @Nullable public PostingStatus getStatus() { return status; }
    @Nullable public String getPublishedAt() { return publishedAt; }
    @Nullable public String getExpiryDate() { return expiryDate; }
    @Nullable public String getFoodName() { return foodName; }
    @Nullable public String getFoodDescription() { return foodDescription; }
    @Nullable public String getRestaurantName() { return restaurantName; }
    @Nullable public String getBranchName() { return branchName; }
    @Nullable public Image getImage() { return image; }

    /** Never null. An allergen this app version doesn't know arrives as null. */
    @NonNull
    public List<Allergen> getAllergens() {
        return allergens == null ? Collections.emptyList() : allergens;
    }

    /** Traces ("may contain"). Never null. */
    @NonNull
    public List<Allergen> getMayContain() {
        return mayContain == null ? Collections.emptyList() : mayContain;
    }
}
