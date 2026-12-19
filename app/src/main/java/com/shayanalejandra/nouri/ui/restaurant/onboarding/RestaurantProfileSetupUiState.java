package com.shayanalejandra.nouri.ui.restaurant.onboarding;

import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.shayanalejandra.nouri.data.remote.dto.RestaurantCategoryResponse;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.Collections;
import java.util.List;

/**
 * Everything the restaurant profile setup screen needs to draw itself, at one moment in time.
 * Immutable, like ClientProfileUiState: every change creates a new RestaurantProfileSetupUiState
 * through one of the with...() methods.
 */
public final class RestaurantProfileSetupUiState {

    /** Loading the categories or saving: show the progress bar and disable the buttons. */
    public final boolean loading;

    /** The admin's categories to pick from (GET /api/restaurant-categories), in the server's order. */
    @NonNull public final List<RestaurantCategoryResponse> categories;

    /** The picked category, or null until one is picked. */
    @Nullable public final RestaurantCategoryResponse category;

    /** The picked logo (a content:// Uri from the photo picker), to preview; null until one is picked. */
    @Nullable public final Uri logo;

    /** Errors under the name, the logo and the category, or null for none. */
    @Nullable @StringRes public final Integer nameError;
    @Nullable @StringRes public final Integer logoError;
    @Nullable @StringRes public final Integer categoryError;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    /** The profile was sent: the screen moves on to the restaurant home. Handled once. */
    public final boolean saved;

    private RestaurantProfileSetupUiState(boolean loading,
                                          @NonNull List<RestaurantCategoryResponse> categories,
                                          @Nullable RestaurantCategoryResponse category,
                                          @Nullable Uri logo, @Nullable Integer nameError,
                                          @Nullable Integer logoError, @Nullable Integer categoryError,
                                          @Nullable UiMessage message, boolean saved) {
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

    static RestaurantProfileSetupUiState idle() {
        return new RestaurantProfileSetupUiState(false, Collections.emptyList(), null, null,
                null, null, null, null, false);
    }

    RestaurantProfileSetupUiState withLoading(boolean loading) {
        return new RestaurantProfileSetupUiState(loading, categories, category, logo,
                nameError, logoError, categoryError, message, saved);
    }

    RestaurantProfileSetupUiState withCategories(@NonNull List<RestaurantCategoryResponse> categories) {
        return new RestaurantProfileSetupUiState(loading, categories, category, logo,
                nameError, logoError, categoryError, message, saved);
    }

    /** A new logo was picked: its error goes away. */
    RestaurantProfileSetupUiState withLogo(@NonNull Uri logo) {
        return new RestaurantProfileSetupUiState(loading, categories, category, logo,
                nameError, null, categoryError, message, saved);
    }

    /** All three field errors at once, as the form check found them (null: that field is fine). */
    RestaurantProfileSetupUiState withFieldErrors(@Nullable Integer nameError, @Nullable Integer logoError,
                                                  @Nullable Integer categoryError) {
        return new RestaurantProfileSetupUiState(loading, categories, category, logo,
                nameError, logoError, categoryError, message, saved);
    }

    /** A category was picked (its error goes away), or null to pick another one. */
    RestaurantProfileSetupUiState withCategory(@Nullable RestaurantCategoryResponse category) {
        return new RestaurantProfileSetupUiState(loading, categories, category, logo,
                nameError, logoError, null, message, saved);
    }

    /** null removes it, after the screen has shown it. */
    RestaurantProfileSetupUiState withMessage(@Nullable UiMessage message) {
        return new RestaurantProfileSetupUiState(loading, categories, category, logo,
                nameError, logoError, categoryError, message, saved);
    }

    RestaurantProfileSetupUiState withSaved(boolean saved) {
        return new RestaurantProfileSetupUiState(loading, categories, category, logo,
                nameError, logoError, categoryError, message, saved);
    }
}
