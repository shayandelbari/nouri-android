package com.shayanalejandra.nouri.ui.restaurant.onboarding;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.bumptech.glide.Glide;
import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantCategoryResponse;
import com.shayanalejandra.nouri.databinding.FragmentRestaurantProfileSetupBinding;
import com.shayanalejandra.nouri.ui.common.Toaster;

import java.util.List;
import java.util.Objects;

/**
 * Second step of restaurant onboarding: create the restaurant profile (name, phone, logo and
 * category). Until it exists, the backend refuses every other restaurant endpoint (403), so this
 * comes before the restaurant home. Draws RestaurantProfileSetupUiState and forwards what the user
 * does to RestaurantProfileSetupViewModel. Same role as ClientProfileSetupFragment.
 */
public class RestaurantProfileSetupFragment extends Fragment {

    private FragmentRestaurantProfileSetupBinding binding;
    private RestaurantProfileSetupViewModel viewModel;

    /** What's drawn now, so render() only redraws the dropdown and the logo when they change. */
    @Nullable private List<RestaurantCategoryResponse> shownCategories;
    @Nullable private Uri shownLogo;

    /**
     * The phone's photo picker, images only. It needs no storage permission: the user picks one
     * photo, and the app may read only that one. Registered here (before the view exists), as
     * Android requires.
     */
    private final ActivityResultLauncher<PickVisualMediaRequest> pickLogo =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(),
                    uri -> viewModel.selectLogo(uri));

    public RestaurantProfileSetupFragment() {
        super(R.layout.fragment_restaurant_profile_setup);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentRestaurantProfileSetupBinding.bind(view);
        // A new view: nothing of it is drawn yet.
        shownCategories = null;
        shownLogo = null;

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        viewModel = new ViewModelProvider(this, new RestaurantProfileSetupViewModel.Factory(
                container.getRestaurantRepository(), container.getImageRepository()))
                .get(RestaurantProfileSetupViewModel.class);

        // User actions → ViewModel
        binding.chooseLogoButton.setOnClickListener(v -> pickLogo.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));
        binding.categoryInput.setOnItemClickListener((parent, row, position, id) ->
                viewModel.selectCategory(position));
        binding.saveButton.setOnClickListener(v -> viewModel.save(
                textOf(binding.nameInput.getText()),
                textOf(binding.phoneInput.getText())));

        // State → screen
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
    }

    private void render(RestaurantProfileSetupUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        binding.saveButton.setEnabled(!state.loading);
        binding.chooseLogoButton.setEnabled(!state.loading);
        binding.nameLayout.setError(errorText(state.nameError));
        binding.categoryLayout.setError(errorText(state.categoryError));
        binding.logoError.setVisibility(state.logoError == null ? View.GONE : View.VISIBLE);
        binding.logoError.setText(errorText(state.logoError));

        // The dropdown lists the categories' names, in the same order as state.categories, so the
        // picked position is also the category's index (see selectCategory).
        if (state.categories != shownCategories) {
            shownCategories = state.categories;
            String[] names = new String[state.categories.size()];
            for (int i = 0; i < names.length; i++) {
                String name = state.categories.get(i).getName();
                names[i] = name == null ? "" : name;
            }
            binding.categoryInput.setSimpleItems(names);
        }

        // false: only show the name. With true, the dropdown would filter its list by it.
        binding.categoryInput.setText(state.category == null ? "" : state.category.getName(), false);

        // The picked logo, loaded from the phone by Glide like the restaurant logos elsewhere.
        if (!Objects.equals(state.logo, shownLogo)) {
            shownLogo = state.logo;
            Glide.with(binding.logo)
                    .load(state.logo)
                    .placeholder(R.drawable.bg_logo_placeholder)
                    .into(binding.logo);
        }
        binding.chooseLogoButton.setText(state.logo == null
                ? R.string.action_choose_logo : R.string.action_change_logo);

        if (state.message != null) {
            Toaster.show(binding.getRoot(), state.message);
            viewModel.onMessageShown();
        }
        if (state.saved) {
            viewModel.onSavedHandled();
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_restaurant_profile_setup_to_restaurant_home);
        }
    }

    @Nullable
    private String errorText(@Nullable Integer resId) {
        return resId == null ? null : getString(resId);
    }

    @NonNull
    private static String textOf(@Nullable CharSequence text) {
        return text == null ? "" : text.toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
