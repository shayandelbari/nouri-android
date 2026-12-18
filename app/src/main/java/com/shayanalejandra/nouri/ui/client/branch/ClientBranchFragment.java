package com.shayanalejandra.nouri.ui.client.branch;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.bumptech.glide.Glide;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.FragmentClientBranchBinding;
import com.shayanalejandra.nouri.ui.client.cart.CartButton;
import com.shayanalejandra.nouri.ui.common.Toaster;

/**
 * A branch's page, for clients only (opened from a posting on Home, or a place in Favorites):
 * the restaurant and branch names, the branch's food with an Add button each, a heart to save the
 * branch to the favorites, and the cart button. Draws ClientBranchUiState and forwards taps to
 * ClientBranchViewModel.
 *
 * It's a screen of nav_client.xml, outside the tabs, so it covers the bottom menu; Back returns
 * to the tab it was opened from.
 */
public class ClientBranchFragment extends Fragment {

    /** Arguments. Same names as the arguments in nav_client.xml. */
    static final String ARG_BRANCH_ID = "branchId";
    static final String ARG_RESTAURANT_NAME = "restaurantName";
    static final String ARG_BRANCH_NAME = "branchName";
    static final String ARG_LOGO_URL = "logoUrl";

    private FragmentClientBranchBinding binding;
    private ClientBranchViewModel viewModel;
    private PostingAdapter adapter;

    public ClientBranchFragment() {
        super(R.layout.fragment_client_branch);
    }

    /**
     * The arguments to open this page with. The names and logo are only for the header while the
     * branch loads (the page loads the branch itself); null when they aren't known.
     */
    @NonNull
    public static Bundle args(@NonNull String branchId, @Nullable String restaurantName,
                              @Nullable String branchName, @Nullable String logoUrl) {
        Bundle args = new Bundle();
        args.putString(ARG_BRANCH_ID, branchId);
        args.putString(ARG_RESTAURANT_NAME, restaurantName);
        args.putString(ARG_BRANCH_NAME, branchName);
        args.putString(ARG_LOGO_URL, logoUrl);
        return args;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentClientBranchBinding.bind(view);
        Bundle args = requireArguments();
        String logoUrl = args.getString(ARG_LOGO_URL);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        ClientBranchViewModel.Factory factory = new ClientBranchViewModel.Factory(
                args.getString(ARG_BRANCH_ID, ""), args.getString(ARG_RESTAURANT_NAME),
                args.getString(ARG_BRANCH_NAME), logoUrl,
                container.getClientRepository(), container.getBranchRepository(),
                container.getPostingRepository(), container.getFavoriteRepository(),
                container.getCartRepository());
        viewModel = new ViewModelProvider(this, factory).get(ClientBranchViewModel.class);

        // Same as the restaurant logos elsewhere: Glide loads it; null shows the placeholder.
        Glide.with(binding.logo)
                .load(logoUrl)
                .placeholder(R.drawable.bg_logo_placeholder)
                .into(binding.logo);

        // User actions → ViewModel (or straight to another screen when there's no logic).
        binding.backButton.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        binding.favoriteButton.setOnClickListener(v -> viewModel.toggleFavorite());
        binding.cartButton.cartIcon.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_client_branch_to_cart));
        // Add on each row; no OnOpen: every row is this branch's.
        adapter = new PostingAdapter(item -> viewModel.addToCart(item), null);
        binding.postingList.setAdapter(adapter);

        // State → screen
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);

        // Shown again (e.g. back from the cart): refresh the cart and the heart.
        viewModel.start();
    }

    private void render(ClientBranchUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);

        binding.restaurantName.setText(state.restaurantName == null
                ? getString(R.string.client_branch_title) : state.restaurantName);
        binding.branchName.setVisibility(state.branchName == null ? View.GONE : View.VISIBLE);
        binding.branchName.setText(state.branchName);

        binding.favoriteButton.setIconResource(state.favorite ? R.drawable.ic_heart_filled : R.drawable.ic_heart);
        binding.favoriteButton.setContentDescription(getString(state.favorite
                ? R.string.action_remove_favorite : R.string.action_add_favorite));

        adapter.submitList(state.postings);
        binding.emptyText.setVisibility(state.emptyText == null ? View.GONE : View.VISIBLE);
        if (state.emptyText != null) binding.emptyText.setText(state.emptyText);

        CartButton.render(binding.cartButton, state.cartCount);

        if (state.askReplaceCart) {
            viewModel.onReplaceCartAsked();
            askReplaceCart();
        }
        if (state.message != null) {
            Toaster.show(binding.getRoot(), state.message);
            viewModel.onMessageShown();
        }
    }

    /** The cart holds another branch's food: one cart = one pickup place, so ask before emptying it. */
    private void askReplaceCart() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.client_cart_replace_title)
                .setMessage(R.string.client_cart_replace_message)
                .setNegativeButton(R.string.client_cart_replace_keep, (dialog, which) -> viewModel.keepCart())
                .setPositiveButton(R.string.client_cart_replace_confirm, (dialog, which) -> viewModel.replaceCart())
                .setOnCancelListener(dialog -> viewModel.keepCart())
                .show();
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
