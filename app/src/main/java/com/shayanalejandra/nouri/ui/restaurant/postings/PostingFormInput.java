package com.shayanalejandra.nouri.ui.restaurant.postings;

import androidx.annotation.NonNull;

/** What's typed in the posting form's text fields, as is ("" when empty). */
public final class PostingFormInput {

    // The new food's; not used when an existing food is chosen
    @NonNull final String name;
    @NonNull final String description;
    @NonNull final String regularPrice;

    @NonNull final String price;
    @NonNull final String quantity;
    @NonNull final String maxPerOrder;

    PostingFormInput(@NonNull String name, @NonNull String description, @NonNull String regularPrice,
                     @NonNull String price, @NonNull String quantity, @NonNull String maxPerOrder) {
        this.name = name;
        this.description = description;
        this.regularPrice = regularPrice;
        this.price = price;
        this.quantity = quantity;
        this.maxPerOrder = maxPerOrder;
    }
}
