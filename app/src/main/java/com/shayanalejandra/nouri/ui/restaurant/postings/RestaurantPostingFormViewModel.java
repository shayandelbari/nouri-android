package com.shayanalejandra.nouri.ui.restaurant.postings;

import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.catalogue.FoodItemRepository;
import com.shayanalejandra.nouri.data.catalogue.PostingRepository;
import com.shayanalejandra.nouri.data.catalogue.PostingStatus;
import com.shayanalejandra.nouri.data.image.ImageRepository;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.data.remote.dto.FoodCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.FoodItemRequest;
import com.shayanalejandra.nouri.data.remote.dto.FoodItemResponse;
import com.shayanalejandra.nouri.data.remote.dto.FoodTagResponse;
import com.shayanalejandra.nouri.data.remote.dto.ImageUploadResponse;
import com.shayanalejandra.nouri.data.remote.dto.PostingRequest;
import com.shayanalejandra.nouri.data.remote.dto.PostingResponse;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantResponse;
import com.shayanalejandra.nouri.data.restaurant.BranchRepository;
import com.shayanalejandra.nouri.data.restaurant.RestaurantRepository;
import com.shayanalejandra.nouri.data.restaurant.RestaurantStatus;
import com.shayanalejandra.nouri.data.shared.Allergen;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.LoadGroup;
import com.shayanalejandra.nouri.ui.common.UiMessage;
import com.shayanalejandra.nouri.ui.restaurant.branches.OpeningHours;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The posting form's logic and state: puts food on sale at one branch, or edits a draft. The food is
 * one from the restaurant's menu, or a new one, which is added to the menu to pick next time.
 *
 * Saving takes up to four requests, one after the other, like on the web (PostingsController.cs):
 * 1. upload the new food's photo; 2. add the new food to the menu; 3. save the draft; 4. publish it.
 * If one fails, what's already saved is kept, so trying again doesn't save it twice.
 */
public class RestaurantPostingFormViewModel extends ViewModel {

    private static final long MAX_PRICE_CENTS = 1_000_000;   // $10,000, the web form's limit
    private static final int MAX_QUANTITY = 1000;

    private final PostingRepository postingRepository;
    private final FoodItemRepository foodItemRepository;
    private final BranchRepository branchRepository;
    private final RestaurantRepository restaurantRepository;
    private final ImageRepository imageRepository;
    private final String branchId;
    /** The draft being edited, or null for a new posting. */
    @Nullable private final String postingId;
    private final MutableLiveData<RestaurantPostingFormUiState> state =
            new MutableLiveData<>(RestaurantPostingFormUiState.idle());

    /** The new food's chips. Not in the state: the chips already show what's tapped. */
    private final Set<Allergen> contains = EnumSet.noneOf(Allergen.class);
    private final Set<Allergen> mayContain = EnumSet.noneOf(Allergen.class);
    private final Set<String> tagIds = new LinkedHashSet<>();

    /** The photo that's already on the server, and its path there (see RestaurantProfileSetupViewModel). */
    @Nullable private Uri uploadedPhoto;
    @Nullable private String uploadedPhotoPath;

    public RestaurantPostingFormViewModel(@NonNull AppContainer container, @NonNull String branchId,
                                          @Nullable String postingId) {
        this.postingRepository = container.getPostingRepository();
        this.foodItemRepository = container.getFoodItemRepository();
        this.branchRepository = container.getBranchRepository();
        this.restaurantRepository = container.getRestaurantRepository();
        this.imageRepository = container.getImageRepository();
        this.branchId = branchId;
        this.postingId = postingId;
        // Created once per screen (it survives rotation), so the choices are loaded once.
        load();
    }

    @NonNull
    public LiveData<RestaurantPostingFormUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with idle(). */
    @NonNull
    private RestaurantPostingFormUiState current() {
        RestaurantPostingFormUiState current = state.getValue();
        return current == null ? RestaurantPostingFormUiState.idle() : current;
    }

    // Loading

    /** The answers to the requests of load(), until all of them are there. */
    private static final class Loaded {
        BranchResponse branch;
        RestaurantResponse restaurant;
        List<FoodItemResponse> foodItems;
        List<FoodCategoryResponse> categories;
        List<FoodTagResponse> tags;
        List<PostingResponse> postings = Collections.emptyList();
    }

