package com.shayanalejandra.nouri.ui.client.branch;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

/**
 * One food row, ready to draw: on the branch page (with Add) and on the Home tab (with where it's
 * picked up, tap to open the branch). Built by the ViewModels from a PostingResponse.
 */
public final class PostingListItem {

    /** The posting's id: adding to the cart uses this. */
    @NonNull public final String id;
    /** The branch selling it: the Home tab opens this branch's page on tap. */
    @NonNull public final String branchId;
    @NonNull public final String foodName;
    @Nullable public final String description;
    /** The food's picture (on Home: the restaurant's logo if the food has none); null for none. */
    @Nullable public final String imageUrl;
    /** Where it's picked up (copied onto the posting by the server). */
    @Nullable public final String restaurantName;
    @Nullable public final String branchName;
    /** The restaurant's logo, for the branch page's header when opened from Home. */
    @Nullable public final String logoUrl;
    /** Cents. */
    public final long price;
    /** Cents; shown crossed out when it's higher than price. */
    public final long originalPrice;
    /** How many are left. */
    public final int left;
    /** ISO-8601 time: pickup ends (the posting can't be bought after it). */
    @Nullable public final String pickupEnd;
    /** How many of it are in the client's cart (0 = none). Only used on the branch page. */
    public final int inCart;

    public PostingListItem(@NonNull String id, @NonNull String branchId, @NonNull String foodName,
                           @Nullable String description, @Nullable String imageUrl,
                           @Nullable String restaurantName, @Nullable String branchName,
                           @Nullable String logoUrl, long price, long originalPrice, int left,
                           @Nullable String pickupEnd, int inCart) {
        this.id = id;
        this.branchId = branchId;
        this.foodName = foodName;
        this.description = description;
        this.imageUrl = imageUrl;
        this.restaurantName = restaurantName;
        this.branchName = branchName;
        this.logoUrl = logoUrl;
        this.price = price;
        this.originalPrice = originalPrice;
        this.left = left;
        this.pickupEnd = pickupEnd;
        this.inCart = inCart;
    }

    /** Same content: the row doesn't need redrawing (used by PostingAdapter's DiffUtil). */
    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof PostingListItem)) return false;
        PostingListItem other = (PostingListItem) o;
        return id.equals(other.id) && branchId.equals(other.branchId)
                && foodName.equals(other.foodName)
                && Objects.equals(description, other.description)
                && Objects.equals(imageUrl, other.imageUrl)
                && Objects.equals(restaurantName, other.restaurantName)
                && Objects.equals(branchName, other.branchName)
                && Objects.equals(logoUrl, other.logoUrl)
                && price == other.price && originalPrice == other.originalPrice
                && left == other.left && Objects.equals(pickupEnd, other.pickupEnd)
                && inCart == other.inCart;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, branchId, foodName, description, imageUrl, restaurantName,
                branchName, logoUrl, price, originalPrice, left, pickupEnd, inCart);
    }
}
