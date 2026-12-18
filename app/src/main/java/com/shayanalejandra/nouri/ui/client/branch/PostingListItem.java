package com.shayanalejandra.nouri.ui.client.branch;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Objects;

/**
 * One food row, ready to draw: on the branch page (with Add) and on the Home tab (with where it's
 * picked up and when that place closes, tap to open the branch). Built by the ViewModels from a PostingResponse.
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
    /**
     * ISO-8601 time: pickup ends (the posting can't be bought after it). Not shown on the rows: the
     * client sees it on the order once paid ("Pick it up by", Orders tab).
     */
    @Nullable public final String pickupEnd;
    /** How many of it are in the client's cart (0 = none). Only used on the branch page. */
    public final int inCart;
    /**
     * The branch's hours today ("Closes at 9:00 PM" / "Closed today"). Only used on the Home tab;
     * null until the branch is loaded, or when it has no hours set.
     */
    @Nullable public final BranchHours.Today hoursToday;

    public PostingListItem(@NonNull String id, @NonNull String branchId, @NonNull String foodName,
                           @Nullable String description, @Nullable String imageUrl,
                           @Nullable String restaurantName, @Nullable String branchName,
                           @Nullable String logoUrl, long price, long originalPrice, int left,
                           @Nullable String pickupEnd, int inCart,
                           @Nullable BranchHours.Today hoursToday) {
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
        this.hoursToday = hoursToday;
    }

    /** The same row with its branch's hours for today, once the Home tab has loaded them. */
    @NonNull
    public PostingListItem withHoursToday(@Nullable BranchHours.Today hoursToday) {
        return new PostingListItem(id, branchId, foodName, description, imageUrl, restaurantName,
                branchName, logoUrl, price, originalPrice, left, pickupEnd, inCart, hoursToday);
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
                && inCart == other.inCart
                && Objects.equals(hoursToday, other.hoursToday);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, branchId, foodName, description, imageUrl, restaurantName,
                branchName, logoUrl, price, originalPrice, left, pickupEnd, inCart, hoursToday);
    }
}
