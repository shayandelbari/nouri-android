package com.shayanalejandra.nouri.ui.restaurant.postings;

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
import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.databinding.FragmentRestaurantPostingsBinding;
import com.shayanalejandra.nouri.ui.common.Toaster;

import java.util.List;

/**
 * The restaurant's Postings tab: the food on sale at every branch, or the drafts, and the button to
 * post more. A posting belongs to one branch, so that button asks which one when several are open.
 * Draws RestaurantPostingsUiState and forwards what the user does to RestaurantPostingsViewModel.
 */
public class RestaurantPostingsFragment extends Fragment {

    private FragmentRestaurantPostingsBinding binding;
    private RestaurantPostingsViewModel viewModel;
    private RestaurantPostingAdapter adapter;

    public RestaurantPostingsFragment() {
        super(R.layout.fragment_restaurant_postings);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentRestaurantPostingsBinding.bind(view);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        viewModel = new ViewModelProvider(this, new RestaurantPostingsViewModel.Factory(
                container.getPostingRepository(), container.getFoodItemRepository(), container.getBranchRepository()))
                .get(RestaurantPostingsViewModel.class);

        // User actions → ViewModel, or the form
        binding.newButton.setOnClickListener(v -> newPosting());
        binding.listSwitch.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) viewModel.showDrafts(checkedId == R.id.drafts_button);
        });
        adapter = new RestaurantPostingAdapter(new RestaurantPostingAdapter.Actions() {
            @Override
            public void edit(@NonNull RestaurantPostingItem item) {
                openForm(item.branchId, item.id);
            }

            @Override
            public void publish(@NonNull RestaurantPostingItem item) {
                viewModel.publish(item);
            }

            @Override
            public void cancel(@NonNull RestaurantPostingItem item) {
                confirmCancel(item);
            }
        });
        binding.postingList.setAdapter(adapter);

        // State → screen
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);

        container.getLiveUpdates().observe(getViewLifecycleOwner(), viewModel::load);
    }

    /** Also runs when the user comes back from the form. */
    @Override
    public void onStart() {
        super.onStart();
        viewModel.load();
    }

    private void newPosting() {
        List<BranchResponse> branches = viewModel.openBranches();
        if (branches.isEmpty()) return;   // the ViewModel said why
        if (branches.size() == 1) {
            openForm(branches.get(0).getId(), null);
            return;
        }
        String[] names = new String[branches.size()];
        for (int i = 0; i < names.length; i++) {
            String name = branches.get(i).getName();
            names[i] = name == null ? "" : name;
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.restaurant_posting_choose_branch)
                .setItems(names, (dialog, which) -> openForm(branches.get(which).getId(), null))
                .show();
    }

    /** The form covers the bottom menu, so it's opened by the app's main NavController. */
    private void openForm(@NonNull String branchId, @Nullable String postingId) {
        NavController main = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment);
        // A second, very quick tap: the first one is already opening the form.
        NavDestination current = main.getCurrentDestination();
        if (current == null || current.getId() != R.id.restaurantShellFragment) return;
        main.navigate(R.id.action_restaurant_shell_to_posting_form,
                RestaurantPostingFormFragment.args(branchId, postingId));
    }

    /** Neither can be undone, so ask first. */
    private void confirmCancel(@NonNull RestaurantPostingItem item) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(item.draft ? R.string.restaurant_posting_discard_title : R.string.restaurant_posting_cancel_title)
                .setMessage(item.draft
                        ? R.string.restaurant_posting_discard_message : R.string.restaurant_posting_cancel_message)
                .setNegativeButton(R.string.restaurant_posting_keep, null)
                .setPositiveButton(item.draft ? R.string.action_discard_draft : R.string.action_cancel_posting,
                        (dialog, which) -> viewModel.cancel(item))
                .show();
    }

    private void render(RestaurantPostingsUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        binding.listSwitch.check(state.showDrafts ? R.id.drafts_button : R.id.on_sale_button);
        binding.draftsButton.setText(state.draftCount == 0
                ? getString(R.string.restaurant_postings_drafts)
                : getString(R.string.restaurant_postings_drafts_count, state.draftCount));
        adapter.submitList(state.postings);
        binding.emptyText.setVisibility(state.empty ? View.VISIBLE : View.GONE);
        binding.emptyText.setText(state.showDrafts
                ? R.string.restaurant_postings_drafts_empty : R.string.restaurant_postings_on_sale_empty);

        if (state.message != null) {
            Toaster.show(binding.getRoot(), state.message);
            viewModel.onMessageShown();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // The adapter holds views of this layout; let both go with it.
        binding.postingList.setAdapter(null);
        binding = null;
        adapter = null;
    }
}
