package com.shayanalejandra.nouri.ui.restaurant.branches;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.fragment.NavHostFragment;

import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.databinding.FragmentRestaurantBranchBinding;
import com.shayanalejandra.nouri.databinding.ItemRestaurantBranchHoursBinding;
import com.shayanalejandra.nouri.ui.common.Toaster;

import java.time.DayOfWeek;

/**
 * One branch: its address, phone and opening hours, with a button to edit them.
 * Draws RestaurantBranchUiState and forwards what the user does to RestaurantBranchViewModel.
 * Its orders and postings aren't here: they're in their own tabs, which show the branch of each.
 */
public class RestaurantBranchFragment extends Fragment {

    /** Same name as the argument in nav_restaurant.xml. */
    private static final String ARG_BRANCH_ID = "branchId";

    private FragmentRestaurantBranchBinding binding;
    private RestaurantBranchViewModel viewModel;

    public RestaurantBranchFragment() {
        super(R.layout.fragment_restaurant_branch);
    }

    /** The arguments to open this page with. */
    @NonNull
    public static Bundle args(@NonNull String branchId) {
        Bundle args = new Bundle();
        args.putString(ARG_BRANCH_ID, branchId);
        return args;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentRestaurantBranchBinding.bind(view);
        String branchId = requireArguments().getString(ARG_BRANCH_ID, "");

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        viewModel = new ViewModelProvider(this,
                new RestaurantBranchViewModel.Factory(container.getBranchRepository(), branchId))
                .get(RestaurantBranchViewModel.class);

        binding.backButton.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        binding.editButton.setOnClickListener(v -> edit(branchId));

        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
    }

    /** Also runs when the user comes back from editing: load the latest version. */
    @Override
    public void onStart() {
        super.onStart();
        viewModel.load();
    }

    private void edit(@NonNull String branchId) {
        NavController nav = NavHostFragment.findNavController(this);
        // A second, very quick tap: the first one is already opening the form.
        NavDestination current = nav.getCurrentDestination();
        if (current == null || current.getId() != R.id.restaurantBranchFragment) return;
        nav.navigate(R.id.action_restaurant_branch_to_form, RestaurantBranchFormFragment.args(branchId));
    }

    private void render(RestaurantBranchUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        binding.content.setVisibility(state.branch == null ? View.GONE : View.VISIBLE);
        if (state.branch != null) renderBranch(state.branch);

        if (state.message != null) {
            Toaster.show(binding.getRoot(), state.message);
            viewModel.onMessageShown();
        }
    }

    private void renderBranch(@NonNull BranchResponse branch) {
        binding.title.setText(branch.getName());
        binding.status.setVisibility(branch.getStatus() == null ? View.GONE : View.VISIBLE);
        if (branch.getStatus() != null) {
            binding.status.setText(BranchTexts.status(branch.getStatus()));
            binding.status.setTextColor(ContextCompat.getColor(requireContext(),
                    BranchTexts.statusColor(branch.getStatus())));
        }
        binding.address.setText(branch.getLocation() == null ? null : branch.getLocation().getAddress());
        String phone = branch.getPhone();
        binding.phone.setText(phone == null || phone.isEmpty()
                ? getString(R.string.restaurant_branch_no_phone) : phone);

        // Seven short lines that rarely change: drawn again each time, so no RecyclerView.
        binding.hoursList.removeAllViews();
        for (DayOfWeek day : DayOfWeek.values()) {
            ItemRestaurantBranchHoursBinding line = ItemRestaurantBranchHoursBinding.inflate(
                    getLayoutInflater(), binding.hoursList, true);
            String hours = BranchTexts.hoursOn(branch, day);
            line.day.setText(BranchTexts.dayName(day));
            line.hours.setText(hours == null ? getString(R.string.restaurant_branch_day_closed) : hours);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
