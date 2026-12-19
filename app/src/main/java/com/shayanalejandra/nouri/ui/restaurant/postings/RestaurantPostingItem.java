package com.shayanalejandra.nouri.ui.restaurant.postings;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.catalogue.PostingStatus;
import com.shayanalejandra.nouri.data.remote.dto.FoodItemResponse;
import com.shayanalejandra.nouri.data.remote.dto.PostingResponse;
import com.shayanalejandra.nouri.data.shared.Image;

import java.util.Objects;

/** One row of the Postings tab, ready to draw. Built with {@link #from}. */
public final class RestaurantPostingItem {

    @NonNull public final String id;
    /** Needed to open a draft's form. */
    @NonNull public final String branchId;
    @Nullable public final String branchName;
    public final boolean draft;
    @Nullable public final String foodName;
    @Nullable public final String imageUrl;
    /** Cents. */
    public final long price;
    public final long regularPrice;
    public final int left;
    /** ISO-8601 time. */
    @Nullable public final String expiryDate;

    private RestaurantPostingItem(@NonNull PostingResponse posting, @NonNull String id, @NonNull String branchId,
                                  @Nullable String branchName, @Nullable String foodName, @Nullable Image image) {
        this.id = id;
        this.branchId = branchId;
        this.branchName = branchName;
        this.draft = posting.getStatus() == PostingStatus.DRAFT;
        this.foodName = foodName;
        this.imageUrl = image == null ? null : image.getUrl();
        this.price = posting.getPrice();
        this.regularPrice = posting.getOriginalPrice();
        this.left = posting.getInventory();
        this.expiryDate = posting.getExpiryDate();
    }

    /**
     * Null without its ids: there's nothing to show.
     * @param food the posting's food. A draft has no copy of the name and photo yet, so they come from here.
     */
    @Nullable
    static RestaurantPostingItem from(@NonNull PostingResponse posting, @Nullable FoodItemResponse food,
                                      @Nullable String branchName) {
        if (posting.getId() == null || posting.getBranchId() == null) return null;
        String name = posting.getFoodName();
        Image image = posting.getImage();
        if (food != null && name == null) name = food.getName();
        if (food != null && image == null) image = food.getImage();
        return new RestaurantPostingItem(posting, posting.getId(), posting.getBranchId(), branchName, name, image);
    }

    /** 40 for 40% off. */
    int percentOff() {
        return (int) (100 - price * 100 / Math.max(regularPrice, 1));
    }

    /** Same content: the row doesn't need redrawing (used by RestaurantPostingAdapter's DiffUtil). */
    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof RestaurantPostingItem)) return false;
        RestaurantPostingItem other = (RestaurantPostingItem) o;
        return id.equals(other.id) && branchId.equals(other.branchId) && draft == other.draft
                && price == other.price && regularPrice == other.regularPrice && left == other.left
                && Objects.equals(branchName, other.branchName) && Objects.equals(foodName, other.foodName)
                && Objects.equals(imageUrl, other.imageUrl) && Objects.equals(expiryDate, other.expiryDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, branchId, branchName, draft, foodName, imageUrl, price, regularPrice, left, expiryDate);
    }
}
