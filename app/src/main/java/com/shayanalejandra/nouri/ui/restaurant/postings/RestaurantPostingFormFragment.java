package com.shayanalejandra.nouri.ui.restaurant.postings;

import android.net.Uri;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.bumptech.glide.Glide;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.remote.dto.FoodCategoryResponse;
import com.shayanalejandra.nouri.data.remote.dto.FoodTagResponse;
import com.shayanalejandra.nouri.data.remote.dto.PostingResponse;
import com.shayanalejandra.nouri.data.shared.Allergen;
import com.shayanalejandra.nouri.databinding.FragmentRestaurantPostingFormBinding;
import com.shayanalejandra.nouri.databinding.ItemRestaurantChipBinding;
import com.shayanalejandra.nouri.ui.common.Formats;
import com.shayanalejandra.nouri.ui.common.Toaster;
import com.shayanalejandra.nouri.ui.restaurant.branches.OpeningHours;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Puts food on sale at one branch, or edits a draft. First the food (one from the menu, or a new one
 * described here), then what's specific to this posting: the price, how many, and until when.
 * Draws RestaurantPostingFormUiState and forwards what the user does to RestaurantPostingFormViewModel.
 */
public class RestaurantPostingFormFragment extends Fragment {

    /** Same names as the arguments in nav_restaurant.xml. */
    private static final String ARG_BRANCH_ID = "branchId";
    private static final String ARG_POSTING_ID = "postingId";
    /** Find the pickers again after a rotation (Android recreates them, but not our listeners). */
    private static final String DATE_PICKER_TAG = "posting_date_picker";
    private static final String TIME_PICKER_TAG = "posting_time_picker";

    private FragmentRestaurantPostingFormBinding binding;
    private RestaurantPostingFormViewModel viewModel;
    private FoodTileAdapter foodAdapter;

    /** What's drawn now, so render() only redraws these when they change. */
    @Nullable private List<FoodCategoryResponse> shownCategories;
    @Nullable private Uri shownPhoto;

