package com.shayanalejandra.nouri.ui.restaurant.profile;

import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.shayanalejandra.nouri.data.remote.dto.RestaurantCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantResponse;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.Collections;
import java.util.List;

/**
 * Everything the restaurant profile form needs to draw itself, at one moment in time.
 * Immutable, like ClientProfileUiState: every change creates a new RestaurantProfileUiState
 * through one of the with...() methods.
 */
public final class RestaurantProfileUiState {

    /** Editing: the profile as it's saved, or null until it loaded. Always null during onboarding. */
    @Nullable public final RestaurantResponse profile;

    /** The profile just loaded: fill the text fields with it, once. See ClientProfileUiState.prefill. */
    public final boolean prefill;

    /** Loading the categories or saving: show the progress bar and disable the buttons. */
    public final boolean loading;

    /** The admin's categories to pick from (GET /api/restaurant-categories), in the server's order. */
    @NonNull public final List<RestaurantCategoryResponse> categories;

    /** The picked category, or null until one is picked. */
    @Nullable public final RestaurantCategoryResponse category;

    /** The picked logo (a content:// Uri from the photo picker), to preview. Null until one is picked: when editing, the saved logo stays. */
    @Nullable public final Uri logo;

    /** Errors under the name, the logo and the category, or null for none. */
    @Nullable @StringRes public final Integer nameError;
    @Nullable @StringRes public final Integer logoError;
    @Nullable @StringRes public final Integer categoryError;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    /** The profile was sent: the screen moves on (to the restaurant home, or back). Handled once. */
    public final boolean saved;

    private RestaurantProfileUiState(@Nullable RestaurantResponse profile, boolean prefill, boolean loading,
                                     @NonNull List<RestaurantCategoryResponse> categories,
                                     @Nullable RestaurantCategoryResponse category,
                                     @Nullable Uri logo, @Nullable Integer nameError,
                                     @Nullable Integer logoError, @Nullable Integer categoryError,
                                     @Nullable UiMessage message, boolean saved) {
        this.profile = profile;
        this.prefill = prefill;
        this.loading = loading;
        this.categories = categories;
        this.category = category;
        this.logo = logo;
        this.nameError = nameError;
        this.logoError = logoError;
        this.categoryError = categoryError;
        this.message = message;
        this.saved = saved;
    }

    static RestaurantProfileUiState idle() {
        return new RestaurantProfileUiState(null, false, false, Collections.emptyList(), null, null,
                null, null, null, null, false);
    }

    /** The saved profile loaded: the form is filled with it. */
    RestaurantProfileUiState withProfile(@NonNull RestaurantResponse profile) {
        return new RestaurantProfileUiState(profile, true, loading, categories, category, logo,
                nameError, logoError, categoryError, message, saved);
    }

    /** The screen filled its fields. */
    RestaurantProfileUiState withPrefilled() {
        return new RestaurantProfileUiState(profile, false, loading, categories, category, logo,
                nameError, logoError, categoryError, message, saved);
    }

    RestaurantProfileUiState withLoading(boolean loading) {
        return new RestaurantProfileUiState(profile, prefill, loading, categories, category, logo,
                nameError, logoError, categoryError, message, saved);
    }

    RestaurantProfileUiState withCategories(@NonNull List<RestaurantCategoryResponse> categories) {
        return new RestaurantProfileUiState(profile, prefill, loading, categories, category, logo,
                nameError, logoError, categoryError, message, saved);
    }

    /** A new logo was picked: its error goes away. */
    RestaurantProfileUiState withLogo(@NonNull Uri logo) {
        return new RestaurantProfileUiState(profile, prefill, loading, categories, category, logo,
                nameError, null, categoryError, message, saved);
    }

    /** All three field errors at once, as the form check found them (null: that field is fine). */
    RestaurantProfileUiState withFieldErrors(@Nullable Integer nameError, @Nullable Integer logoError,
                                                  @Nullable Integer categoryError) {
        return new RestaurantProfileUiState(profile, prefill, loading, categories, category, logo,
                nameError, logoError, categoryError, message, saved);
    }

    /** A category was picked (its error goes away), or null to pick another one. */
    RestaurantProfileUiState withCategory(@Nullable RestaurantCategoryResponse category) {
        return new RestaurantProfileUiState(profile, prefill, loading, categories, category, logo,
                nameError, logoError, null, message, saved);
    }

    /** null removes it, after the screen has shown it. */
    RestaurantProfileUiState withMessage(@Nullable UiMessage message) {
        return new RestaurantProfileUiState(profile, prefill, loading, categories, category, logo,
                nameError, logoError, categoryError, message, saved);
    }

    RestaurantProfileUiState withSaved(boolean saved) {
        return new RestaurantProfileUiState(profile, prefill, loading, categories, category, logo,
                nameError, logoError, categoryError, message, saved);
    }
}
