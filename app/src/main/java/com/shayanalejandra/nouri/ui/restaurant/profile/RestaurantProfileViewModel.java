package com.shayanalejandra.nouri.ui.restaurant.profile;

import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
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
import com.shayanalejandra.nouri.data.restaurant.RestaurantStatus;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.LoadGroup;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.List;

/**
 * The restaurant profile form's logic and state, for onboarding and for editing. Saving takes two
 * requests, like sign-up:
 * 1. POST /api/images: upload the picked logo, which gives back its storage path;
 * 2. POST /api/restaurants/me: create the profile with that path. It starts PENDING until an admin
 *    approves it (the admin gets a notification from the backend).
 * Editing is the same with PUT, and step 1 is skipped when the logo stays. For a restaurant that wasn't
 * approved, saving is also resubmitting: the server makes it PENDING again.
 * Same idea as ClientProfileViewModel, with the logo and the category on top.
 */
public class RestaurantProfileViewModel extends ViewModel {

    private final RestaurantRepository restaurantRepository;
    private final ImageRepository imageRepository;
    /** False during onboarding (creates the profile), true to edit the saved one. */
    private final boolean editing;
    private final MutableLiveData<RestaurantProfileUiState> state =
            new MutableLiveData<>(RestaurantProfileUiState.idle());

    /**
     * The logo already uploaded, and its storage path. If creating the profile fails after the
     * upload worked, trying again reuses it instead of uploading the same file twice.
     */
    @Nullable private Uri uploadedLogo;
    @Nullable private String uploadedLogoPath;

    /** The two answers loadProfile() waits for. */
    private RestaurantResponse loadedProfile;
    private List<RestaurantCategoryResponse> loadedCategories;

    public RestaurantProfileViewModel(@NonNull RestaurantRepository restaurantRepository,
                                      @NonNull ImageRepository imageRepository, boolean editing) {
        this.restaurantRepository = restaurantRepository;
        this.imageRepository = imageRepository;
        this.editing = editing;
        // Created once per screen (it survives rotation), so this is loaded once.
        if (editing) loadProfile();
        else loadCategories();
    }

    @NonNull
    public LiveData<RestaurantProfileUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with idle(). */
    @NonNull
    private RestaurantProfileUiState current() {
        RestaurantProfileUiState current = state.getValue();
        return current == null ? RestaurantProfileUiState.idle() : current;
    }

    /** Editing: the saved profile and the categories, at the same time. */
    private void loadProfile() {
        state.setValue(current().withLoading(true));
        LoadGroup group = new LoadGroup(this::showProfile, error -> state.setValue(current().withLoading(false)
                .withMessage(UiMessage.error(ApiErrorMessages.of(error)))));
        restaurantRepository.getProfile(group.add(profile -> loadedProfile = profile));
        restaurantRepository.getCategories(group.add(categories -> loadedCategories = categories));
    }

