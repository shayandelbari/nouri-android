package com.shayanalejandra.nouri.ui.restaurant.profile;

import android.net.Uri;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantResponse;
import com.shayanalejandra.nouri.data.restaurant.RestaurantStatus;
import com.shayanalejandra.nouri.databinding.ViewRestaurantProfileFormBinding;
import com.shayanalejandra.nouri.ui.common.Toaster;

import java.util.List;
import java.util.Objects;

/**
 * Connects the shared profile form (view_restaurant_profile_form.xml) to a RestaurantProfileViewModel,
 * for the onboarding and edit screens. Same idea as ClientProfileForm, but each screen keeps one in a
 * field: Android wants the photo picker registered before the screen's view exists.
 */
public final class RestaurantProfileForm {

    private final Fragment fragment;
    private final boolean editing;
    private final ActivityResultLauncher<PickVisualMediaRequest> pickLogo;
    private RestaurantProfileViewModel viewModel;

    /** What's drawn now, so render() only redraws the dropdown and the logo when they change. */
    @Nullable private List<RestaurantCategoryResponse> shownCategories;
    @Nullable private Object shownLogo;

    /**
     * Create it in a field of the screen.
     *
     * @param editing false to create the profile (onboarding), true to load the saved one and change it.
     */
    public RestaurantProfileForm(@NonNull Fragment fragment, boolean editing) {
        this.fragment = fragment;
        this.editing = editing;
        // The phone's photo picker, images only. It needs no storage permission: the user picks one
        // photo, and the app may read only that one.
        pickLogo = fragment.registerForActivityResult(new ActivityResultContracts.PickVisualMedia(),
                uri -> viewModel.selectLogo(uri));
    }

    /**
     * Call from onViewCreated.
     *
     * @param onSaved what the screen does once the profile is saved, e.g. go to the restaurant home.
     */
    public void attach(@NonNull ViewRestaurantProfileFormBinding form, @NonNull Runnable onSaved) {
        // A new view: nothing of it is drawn yet.
        shownCategories = null;
        shownLogo = null;

        AppContainer container = ((NouriApplication) fragment.requireActivity().getApplication()).getContainer();
        viewModel = new ViewModelProvider(fragment, new RestaurantProfileViewModel.Factory(
                container.getRestaurantRepository(), container.getImageRepository(), editing))
                .get(RestaurantProfileViewModel.class);

        // User actions → ViewModel
        form.chooseLogoButton.setOnClickListener(v -> pickLogo.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));
        form.categoryInput.setOnItemClickListener((parent, row, position, id) ->
                viewModel.selectCategory(position));
        form.saveButton.setOnClickListener(v -> viewModel.save(
                textOf(form.nameInput.getText()),
                textOf(form.phoneInput.getText())));

        // State → screen
        viewModel.getState().observe(fragment.getViewLifecycleOwner(), state -> render(form, state, onSaved));
    }

    private void render(@NonNull ViewRestaurantProfileFormBinding form, @NonNull RestaurantProfileUiState state,
                        @NonNull Runnable onSaved) {
        form.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        form.saveButton.setEnabled(!state.loading);
        form.chooseLogoButton.setEnabled(!state.loading);
        form.nameLayout.setError(errorText(state.nameError));
        form.categoryLayout.setError(errorText(state.categoryError));
        form.logoError.setVisibility(state.logoError == null ? View.GONE : View.VISIBLE);
        form.logoError.setText(errorText(state.logoError));

        // The dropdown lists the categories' names, in the same order as state.categories, so the
        // picked position is also the category's index (see selectCategory).
        if (state.categories != shownCategories) {
            shownCategories = state.categories;
            String[] names = new String[state.categories.size()];
            for (int i = 0; i < names.length; i++) {
                String name = state.categories.get(i).getName();
                names[i] = name == null ? "" : name;
            }
            form.categoryInput.setSimpleItems(names);
        }
        // false: only show the name. With true, the dropdown would filter its list by it.
        form.categoryInput.setText(state.category == null ? "" : state.category.getName(), false);

        renderProfile(form, state.profile);
        renderLogo(form, state);

        if (state.prefill && state.profile != null) {
            viewModel.onPrefilled();
            form.nameInput.setText(state.profile.getName());
            form.phoneInput.setText(state.profile.getPhone());
        }
        if (state.message != null) {
            Toaster.show(form.getRoot(), state.message);
            viewModel.onMessageShown();
        }
        if (state.saved) {
            viewModel.onSavedHandled();
            onSaved.run();
        }
    }

    /** Why it wasn't approved, and what the button does: saving a rejected profile also resubmits it. */
    private void renderProfile(@NonNull ViewRestaurantProfileFormBinding form, @Nullable RestaurantResponse profile) {
        boolean rejected = profile != null && profile.getStatus() == RestaurantStatus.REJECTED;
        form.rejectedCard.setVisibility(rejected ? View.VISIBLE : View.GONE);
        if (rejected) {
            String reason = profile.getStatusReason();
            form.rejectedReason.setVisibility(reason == null || reason.isEmpty() ? View.GONE : View.VISIBLE);
            form.rejectedReason.setText(reason);
        }
        if (!editing) form.saveButton.setText(R.string.action_save_profile_and_continue);
        else form.saveButton.setText(rejected ? R.string.action_resubmit : R.string.action_save_profile);
    }

    /** The picked logo, loaded from the phone, or else the saved one, from its URL. */
    private void renderLogo(@NonNull ViewRestaurantProfileFormBinding form, @NonNull RestaurantProfileUiState state) {
        Uri picked = state.logo;
        String saved = state.profile == null || state.profile.getLogo() == null
                ? null : state.profile.getLogo().getUrl();
        Object logo = picked != null ? picked : saved;
        form.chooseLogoButton.setText(logo == null ? R.string.action_choose_logo : R.string.action_change_logo);
        if (Objects.equals(logo, shownLogo)) return;
        shownLogo = logo;
        Glide.with(form.logo)
                .load(logo)
                .placeholder(R.drawable.bg_logo_placeholder)
                .into(form.logo);
    }

    @Nullable
    private String errorText(@Nullable Integer resId) {
        return resId == null ? null : fragment.getString(resId);
    }

    @NonNull
    private static String textOf(@Nullable CharSequence text) {
        return text == null ? "" : text.toString().trim();
    }
}
