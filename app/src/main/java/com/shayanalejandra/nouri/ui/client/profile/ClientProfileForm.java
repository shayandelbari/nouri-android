package com.shayanalejandra.nouri.ui.client.profile;

import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.chip.Chip;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointBackward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.remote.dto.ClientResponse;
import com.shayanalejandra.nouri.data.shared.Allergen;
import com.shayanalejandra.nouri.data.shared.Location;
import com.shayanalejandra.nouri.databinding.ViewClientProfileFormBinding;
import com.shayanalejandra.nouri.ui.common.Toaster;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/**
 * Connects the shared profile form (view_client_profile_form.xml) to a ClientProfileViewModel.
 * The setup and edit screens each call {@link #attach} once, so the wiring is written once and
 * both screens stay small. Same idea as SignUpForm.
 */
public final class ClientProfileForm {

    /** Finds the date picker again after a rotation (Android recreates it, but not our listener). */
    private static final String DOB_PICKER_TAG = "client_dob_picker";

    private ClientProfileForm() {}

    /**
     * Call from onViewCreated, after inflating the screen's binding.
     *
     * @param editing false on the setup screen (creates the profile), true on the edit screen
     *                (loads it first, then saves changes).
     * @param onSaved what the screen does once the profile is saved, e.g. go to the client home.
     */
    public static void attach(@NonNull Fragment fragment, @NonNull ViewClientProfileFormBinding form,
                              boolean editing, @NonNull Runnable onSaved) {
        AppContainer container = ((NouriApplication) fragment.requireActivity().getApplication())
                .getContainer();
        ClientProfileViewModel.Factory factory =
                new ClientProfileViewModel.Factory(container.getClientRepository(), editing);
        ClientProfileViewModel viewModel =
                new ViewModelProvider(fragment, factory).get(ClientProfileViewModel.class);

        form.saveButton.setText(editing ? R.string.action_save_profile : R.string.action_save_profile_and_continue);

        // User actions → ViewModel
        Runnable submit = () -> viewModel.save(
                textOf(form.nameInput.getText()),
                textOf(form.dobInput.getText()),
                textOf(form.phoneInput.getText()),
                textOf(form.addressInput.getText()),
                form.notifyFavoritesSwitch.isChecked(),
                checkedAllergens(form));

        form.saveButton.setOnClickListener(v -> submit.run());
        form.addressInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit.run();
                return true;
            }
            return false;
        });

        // Date of birth: a picker instead of typing, so the date is always valid and in the past.
        FragmentManager fragmentManager = fragment.getChildFragmentManager();
        form.dobInput.setOnClickListener(v -> showDobPicker(fragmentManager, form));
        MaterialDatePicker<Long> openPicker = findDobPicker(fragmentManager);
        if (openPicker != null) listenToDobPicker(openPicker, form);

        // State → screen
        viewModel.getState().observe(fragment.getViewLifecycleOwner(), state -> {
            form.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
            form.saveButton.setEnabled(!state.loading);
            form.nameLayout.setError(state.nameError == null ? null : fragment.getString(state.nameError));

            if (state.prefill != null) {
                fill(form, state.prefill);
                viewModel.onPrefilled();
            }
            if (state.message != null) {
                Toaster.show(form.getRoot(), state.message);
                viewModel.onMessageShown();
            }
            if (state.saved) {
                viewModel.onSavedHandled();
                onSaved.run();
            }
        });
    }

    /** Puts a saved profile into the fields (edit screen). */
    private static void fill(@NonNull ViewClientProfileFormBinding form, @NonNull ClientResponse profile) {
        form.nameInput.setText(profile.getName());
        form.phoneInput.setText(profile.getPhone());
        form.dobInput.setText(profile.getDob());
        Location location = profile.getLocation();
        form.addressInput.setText(location == null ? null : location.getAddress());
        form.notifyFavoritesSwitch.setChecked(profile.isNotifyFavorites());

        List<Allergen> allergens = profile.getAllergenFilter();
        for (int i = 0; i < form.allergenChips.getChildCount(); i++) {
            Chip chip = (Chip) form.allergenChips.getChildAt(i);
            chip.setChecked(allergens.contains(allergenOf(chip)));
        }
    }

    /** The allergens whose chip is checked. Each chip's tag is its Allergen's name (see the layout). */
    @NonNull
    private static List<Allergen> checkedAllergens(@NonNull ViewClientProfileFormBinding form) {
        List<Allergen> checked = new ArrayList<>();
        for (int i = 0; i < form.allergenChips.getChildCount(); i++) {
            Chip chip = (Chip) form.allergenChips.getChildAt(i);
            if (chip.isChecked()) checked.add(allergenOf(chip));
        }
        return checked;
    }

    @NonNull
    private static Allergen allergenOf(@NonNull Chip chip) {
        return Allergen.valueOf((String) chip.getTag());
    }

    private static void showDobPicker(@NonNull FragmentManager fragmentManager,
                                      @NonNull ViewClientProfileFormBinding form) {
        if (findDobPicker(fragmentManager) != null) return;   // already open

        // Only past dates can be picked, like the backend's @Past rule on dob.
        CalendarConstraints pastOnly = new CalendarConstraints.Builder()
                .setEnd(System.currentTimeMillis())
                .setValidator(DateValidatorPointBackward.now())
                .build();
        MaterialDatePicker.Builder<Long> builder = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.client_dob_picker_title)
                .setCalendarConstraints(pastOnly);
        // Open on the date already chosen, if any.
        String current = textOf(form.dobInput.getText());
        if (!current.isEmpty()) builder.setSelection(toPickerMillis(current));

        MaterialDatePicker<Long> picker = builder.build();
        listenToDobPicker(picker, form);
        picker.show(fragmentManager, DOB_PICKER_TAG);
    }

    /** The date picker if it's open, or null. Only this class shows it, always as a Long picker. */
    @Nullable
    @SuppressWarnings("unchecked")
    private static MaterialDatePicker<Long> findDobPicker(@NonNull FragmentManager fragmentManager) {
        return (MaterialDatePicker<Long>) fragmentManager.findFragmentByTag(DOB_PICKER_TAG);
    }

    private static void listenToDobPicker(@NonNull MaterialDatePicker<Long> picker,
                                          @NonNull ViewClientProfileFormBinding form) {
        picker.addOnPositiveButtonClickListener(selection ->
                form.dobInput.setText(fromPickerMillis(selection)));
    }

    /**
     * The picker works in milliseconds at midnight UTC of the chosen day. Reading them in UTC
     * gives back that same day, whatever the phone's time zone. LocalDate.toString() is yyyy-MM-dd,
     * the format the backend expects.
     */
    @NonNull
    private static String fromPickerMillis(long millis) {
        return Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString();
    }

    private static long toPickerMillis(@NonNull String date) {
        return LocalDate.parse(date).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
    }

    @NonNull
    private static String textOf(@Nullable CharSequence text) {
        return text == null ? "" : text.toString().trim();
    }
}
