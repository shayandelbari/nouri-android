package com.shayanalejandra.nouri.ui.restaurant.branches;

import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.databinding.FragmentRestaurantBranchFormBinding;
import com.shayanalejandra.nouri.databinding.ItemRestaurantDayHoursBinding;
import com.shayanalejandra.nouri.ui.common.Formats;
import com.shayanalejandra.nouri.ui.common.Toaster;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Adds a branch, or edits one: its address, phone and opening hours. There's no name to type: the
 * server names a branch after its neighbourhood.
 * Draws RestaurantBranchFormUiState and forwards what the user does to RestaurantBranchFormViewModel.
 */
public class RestaurantBranchFormFragment extends Fragment {

    /** Same name as the argument in nav_restaurant.xml. */
    private static final String ARG_BRANCH_ID = "branchId";
    /** Finds the time picker again after a rotation (Android recreates it, but not our listener). */
    private static final String TIME_PICKER_TAG = "branch_time_picker";

    private FragmentRestaurantBranchFormBinding binding;
    private RestaurantBranchFormViewModel viewModel;
    /** The seven rows, Monday first, in the same order as the state's hours. */
    private List<ItemRestaurantDayHoursBinding> dayRows;

    public RestaurantBranchFormFragment() {
        super(R.layout.fragment_restaurant_branch_form);
    }

    /** The arguments to open this form with. @param branchId the branch to edit, or null to add one. */
    @NonNull
    public static Bundle args(@Nullable String branchId) {
        Bundle args = new Bundle();
        args.putString(ARG_BRANCH_ID, branchId);
        return args;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentRestaurantBranchFormBinding.bind(view);
        String branchId = requireArguments().getString(ARG_BRANCH_ID);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        viewModel = new ViewModelProvider(this,
                new RestaurantBranchFormViewModel.Factory(container.getBranchRepository(), branchId))
                .get(RestaurantBranchFormViewModel.class);

        binding.title.setText(branchId == null ? R.string.restaurant_branch_add_title : R.string.restaurant_branch_edit_title);
        binding.saveButton.setText(branchId == null ? R.string.restaurant_branch_add : R.string.action_save_profile);
        addDayRows();

        // User actions → ViewModel
        binding.backButton.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        binding.saveButton.setOnClickListener(v -> viewModel.save(
                textOf(binding.addressInput.getText()), textOf(binding.phoneInput.getText())));
        MaterialTimePicker openPicker =
                (MaterialTimePicker) getChildFragmentManager().findFragmentByTag(TIME_PICKER_TAG);
        if (openPicker != null) listenTo(openPicker);

        // State → screen
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
    }

    private void addDayRows() {
        dayRows = new ArrayList<>(7);
        for (DayOfWeek day : DayOfWeek.values()) {
            ItemRestaurantDayHoursBinding row = ItemRestaurantDayHoursBinding.inflate(
                    getLayoutInflater(), binding.dayList, true);
            String name = BranchTexts.dayName(day);
            row.openSwitch.setText(name);
            row.openSwitch.setOnCheckedChangeListener((v, checked) -> viewModel.setOpen(day, checked));
            row.opensButton.setOnClickListener(v -> pickTime(day, true));
            row.closesButton.setOnClickListener(v -> pickTime(day, false));
            dayRows.add(row);
        }
    }

    private void pickTime(@NonNull DayOfWeek day, boolean opening) {
        if (getChildFragmentManager().findFragmentByTag(TIME_PICKER_TAG) != null) return;   // already open
        LocalTime time = viewModel.startPicking(day, opening);
        MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTitleText(getString(opening
                        ? R.string.restaurant_branch_opens_at : R.string.restaurant_branch_closes_at,
                        BranchTexts.dayName(day)))
                .setTimeFormat(DateFormat.is24HourFormat(requireContext()) ? TimeFormat.CLOCK_24H : TimeFormat.CLOCK_12H)
                .setHour(time.getHour())
                .setMinute(time.getMinute())
                .build();
        listenTo(picker);
        picker.show(getChildFragmentManager(), TIME_PICKER_TAG);
    }

    private void listenTo(@NonNull MaterialTimePicker picker) {
        picker.addOnPositiveButtonClickListener(v ->
                viewModel.onTimePicked(LocalTime.of(picker.getHour(), picker.getMinute())));
    }

    private void render(RestaurantBranchFormUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        binding.saveButton.setEnabled(!state.loading);
        binding.addressLayout.setError(state.addressError == null ? null : state.addressError.textIn(requireContext()));

        for (int i = 0; i < dayRows.size(); i++) {
            ItemRestaurantDayHoursBinding row = dayRows.get(i);
            DayHours hours = state.hours.get(i);
            row.openSwitch.setChecked(hours.open);
            row.times.setVisibility(hours.open ? View.VISIBLE : View.GONE);
            row.closedText.setVisibility(hours.open ? View.GONE : View.VISIBLE);
            row.opensButton.setText(Formats.localTime(hours.opens));
            row.closesButton.setText(Formats.localTime(hours.closes));
            String name = BranchTexts.dayName(hours.day);
            row.opensButton.setContentDescription(getString(
                    R.string.restaurant_branch_opens_description, name, Formats.localTime(hours.opens)));
            row.closesButton.setContentDescription(getString(
                    R.string.restaurant_branch_closes_description, name, Formats.localTime(hours.closes)));
        }

        if (state.prefill != null) {
            BranchResponse branch = state.prefill;
            viewModel.onPrefilled();
            binding.addressInput.setText(branch.getLocation() == null ? null : branch.getLocation().getAddress());
            binding.phoneInput.setText(branch.getPhone());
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

    @NonNull
    private static String textOf(@Nullable CharSequence text) {
        return text == null ? "" : text.toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        dayRows = null;
    }
}