    /** The phone's photo picker, images only. See RestaurantProfileSetupFragment. */
    private final ActivityResultLauncher<PickVisualMediaRequest> pickPhoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(),
                    uri -> viewModel.selectPhoto(uri));

    public RestaurantPostingFormFragment() {
        super(R.layout.fragment_restaurant_posting_form);
    }

    /** The arguments to open this form with. @param postingId the draft to edit, or null for a new posting. */
    @NonNull
    public static Bundle args(@NonNull String branchId, @Nullable String postingId) {
        Bundle args = new Bundle();
        args.putString(ARG_BRANCH_ID, branchId);
        args.putString(ARG_POSTING_ID, postingId);
        return args;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentRestaurantPostingFormBinding.bind(view);
        // A new view: nothing of it is drawn yet.
        shownCategories = null;
        shownPhoto = null;
        String postingId = requireArguments().getString(ARG_POSTING_ID);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        viewModel = new ViewModelProvider(this, new RestaurantPostingFormViewModel.Factory(
                container, requireArguments().getString(ARG_BRANCH_ID, ""), postingId))
                .get(RestaurantPostingFormViewModel.class);

        binding.title.setText(postingId == null
                ? R.string.restaurant_posting_new_title : R.string.restaurant_posting_edit_title);
        foodAdapter = new FoodTileAdapter(viewModel::selectFood);
        binding.foodList.setAdapter(foodAdapter);
        for (Allergen allergen : Allergen.values()) {
            addChip(binding.containsChips, getString(allergenName(allergen)), allergen, viewModel.getContains());
            addChip(binding.mayContainChips, getString(allergenName(allergen)), allergen, viewModel.getMayContain());
        }

        // User actions → ViewModel
        binding.backButton.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        binding.retryButton.setOnClickListener(v -> viewModel.load());
        binding.photoButton.setOnClickListener(v -> pickPhoto.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));
        binding.categoryInput.setOnItemClickListener((parent, row, position, id) ->
                viewModel.selectCategory(position));
        binding.dateButton.setOnClickListener(v -> pickDate());
        binding.timeButton.setOnClickListener(v -> pickTime());
        binding.draftButton.setOnClickListener(v -> viewModel.save(input(), false));
        binding.publishButton.setOnClickListener(v -> viewModel.save(input(), true));
        MaterialDatePicker<Long> datePicker = findDatePicker();
        if (datePicker != null) listenTo(datePicker);
        MaterialTimePicker timePicker =
                (MaterialTimePicker) getChildFragmentManager().findFragmentByTag(TIME_PICKER_TAG);
        if (timePicker != null) listenTo(timePicker);

        // State → screen
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
    }

    /** One chip that adds its value to the set when it's on. The set survives a rotation, the chip doesn't. */
    private <T> void addChip(@NonNull ChipGroup group, @Nullable String text, @NonNull T value,
                             @NonNull Set<T> selected) {
        ItemRestaurantChipBinding chip = ItemRestaurantChipBinding.inflate(getLayoutInflater(), group, false);
        chip.getRoot().setText(text);
        chip.getRoot().setChecked(selected.contains(value));
        chip.getRoot().setOnCheckedChangeListener((v, checked) -> {
            if (checked) selected.add(value);
            else selected.remove(value);
        });
        group.addView(chip.getRoot());
    }

    @NonNull
    private PostingFormInput input() {
        return new PostingFormInput(textOf(binding.nameInput.getText()), textOf(binding.descriptionInput.getText()),
                textOf(binding.regularPriceInput.getText()), textOf(binding.priceInput.getText()),
                textOf(binding.quantityInput.getText()), textOf(binding.maxPerOrderInput.getText()));
    }

    // The expiry date and time

    private void pickDate() {
        RestaurantPostingFormUiState state = viewModel.getState().getValue();
        if (state == null || state.expiry == null || findDatePicker() != null) return;
        // The picker works in milliseconds at midnight UTC of the chosen day, whatever the time zone.
        long today = LocalDate.now(OpeningHours.ZONE).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.restaurant_posting_expiry)
                .setCalendarConstraints(new CalendarConstraints.Builder()
                        .setValidator(DateValidatorPointForward.from(today)).build())
                .setSelection(state.expiry.toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
                .build();
        listenTo(picker);
        picker.show(getChildFragmentManager(), DATE_PICKER_TAG);
    }

    /** The date picker if it's open, or null. Only this screen shows it, always as a Long picker. */
    @Nullable
    @SuppressWarnings("unchecked")
    private MaterialDatePicker<Long> findDatePicker() {
        return (MaterialDatePicker<Long>) getChildFragmentManager().findFragmentByTag(DATE_PICKER_TAG);
    }

    private void listenTo(@NonNull MaterialDatePicker<Long> picker) {
        picker.addOnPositiveButtonClickListener(millis ->
                viewModel.selectDate(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()));
    }

    private void pickTime() {
        RestaurantPostingFormUiState state = viewModel.getState().getValue();
        if (state == null || state.expiry == null
                || getChildFragmentManager().findFragmentByTag(TIME_PICKER_TAG) != null) return;
        MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTitleText(R.string.restaurant_posting_expiry)
                .setTimeFormat(DateFormat.is24HourFormat(requireContext()) ? TimeFormat.CLOCK_24H : TimeFormat.CLOCK_12H)
                .setHour(state.expiry.getHour())
                .setMinute(state.expiry.getMinute())
                .build();
        listenTo(picker);
        picker.show(getChildFragmentManager(), TIME_PICKER_TAG);
    }

    private void listenTo(@NonNull MaterialTimePicker picker) {
        picker.addOnPositiveButtonClickListener(v ->
                viewModel.selectTime(LocalTime.of(picker.getHour(), picker.getMinute())));
    }

    // Drawing

    private void render(RestaurantPostingFormUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        binding.retryButton.setVisibility(state.loadFailed ? View.VISIBLE : View.GONE);
        binding.content.setVisibility(state.choices == null ? View.GONE : View.VISIBLE);
        binding.draftButton.setEnabled(!state.loading);
        binding.publishButton.setEnabled(!state.loading);
        if (state.choices != null) renderForm(state, state.choices);

        if (state.prefill != null) {
            PostingResponse draft = state.prefill;
            viewModel.onPrefilled();
            binding.priceInput.setText(BigDecimal.valueOf(draft.getPrice(), 2).toPlainString());
            binding.quantityInput.setText(String.valueOf(draft.getInventory()));
            binding.maxPerOrderInput.setText(draft.getMaxPerOrder() == null
                    ? null : String.valueOf(draft.getMaxPerOrder()));
            binding.foodList.scrollToPosition(foodAdapter.selectedPosition());
        }
        if (state.message != null) {
            Toaster.show(binding.getRoot(), state.message);
            viewModel.onMessageShown();
        }
        if (state.saved) {
            viewModel.onSavedHandled();
            NavHostFragment.findNavController(this).navigateUp();
        }
    }

    private void renderForm(@NonNull RestaurantPostingFormUiState state, @NonNull PostingFormChoices choices) {
        binding.branch.setText(getString(R.string.restaurant_posting_at_branch, choices.branch.getName()));
        foodAdapter.show(choices.foodItems, state.foodId);
        boolean newFood = RestaurantPostingFormUiState.NEW_FOOD.equals(state.foodId);
        binding.newFood.setVisibility(newFood ? View.VISIBLE : View.GONE);

        // The lists from the server, once.
        if (choices.categories != shownCategories) {
            shownCategories = choices.categories;
            String[] names = new String[choices.categories.size()];
            for (int i = 0; i < names.length; i++) {
                String name = choices.categories.get(i).getName();
                names[i] = name == null ? "" : name;
            }
            binding.categoryInput.setSimpleItems(names);
            binding.tagChips.removeAllViews();
            for (FoodTagResponse tag : choices.tags) {
                if (tag.getId() != null) addChip(binding.tagChips, tag.getName(), tag.getId(), viewModel.getTagIds());
            }
            binding.tagTitle.setVisibility(choices.tags.isEmpty() ? View.GONE : View.VISIBLE);
        }
        // false: only show the name. With true, the dropdown would filter its list by it.
        binding.categoryInput.setText(state.category == null ? "" : state.category.getName(), false);

        if (!Objects.equals(state.photo, shownPhoto)) {
            shownPhoto = state.photo;
            Glide.with(binding.photo)
                    .load(state.photo)
                    .placeholder(R.drawable.bg_logo_placeholder)
                    .into(binding.photo);
        }
        binding.photoButton.setText(state.photo == null
                ? R.string.action_choose_photo : R.string.action_change_photo);

        if (state.expiry != null) {
            binding.dateButton.setText(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).format(state.expiry));
            binding.timeButton.setText(Formats.localTime(state.expiry.toLocalTime()));
            // Allowed, but probably a mistake.
            binding.expiryWarning.setVisibility(OpeningHours.isOpenAt(choices.branch, state.expiry)
                    ? View.GONE : View.VISIBLE);
        }

        binding.notApprovedText.setVisibility(choices.canPublish ? View.GONE : View.VISIBLE);
        binding.publishButton.setVisibility(choices.canPublish ? View.VISIBLE : View.GONE);

        showError(binding.foodError, state.errors.food);
        showError(binding.photoError, state.errors.photo);
        showError(binding.expiryError, state.errors.expiry);
        binding.nameLayout.setError(errorText(state.errors.name));
        binding.categoryLayout.setError(errorText(state.errors.category));
        binding.regularPriceLayout.setError(errorText(state.errors.regularPrice));
        binding.priceLayout.setError(errorText(state.errors.price));
        binding.quantityLayout.setError(errorText(state.errors.quantity));
        binding.maxPerOrderLayout.setError(errorText(state.errors.maxPerOrder));
    }

    /** For what isn't a text field, and so has no error line of its own. */
    private void showError(@NonNull TextView view, @Nullable Integer error) {
        view.setVisibility(error == null ? View.GONE : View.VISIBLE);
        view.setText(errorText(error));
    }

    @Nullable
    private String errorText(@Nullable Integer resId) {
        return resId == null ? null : getString(resId);
    }

    /** The same names as the client's allergen filter. */
    @StringRes
    private static int allergenName(@NonNull Allergen allergen) {
        switch (allergen) {
            case PEANUTS: return R.string.allergen_peanuts;
            case TREE_NUTS: return R.string.allergen_tree_nuts;
            case SESAME: return R.string.allergen_sesame;
            case MILK: return R.string.allergen_milk;
            case EGGS: return R.string.allergen_eggs;
            case FISH: return R.string.allergen_fish;
            case CRUSTACEANS_SHELLFISH: return R.string.allergen_crustaceans_shellfish;
            case SOY: return R.string.allergen_soy;
            case WHEAT_GLUTEN: return R.string.allergen_wheat_gluten;
            case MUSTARD: return R.string.allergen_mustard;
            case SULPHITES:
            default: return R.string.allergen_sulphites;
        }
    }

    @NonNull
    private static String textOf(@Nullable CharSequence text) {
        return text == null ? "" : text.toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // The adapter holds views of this layout; let both go with it.
        binding.foodList.setAdapter(null);
        binding = null;
        foodAdapter = null;
    }
}
