package com.shayanalejandra.nouri.ui.restaurant.onboarding;

import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.image.ImageRepository;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.dto.ImageUploadResponse;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantRequest;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantResponse;
import com.shayanalejandra.nouri.data.restaurant.RestaurantRepository;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.List;

/**
 * The restaurant profile setup screen's logic and state. Saving takes two requests, like sign-up:
 * 1. POST /api/images: upload the picked logo, which gives back its storage path;
 * 2. POST /api/restaurants/me: create the profile with that path. It starts PENDING until an admin
 *    approves it (the admin gets a notification from the backend).
 * Same idea as ClientProfileViewModel, with the logo and the category on top.
 */
public class RestaurantProfileSetupViewModel extends ViewModel {

    private final RestaurantRepository restaurantRepository;
    private final ImageRepository imageRepository;
    private final MutableLiveData<RestaurantProfileSetupUiState> state =
            new MutableLiveData<>(RestaurantProfileSetupUiState.idle());

    /**
     * The logo already uploaded, and its storage path. If creating the profile fails after the
     * upload worked, trying again reuses it instead of uploading the same file twice.
     */
    @Nullable private Uri uploadedLogo;
    @Nullable private String uploadedLogoPath;

    public RestaurantProfileSetupViewModel(@NonNull RestaurantRepository restaurantRepository,
                                           @NonNull ImageRepository imageRepository) {
        this.restaurantRepository = restaurantRepository;
        this.imageRepository = imageRepository;
        // Created once per screen (it survives rotation), so the categories are loaded once.
        loadCategories();
    }

    @NonNull
    public LiveData<RestaurantProfileSetupUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with idle(). */
    @NonNull
    private RestaurantProfileSetupUiState current() {
        RestaurantProfileSetupUiState current = state.getValue();
        return current == null ? RestaurantProfileSetupUiState.idle() : current;
    }

    /** GET /api/restaurant-categories: the active categories an admin created, for the dropdown. */
    private void loadCategories() {
        state.setValue(current().withLoading(true));
        restaurantRepository.getCategories(new ApiCallback<List<RestaurantCategoryResponse>>() {
            @Override
            public void onSuccess(@NonNull List<RestaurantCategoryResponse> categories) {
                state.setValue(current().withLoading(false).withCategories(categories));
                if (categories.isEmpty()) {
                    state.setValue(current().withMessage(UiMessage.warning(R.string.restaurant_categories_empty)));
                }
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // OFFLINE and such get their usual text; anything else, a hint to try again.
                int text = error == ApiError.OFFLINE || error == ApiError.SERVER_UNREACHABLE
                        ? ApiErrorMessages.of(error) : R.string.restaurant_categories_failed;
                state.setValue(current().withLoading(false).withMessage(UiMessage.error(text)));
            }
        });
    }

    /** The photo picker returned a logo (null: the user closed it without picking one). */
    public void selectLogo(@Nullable Uri logo) {
        if (logo != null) state.setValue(current().withLogo(logo));
    }

    /** A category was picked in the dropdown; position is its index in state.categories. */
    public void selectCategory(int position) {
        List<RestaurantCategoryResponse> categories = current().categories;
        if (position < 0 || position >= categories.size()) return;
        state.setValue(current().withCategory(categories.get(position)));
    }

    /**
     * Checks the form, then uploads the logo and creates the profile. The phone is optional and
     * arrives as "" when empty, sent as null (not given).
     */
    public void save(@NonNull String name, @NonNull String phone) {
        RestaurantProfileSetupUiState now = current();
        if (now.loading) return;   // ignore double taps

        // The categories failed to load: nothing to pick from yet, so try loading them again.
        if (now.categories.isEmpty()) {
            loadCategories();
            return;
        }

        // 1. Check the form locally first. The backend requires the name, the logo and the category.
        Integer nameError = name.isEmpty() ? Integer.valueOf(R.string.error_required) : null;
        Integer logoError = now.logo == null ? Integer.valueOf(R.string.error_required) : null;
        String category = now.category == null ? null : now.category.getId();
        Integer categoryError = category == null ? Integer.valueOf(R.string.error_required) : null;
        state.setValue(now.withFieldErrors(nameError, logoError, categoryError));
        if (nameError != null || logoError != null || categoryError != null) return;

        // 2. Upload the logo (unless this one is already on the server), then create the profile.
        String phoneOrNull = emptyToNull(phone);
        state.setValue(current().withLoading(true));
        if (now.logo.equals(uploadedLogo) && uploadedLogoPath != null) {
            createProfile(new RestaurantRequest(name, phoneOrNull, uploadedLogoPath, category));
        } else {
            uploadLogo(now.logo, name, phoneOrNull, category);
        }
    }