    /** Also called by "Try again". */
    public void load() {
        state.setValue(current().withLoading(true).withLoadFailed(false));
        Loaded loaded = new Loaded();
        LoadGroup group = new LoadGroup(() -> showForm(loaded), error ->
                state.setValue(current().withLoading(false).withLoadFailed(true)
                        .withMessage(UiMessage.error(ApiErrorMessages.of(error)))));
        branchRepository.getBranch(branchId, group.add(branch -> loaded.branch = branch));
        restaurantRepository.getProfile(group.add(restaurant -> loaded.restaurant = restaurant));
        foodItemRepository.getMyFoodItems(group.add(items -> loaded.foodItems = items));
        foodItemRepository.getCategories(group.add(categories -> loaded.categories = categories));
        foodItemRepository.getTags(group.add(tags -> loaded.tags = tags));
        if (postingId != null) {
            postingRepository.getMyPostings(group.add(postings -> loaded.postings = postings));
        }
    }

    private void showForm(@NonNull Loaded loaded) {
        PostingResponse draft = null;
        for (PostingResponse posting : loaded.postings) {
            if (posting.getId() != null && posting.getId().equals(postingId)) draft = posting;
        }
        if (postingId != null && (draft == null || draft.getStatus() != PostingStatus.DRAFT)) {
            // Published or discarded meanwhile, e.g. on the website.
            state.setValue(current().withLoading(false).withSaved(true)
                    .withMessage(UiMessage.warning(R.string.restaurant_posting_only_drafts)));
            return;
        }

        List<FoodItemResponse> menu = new ArrayList<>();
        for (FoodItemResponse food : loaded.foodItems) {
            if (food.getId() != null && !food.isArchived()) menu.add(food);
        }
        menu.sort(Comparator.comparing(food -> food.getName() == null ? "" : food.getName(),
                String.CASE_INSENSITIVE_ORDER));
        PostingFormChoices choices = new PostingFormChoices(loaded.branch, menu, loaded.categories, loaded.tags,
                loaded.restaurant.getStatus() == RestaurantStatus.APPROVED);

        String foodId = null;
        LocalDateTime expiry = null;
        if (draft != null) {
            if (choices.food(draft.getFoodItemId()) != null) foodId = draft.getFoodItemId();
            expiry = toMontreal(draft.getExpiryDate());
        } else if (menu.isEmpty()) {
            foodId = RestaurantPostingFormUiState.NEW_FOOD;   // nothing to choose from
        }
        if (expiry == null) expiry = OpeningHours.nextClosing(loaded.branch);
        state.setValue(current().withLoading(false).withChoices(choices).withFoodId(foodId)
                .withExpiry(expiry).withPrefill(draft));
    }

