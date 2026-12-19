package com.shayanalejandra.nouri.ui.restaurant.postings;

import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.remote.dto.FoodCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.PostingResponse;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.time.LocalDateTime;

/** Everything the posting form needs to draw itself. Immutable, like LoginUiState. */
public final class RestaurantPostingFormUiState {

    /** The foodId that means "a new food, described in this form". Same idea as on the web. */
    public static final String NEW_FOOD = "new";

    /** Loading or saving: show the progress bar and disable the buttons. */
    public final boolean loading;

    /** The choices couldn't be loaded: show "Try again". */
    public final boolean loadFailed;

    /** What the form offers, or null until it loaded: the form is hidden. */
    @Nullable public final PostingFormChoices choices;

    /** The chosen food's id, {@link #NEW_FOOD} to describe a new one, or null until one is chosen. */
    @Nullable public final String foodId;

    /** The new food's photo (a content:// Uri from the photo picker), or null. */
    @Nullable public final Uri photo;

    /** The new food's category, or null until one is picked. */
    @Nullable public final FoodCategoryResponse category;

    /** When the posting ends, in Montreal time. Null only until the choices loaded. */
    @Nullable public final LocalDateTime expiry;

    /** The errors under the fields. */
    @NonNull public final PostingFormErrors errors;

    /** The draft being edited, to fill the text fields with once. See ClientProfileUiState.prefill. */
    @Nullable public final PostingResponse prefill;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    /** Saved, or nothing to edit: the screen goes back. Handled once. */
    public final boolean saved;

    private RestaurantPostingFormUiState(boolean loading, boolean loadFailed,
                                         @Nullable PostingFormChoices choices, @Nullable String foodId,
                                         @Nullable Uri photo, @Nullable FoodCategoryResponse category,
                                         @Nullable LocalDateTime expiry, @NonNull PostingFormErrors errors,
                                         @Nullable PostingResponse prefill, @Nullable UiMessage message,
                                         boolean saved) {
        this.loading = loading;
        this.loadFailed = loadFailed;
        this.choices = choices;
        this.foodId = foodId;
        this.photo = photo;
        this.category = category;
        this.expiry = expiry;
        this.errors = errors;
        this.prefill = prefill;
        this.message = message;
        this.saved = saved;
    }

    static RestaurantPostingFormUiState idle() {
        return new RestaurantPostingFormUiState(false, false, null, null, null, null, null,
                new PostingFormErrors(), null, null, false);
    }

    RestaurantPostingFormUiState withLoading(boolean loading) {
        return new RestaurantPostingFormUiState(loading, loadFailed, choices, foodId, photo, category, expiry,
                errors, prefill, message, saved);
    }

    RestaurantPostingFormUiState withLoadFailed(boolean loadFailed) {
        return new RestaurantPostingFormUiState(loading, loadFailed, choices, foodId, photo, category, expiry,
                errors, prefill, message, saved);
    }

    RestaurantPostingFormUiState withChoices(@Nullable PostingFormChoices choices) {
        return new RestaurantPostingFormUiState(loading, loadFailed, choices, foodId, photo, category, expiry,
                errors, prefill, message, saved);
    }

    RestaurantPostingFormUiState withFoodId(@Nullable String foodId) {
        return new RestaurantPostingFormUiState(loading, loadFailed, choices, foodId, photo, category, expiry,
                errors, prefill, message, saved);
    }

    RestaurantPostingFormUiState withPhoto(@Nullable Uri photo) {
        return new RestaurantPostingFormUiState(loading, loadFailed, choices, foodId, photo, category, expiry,
                errors, prefill, message, saved);
    }

    RestaurantPostingFormUiState withCategory(@Nullable FoodCategoryResponse category) {
        return new RestaurantPostingFormUiState(loading, loadFailed, choices, foodId, photo, category, expiry,
                errors, prefill, message, saved);
    }

    RestaurantPostingFormUiState withExpiry(@Nullable LocalDateTime expiry) {
        return new RestaurantPostingFormUiState(loading, loadFailed, choices, foodId, photo, category, expiry,
                errors, prefill, message, saved);
    }

    RestaurantPostingFormUiState withErrors(@NonNull PostingFormErrors errors) {
        return new RestaurantPostingFormUiState(loading, loadFailed, choices, foodId, photo, category, expiry,
                errors, prefill, message, saved);
    }

    RestaurantPostingFormUiState withPrefill(@Nullable PostingResponse prefill) {
        return new RestaurantPostingFormUiState(loading, loadFailed, choices, foodId, photo, category, expiry,
                errors, prefill, message, saved);
    }

    RestaurantPostingFormUiState withMessage(@Nullable UiMessage message) {
        return new RestaurantPostingFormUiState(loading, loadFailed, choices, foodId, photo, category, expiry,
                errors, prefill, message, saved);
    }

    RestaurantPostingFormUiState withSaved(boolean saved) {
        return new RestaurantPostingFormUiState(loading, loadFailed, choices, foodId, photo, category, expiry,
                errors, prefill, message, saved);
    }
}