    /** Step 1: POST /api/images, then step 2 with the logo's path. */
    private void uploadLogo(@NonNull Uri logo, @NonNull String name, @Nullable String phone,
                            @NonNull String category) {
        imageRepository.uploadImage(logo, new ApiCallback<ImageUploadResponse>() {
            @Override
            public void onSuccess(@NonNull ImageUploadResponse uploaded) {
                if (uploaded.getImagePath() == null) {
                    onError(ApiError.UNKNOWN);
                    return;
                }
                uploadedLogo = logo;
                uploadedLogoPath = uploaded.getImagePath();
                createProfile(new RestaurantRequest(name, phone, uploadedLogoPath, category));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // 400: the file can't be used as an image.
                int text = error == ApiError.BAD_REQUEST
                        ? R.string.restaurant_logo_rejected : ApiErrorMessages.of(error);
                state.setValue(current().withLoading(false).withMessage(UiMessage.error(text)));
            }
        });
    }

    /** Step 2: POST /api/restaurants/me. */
    private void createProfile(@NonNull RestaurantRequest request) {
        restaurantRepository.createProfile(request, new ApiCallback<RestaurantResponse>() {
            @Override
            public void onSuccess(@NonNull RestaurantResponse restaurant) {
                profileSent();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                if (error == ApiError.CONFLICT) {
                    checkConflict();
                } else {
                    state.setValue(current().withLoading(false)
                            .withMessage(UiMessage.error(ApiErrorMessages.of(error))));
                }
            }
        });
    }

    /**
     * 409 has two causes: the profile already exists (an earlier try reached the server but the
     * answer got lost), which is the result we wanted, or an admin just deactivated the category.
     * Only asking for the profile tells them apart.
     */
    private void checkConflict() {
        restaurantRepository.getProfile(new ApiCallback<RestaurantResponse>() {
            @Override
            public void onSuccess(@NonNull RestaurantResponse restaurant) {
                profileSent();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                if (error == ApiError.NOT_FOUND) {
                    state.setValue(current().withCategory(null)
                            .withFieldErrors(null, null, R.string.restaurant_category_unavailable));
                    loadCategories();   // the list without it
                } else {
                    state.setValue(current().withLoading(false)
                            .withMessage(UiMessage.error(ApiErrorMessages.of(error))));
                }
            }
        });
    }

    private void profileSent() {
        state.setValue(current().withLoading(false).withSaved(true)
                .withMessage(UiMessage.success(R.string.restaurant_profile_created)));
    }

    @Nullable
    private static String emptyToNull(@NonNull String value) {
        return value.isEmpty() ? null : value;
    }

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        if (current().message != null) {
            state.setValue(current().withMessage(null));
        }
    }

    /** Called by the screen after it moved on, so it doesn't move on twice. */
    public void onSavedHandled() {
        if (current().saved) {
            state.setValue(current().withSaved(false));
        }
    }

    /**
     * Tells Android how to create a RestaurantProfileSetupViewModel, since it needs repositories
     * in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final RestaurantRepository restaurantRepository;
        private final ImageRepository imageRepository;

        public Factory(@NonNull RestaurantRepository restaurantRepository,
                       @NonNull ImageRepository imageRepository) {
            this.restaurantRepository = restaurantRepository;
            this.imageRepository = imageRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(RestaurantProfileSetupViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new RestaurantProfileSetupViewModel(restaurantRepository, imageRepository));
        }
    }
}