    private void showProfile() {
        // Null if an admin deactivated it since: another one has to be picked.
        RestaurantCategoryResponse category = null;
        for (RestaurantCategoryResponse option : loadedCategories) {
            if (option.getId() != null && option.getId().equals(loadedProfile.getCategoryId())) category = option;
        }
        state.setValue(current().withLoading(false).withCategories(loadedCategories)
                .withCategory(category).withProfile(loadedProfile));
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
     * Checks the form, then uploads the logo (if there's a new one) and sends the profile. The phone
     * is optional and arrives as "" when empty, sent as null (not given).
     */
    public void save(@NonNull String name, @NonNull String phone) {
        RestaurantProfileUiState now = current();
        if (now.loading) return;   // ignore double taps

        // The profile failed to load: try again, instead of replacing it with an empty form.
        if (editing && now.profile == null) {
            loadProfile();
            return;
        }
        // The categories failed to load: nothing to pick from yet, so try loading them again.
        if (now.categories.isEmpty()) {
            loadCategories();
            return;
        }

        // 1. Check the form locally first. The backend requires the name, the logo and the category.
        Integer nameError = name.isEmpty() ? Integer.valueOf(R.string.error_required) : null;
        String savedLogoPath = savedLogoPath();
        Integer logoError = now.logo == null && savedLogoPath == null ? Integer.valueOf(R.string.error_required) : null;
        String category = now.category == null ? null : now.category.getId();
        Integer categoryError = category == null ? Integer.valueOf(R.string.error_required) : null;
        state.setValue(now.withFieldErrors(nameError, logoError, categoryError));
        if (nameError != null || logoError != null || categoryError != null) return;

        // 2. Upload the logo (unless it's already on the server), then send the profile.
        String phoneOrNull = emptyToNull(phone);
        state.setValue(current().withLoading(true));
        if (now.logo == null) {
            sendProfile(new RestaurantRequest(name, phoneOrNull, savedLogoPath, category));
        } else if (now.logo.equals(uploadedLogo) && uploadedLogoPath != null) {
            sendProfile(new RestaurantRequest(name, phoneOrNull, uploadedLogoPath, category));
        } else {
            uploadLogo(now.logo, name, phoneOrNull, category);
        }
    }

    /** The logo of the profile being edited, or null if it has none. */
    @Nullable
    private String savedLogoPath() {
        RestaurantResponse profile = current().profile;
        return profile == null || profile.getLogo() == null ? null : profile.getLogo().getStoragePath();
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
                sendProfile(new RestaurantRequest(name, phone, uploadedLogoPath, category));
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

    /** Step 2: create the profile, or replace the saved one. */
    private void sendProfile(@NonNull RestaurantRequest request) {
        if (editing) updateProfile(request);
        else createProfile(request);
    }

    /** PUT /api/restaurants/me. */
    private void updateProfile(@NonNull RestaurantRequest request) {
        restaurantRepository.updateProfile(request, new ApiCallback<RestaurantResponse>() {
            @Override
            public void onSuccess(@NonNull RestaurantResponse restaurant) {
                profileSent(isRejected() ? R.string.restaurant_profile_created : R.string.restaurant_branch_saved);
            }

            @Override
            public void onError(@NonNull ApiError error) {
                onError(error, null);
            }

            @Override
            public void onError(@NonNull ApiError error, @Nullable String serverMessage) {
                if (error == ApiError.CONFLICT) {
                    categoryUnavailable();
                } else {
                    state.setValue(current().withLoading(false)
                            .withMessage(ApiErrorMessages.messageOf(error, serverMessage)));
                }
            }
        });
    }

    /** The profile being edited wasn't approved: saving it sends it to the admins again. */
    private boolean isRejected() {
        RestaurantResponse profile = current().profile;
        return profile != null && profile.getStatus() == RestaurantStatus.REJECTED;
    }

    /** POST /api/restaurants/me. */
    private void createProfile(@NonNull RestaurantRequest request) {
        restaurantRepository.createProfile(request, new ApiCallback<RestaurantResponse>() {
            @Override
            public void onSuccess(@NonNull RestaurantResponse restaurant) {
                profileSent(R.string.restaurant_profile_created);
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
                profileSent(R.string.restaurant_profile_created);
            }

            @Override
            public void onError(@NonNull ApiError error) {
                if (error == ApiError.NOT_FOUND) {
                    categoryUnavailable();
                } else {
                    state.setValue(current().withLoading(false)
                            .withMessage(UiMessage.error(ApiErrorMessages.of(error))));
                }
            }
        });
    }

    private void categoryUnavailable() {
        state.setValue(current().withCategory(null)
                .withFieldErrors(null, null, R.string.restaurant_category_unavailable));
        loadCategories();   // the list without it
    }

    private void profileSent(@StringRes int text) {
        state.setValue(current().withLoading(false).withSaved(true).withMessage(UiMessage.success(text)));
    }

    @Nullable
    private static String emptyToNull(@NonNull String value) {
        return value.isEmpty() ? null : value;
    }

    /** Called by the screen after filling the form, so a rotation doesn't overwrite the user's edits. */
    public void onPrefilled() {
        if (current().prefill) state.setValue(current().withPrefilled());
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
     * Tells Android how to create a RestaurantProfileViewModel, since it needs repositories
     * in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final RestaurantRepository restaurantRepository;
        private final ImageRepository imageRepository;
        private final boolean editing;

        public Factory(@NonNull RestaurantRepository restaurantRepository,
                       @NonNull ImageRepository imageRepository, boolean editing) {
            this.restaurantRepository = restaurantRepository;
            this.imageRepository = imageRepository;
            this.editing = editing;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(RestaurantProfileViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new RestaurantProfileViewModel(restaurantRepository, imageRepository, editing));
        }
    }
}
