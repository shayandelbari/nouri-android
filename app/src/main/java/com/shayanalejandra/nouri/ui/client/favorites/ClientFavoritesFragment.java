package com.shayanalejandra.nouri.ui.client.favorites;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.FragmentClientFavoritesBinding;
import com.shayanalejandra.nouri.ui.client.branch.ClientBranchFragment;
import com.shayanalejandra.nouri.ui.common.Toaster;

/**
 * Client Favorites tab (heart in the bottom menu): the client's favorite places, each with a
 * heart button to remove it; tapping a place opens that branch's page.
 * Draws ClientFavoritesUiState and forwards taps to ClientFavoritesViewModel.
 */
public class ClientFavoritesFragment extends Fragment {

    private FragmentClientFavoritesBinding binding;
    private ClientFavoritesViewModel viewModel;
    private FavoriteAdapter adapter;

    public ClientFavoritesFragment() {
        super(R.layout.fragment_client_favorites);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentClientFavoritesBinding.bind(view);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        viewModel = new ViewModelProvider(this,
                new ClientFavoritesViewModel.Factory(container.getFavoriteRepository()))
                .get(ClientFavoritesViewModel.class);

        // User actions → ViewModel: the heart on a row removes that favorite; a tap opens the place.
        adapter = new FavoriteAdapter(item -> viewModel.removeFavorite(item), this::openBranch);
        binding.favoriteList.setAdapter(adapter);

        // State → screen
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);

        // Shown again (e.g. after switching tabs): load the latest list.
        viewModel.loadFavorites();
    }

    /**
     * Opens this branch's page. It's a screen of the app's main NavController (nav_client.xml),
     * like from the Home tab, so it covers the bottom menu. No logo here (null): the page shows
     * the placeholder.
     */
    private void openBranch(@NonNull FavoriteListItem item) {
        Navigation.findNavController(requireActivity(), R.id.nav_host_fragment).navigate(
                R.id.action_client_shell_to_branch,
                ClientBranchFragment.args(item.branchId, item.restaurantName, item.branchName, null));
    }

    private void render(ClientFavoritesUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        adapter.submitList(state.favorites);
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
        binding.favoriteList.setAdapter(null);
        binding = null;
        adapter = null;
    }
}