    @Nullable
    private static LocalDateTime toMontreal(@Nullable String isoInstant) {
        if (isoInstant == null) return null;
        try {
            return LocalDateTime.ofInstant(Instant.parse(isoInstant), OpeningHours.ZONE);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // What the user picks. Ignored while saving, which reads it. The text fields stay in the screen until save().

    /** @param foodId a food's id, or NEW_FOOD. */
    public void selectFood(@NonNull String foodId) {
        if (!current().loading && !foodId.equals(current().foodId)) state.setValue(current().withFoodId(foodId));
    }

    /** The photo picker returned a photo (null: the user closed it without picking one). */
    public void selectPhoto(@Nullable Uri photo) {
        if (photo != null && !current().loading) state.setValue(current().withPhoto(photo));
    }

    /** A category was picked in the dropdown; position is its index in the choices. */
    public void selectCategory(int position) {
        PostingFormChoices choices = current().choices;
        if (choices == null || current().loading || position < 0 || position >= choices.categories.size()) return;
        state.setValue(current().withCategory(choices.categories.get(position)));
    }

    public void selectDate(@NonNull LocalDate date) {
        LocalDateTime expiry = current().expiry;
        if (expiry != null && !current().loading) state.setValue(current().withExpiry(date.atTime(expiry.toLocalTime())));
    }

    public void selectTime(@NonNull LocalTime time) {
        LocalDateTime expiry = current().expiry;
        if (expiry != null && !current().loading) state.setValue(current().withExpiry(expiry.toLocalDate().atTime(time)));
    }

    /** The live sets behind the chips; the screen adds and removes as they're tapped. */
    @NonNull Set<Allergen> getContains() { return contains; }
    @NonNull Set<Allergen> getMayContain() { return mayContain; }
    @NonNull Set<String> getTagIds() { return tagIds; }

    // Saving

    /** @param publish false to only save a draft. */
    public void save(@NonNull PostingFormInput input, boolean publish) {
        PostingFormChoices choices = current().choices;
        if (current().loading || choices == null) return;   // ignore double taps

        PostingFormErrors errors = check(input, choices);
        state.setValue(current().withErrors(errors));
        if (errors.any()) {
            // The field can be off the screen.
            state.setValue(current().withMessage(UiMessage.warning(R.string.restaurant_posting_check_form)));
            return;
        }

        state.setValue(current().withLoading(true));
        if (!isNewFood()) saveDraft(input, publish);
        else if (current().photo.equals(uploadedPhoto) && uploadedPhotoPath != null) addFood(input, publish);
        else uploadPhoto(current().photo, input, publish);
    }

    private boolean isNewFood() {
        return RestaurantPostingFormUiState.NEW_FOOD.equals(current().foodId);
    }

    /** Checks the form before anything is sent. Same rules as the web. */
    @NonNull
    private PostingFormErrors check(@NonNull PostingFormInput input, @NonNull PostingFormChoices choices) {
        RestaurantPostingFormUiState now = current();
        PostingFormErrors errors = new PostingFormErrors();

        Long regularPrice = null;
        if (isNewFood()) {
            regularPrice = toCents(input.regularPrice);
            if (input.name.isEmpty()) errors.name = R.string.error_required;
            if (now.photo == null) errors.photo = R.string.error_required;
            if (now.category == null || now.category.getId() == null) errors.category = R.string.error_required;
            if (regularPrice == null) errors.regularPrice = R.string.restaurant_posting_price_invalid;
        } else {
            FoodItemResponse food = choices.food(now.foodId);
            if (food == null) errors.food = R.string.restaurant_posting_food_required;
            else regularPrice = food.getRegularPrice();
        }

        Long price = toCents(input.price);
        if (price == null) errors.price = R.string.restaurant_posting_price_invalid;
        else if (regularPrice != null && price >= regularPrice) errors.price = R.string.restaurant_posting_price_too_high;

        if (toQuantity(input.quantity) == null) errors.quantity = R.string.restaurant_posting_quantity_invalid;
        if (!input.maxPerOrder.isEmpty() && toQuantity(input.maxPerOrder) == null) {
            errors.maxPerOrder = R.string.restaurant_posting_quantity_invalid;
        }
        if (now.expiry == null || !toInstant(now.expiry).isAfter(Instant.now())) {
            errors.expiry = R.string.restaurant_posting_expiry_past;
        }
        return errors;
    }

    /** "12.50" or "12,50" -> 1250, or null if it isn't a price between $0.01 and $10,000. */
    @Nullable
    private static Long toCents(@NonNull String text) {
        try {
            BigDecimal cents = new BigDecimal(text.replace(',', '.')).movePointRight(2)
                    .setScale(0, RoundingMode.HALF_UP);
            boolean valid = cents.signum() > 0 && cents.compareTo(BigDecimal.valueOf(MAX_PRICE_CENTS)) <= 0;
            return valid ? Long.valueOf(cents.longValue()) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** "5" -> 5, or null if it isn't a number from 1 to 1,000. */
    @Nullable
    private static Integer toQuantity(@NonNull String text) {
        try {
            int quantity = Integer.parseInt(text);
            return quantity >= 1 && quantity <= MAX_QUANTITY ? Integer.valueOf(quantity) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @NonNull
    private static Instant toInstant(@NonNull LocalDateTime montrealTime) {
        return montrealTime.atZone(OpeningHours.ZONE).toInstant();
    }

    /** Step 1: POST /api/images. */
    private void uploadPhoto(@NonNull Uri photo, @NonNull PostingFormInput input, boolean publish) {
        imageRepository.uploadImage(photo, new ApiCallback<ImageUploadResponse>() {
            @Override
            public void onSuccess(@NonNull ImageUploadResponse uploaded) {
                if (uploaded.getImagePath() == null) {
                    onError(ApiError.UNKNOWN);
                    return;
                }
                uploadedPhoto = photo;
                uploadedPhotoPath = uploaded.getImagePath();
                addFood(input, publish);
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // 400: the file can't be used as an image.
                state.setValue(current().withLoading(false).withMessage(UiMessage.error(
                        error == ApiError.BAD_REQUEST
                                ? R.string.restaurant_logo_rejected : ApiErrorMessages.of(error))));
            }
        });
    }

    /** Step 2: POST /api/food-items. */
    private void addFood(@NonNull PostingFormInput input, boolean publish) {
        // "Contains" already says more than "may contain".
        Set<Allergen> traces = EnumSet.copyOf(mayContain);
        traces.removeAll(contains);
        FoodItemRequest request = new FoodItemRequest(input.name,
                input.description.isEmpty() ? null : input.description, toCents(input.regularPrice),
                current().category.getId(), new ArrayList<>(tagIds), uploadedPhotoPath,
                new ArrayList<>(contains), new ArrayList<>(traces));
        foodItemRepository.createFoodItem(request, new SaveCallback<FoodItemResponse>() {
            @Override
            public void onSuccess(@NonNull FoodItemResponse food) {
                PostingFormChoices choices = current().choices;
                if (food.getId() == null || choices == null) {
                    onError(ApiError.UNKNOWN);
                    return;
                }
                // From here on it's a food from the menu: if the next step fails, it's the chosen one.
                state.setValue(current().withChoices(choices.withNewFood(food)).withFoodId(food.getId()));
                saveDraft(input, publish);
            }
        });
    }

    /** Step 3: POST /api/postings, or PUT for an existing draft. */
    private void saveDraft(@NonNull PostingFormInput input, boolean publish) {
        PostingRequest request = new PostingRequest(current().foodId, branchId, toCents(input.price),
                toQuantity(input.quantity), toQuantity(input.maxPerOrder), toInstant(current().expiry));
        ApiCallback<PostingResponse> callback = new SaveCallback<PostingResponse>() {
            @Override
            public void onSuccess(@NonNull PostingResponse draft) {
                if (publish && draft.getId() != null) publishDraft(draft.getId());
                else finish(UiMessage.success(R.string.restaurant_posting_saved));
            }
        };
        if (postingId == null) postingRepository.createPosting(request, callback);
        else postingRepository.updatePosting(postingId, request, callback);
    }

    /** Step 4: PATCH /api/postings/{id}/publish. If it fails, the draft is saved, so the form is done anyway. */
    private void publishDraft(@NonNull String draftId) {
        postingRepository.publishPosting(draftId, new ApiCallback<PostingResponse>() {
            @Override
            public void onSuccess(@NonNull PostingResponse posting) {
                finish(UiMessage.success(R.string.restaurant_posting_published));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                onError(error, null);
            }

            @Override
            public void onError(@NonNull ApiError error, @Nullable String serverMessage) {
                finish(ApiErrorMessages.messageOf(error, serverMessage)
                        .withTitle(R.string.restaurant_posting_not_published));
            }
        });
    }

    private void finish(@NonNull UiMessage message) {
        state.setValue(current().withLoading(false).withSaved(true).withMessage(message));
    }

    /** Steps 2 and 3: an error stays on the form, with the server's explanation. */
    private abstract class SaveCallback<T> implements ApiCallback<T> {
        @Override
        public void onError(@NonNull ApiError error) {
            onError(error, null);
        }

        @Override
        public void onError(@NonNull ApiError error, @Nullable String serverMessage) {
            state.setValue(current().withLoading(false)
                    .withMessage(ApiErrorMessages.messageOf(error, serverMessage)));
        }
    }

    /** Called by the screen after filling the form, so a rotation doesn't overwrite the user's edits. */
    public void onPrefilled() {
        if (current().prefill != null) state.setValue(current().withPrefill(null));
    }

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        if (current().message != null) state.setValue(current().withMessage(null));
    }

    /** Called by the screen after it went back, so it doesn't go twice. */
    public void onSavedHandled() {
        if (current().saved) state.setValue(current().withSaved(false));
    }

    /**
     * Tells Android how to create a RestaurantPostingFormViewModel, since it needs constructor arguments
     * and Android only knows how to call empty constructors. It takes the whole container, because
     * this form needs five repositories.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final AppContainer container;
        private final String branchId;
        @Nullable private final String postingId;

        public Factory(@NonNull AppContainer container, @NonNull String branchId, @Nullable String postingId) {
            this.container = container;
            this.branchId = branchId;
            this.postingId = postingId;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(RestaurantPostingFormViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new RestaurantPostingFormViewModel(container, branchId, postingId));
        }
    }
}
