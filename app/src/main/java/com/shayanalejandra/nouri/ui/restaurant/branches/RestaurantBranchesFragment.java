package com.shayanalejandra.nouri.ui.restaurant.branches;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.Navigation;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.restaurant.BranchStatus;
import com.shayanalejandra.nouri.databinding.FragmentRestaurantBranchesBinding;
import com.shayanalejandra.nouri.ui.common.Toaster;

/**
 * The Branches tab: the places where the restaurant's food is picked up, with a button to add one.
 * It's the only place where a branch is paused, closed or reopened; the rest happens on its own page.
 * Draws RestaurantBranchesUiState and forwards what the user does to RestaurantBranchesViewModel.
 */
public class RestaurantBranchesFragment extends Fragment {

    private FragmentRestaurantBranchesBinding binding;
    private RestaurantBranchesViewModel viewModel;
    private RestaurantBranchAdapter adapter;

    public RestaurantBranchesFragment() {
        super(R.layout.fragment_restaurant_branches);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentRestaurantBranchesBinding.bind(view);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        viewModel = new ViewModelProvider(this,
                new RestaurantBranchesViewModel.Factory(container.getBranchRepository()))
                .get(RestaurantBranchesViewModel.class);

        adapter = new RestaurantBranchAdapter(new RestaurantBranchAdapter.Actions() {
            @Override
            public void open(@NonNull RestaurantBranchItem item) {
                openScreen(R.id.action_restaurant_shell_to_branch, RestaurantBranchFragment.args(item.id));
            }

            @Override
            public void setStatus(@NonNull RestaurantBranchItem item, @NonNull BranchStatus status) {
                if (status == BranchStatus.CLOSED) confirmClose(item);
                else viewModel.setStatus(item, status);
            }
        });
        binding.branchList.setAdapter(adapter);
        binding.addButton.setOnClickListener(v ->
                openScreen(R.id.action_restaurant_shell_to_branch_form, RestaurantBranchFormFragment.args(null)));

        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
    }

    /** Also runs when the user comes back from adding or editing a branch. */
    @Override
    public void onStart() {
        super.onStart();
        viewModel.load();
    }

    /** These screens cover the bottom menu, so they're opened by the app's main NavController. */
    private void openScreen(int action, @NonNull Bundle args) {
        NavController main = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment);
        // A second, very quick tap: the first one is already opening a screen.
        NavDestination current = main.getCurrentDestination();
        if (current != null && current.getId() == R.id.restaurantShellFragment) main.navigate(action, args);
    }

    /** It can be reopened, but clients stop seeing the branch, so ask first. */
    private void confirmClose(@NonNull RestaurantBranchItem item) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.restaurant_branch_close_title, item.name))
                .setMessage(R.string.restaurant_branch_close_message)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.restaurant_branch_close_confirm, (dialog, which) ->
                        viewModel.setStatus(item, BranchStatus.CLOSED))
                .show();
    }

    private void render(RestaurantBranchesUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        adapter.submitList(state.branches);
        binding.emptyText.setVisibility(state.empty ? View.VISIBLE : View.GONE);

        if (state.message != null) {
            Toaster.show(binding.getRoot(), state.message);
            viewModel.onMessageShown();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // The adapter holds views of this layout; let both go with it.
        binding.branchList.setAdapter(null);
        binding = null;
        adapter = null;
    }
}
