package com.shayanalejandra.nouri.ui.restaurant.postings;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

/**
 * The error under each field of the posting form, or null for a field that's fine. Filled in once by
 * RestaurantPostingFormViewModel when it checks the form, and not changed after that.
 */
public final class PostingFormErrors {

    // The food: choosing one, or describing a new one
    @Nullable @StringRes Integer food;
    @Nullable @StringRes Integer name;
    @Nullable @StringRes Integer photo;
    @Nullable @StringRes Integer category;
    @Nullable @StringRes Integer regularPrice;

    // This posting
    @Nullable @StringRes Integer price;
    @Nullable @StringRes Integer quantity;
    @Nullable @StringRes Integer maxPerOrder;
    @Nullable @StringRes Integer expiry;

    boolean any() {
        return food != null || name != null || photo != null || category != null || regularPrice != null
                || price != null || quantity != null || maxPerOrder != null || expiry != null;
    }
}
