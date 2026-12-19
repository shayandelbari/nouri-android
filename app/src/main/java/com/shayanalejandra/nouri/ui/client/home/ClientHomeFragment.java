package com.shayanalejandra.nouri.ui.client.home;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.FragmentClientHomeBinding;
import com.shayanalejandra.nouri.ui.client.branch.ClientBranchFragment;
import com.shayanalejandra.nouri.ui.client.branch.PostingAdapter;
import com.shayanalejandra.nouri.ui.client.cart.CartButton;
import com.shayanalejandra.nouri.ui.common.Toaster;
import com.shayanalejandra.nouri.ui.notification.NotificationButton;

/**
 * The client Home tab, the first thing a client sees: "Hi, {name}", the bell (notifications) and
 * cart buttons, a search field and today's food from every branch with when each place closes
 * (tap one to open the branch selling it).
 * Draws ClientHomeUiState and forwards user actions to ClientHomeViewModel.
 */
public class ClientHomeFragment extends Fragment {

    private FragmentClientHomeBinding binding;
    private ClientHomeViewModel viewModel;
    private PostingAdapter adapter;

    public ClientHomeFragment() {
        super(R.layout.fragment_client_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentClientHomeBinding.bind(view);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        ClientHomeViewModel.Factory factory = new ClientHomeViewModel.Factory(
                container.getClientRepository(), container.getRestaurantRepository(),
                container.getPostingRepository(), container.getCartRepository(),
                container.getBranchRepository(), container.getNotificationRepository());
        viewModel = new ViewModelProvider(this, factory).get(ClientHomeViewModel.class);

        // The branch page and the cart cover the bottom menu, so they're screens of the app's
        // main NavController (nav_client.xml), not of the tabs'. Its current screen is ClientShellFragment.
        // No Add button here (null): adding happens on the branch page.
        adapter = new PostingAdapter(null, item -> mainNavController().navigate(
                R.id.action_client_shell_to_branch,
                ClientBranchFragment.args(item.branchId, item.restaurantName, item.branchName, item.logoUrl)));
        binding.postingList.setAdapter(adapter);
        binding.cartButton.cartIcon.setOnClickListener(v ->
                mainNavController().navigate(R.id.action_client_shell_to_cart));
        binding.notificationButton.notificationIcon.setOnClickListener(v ->
                mainNavController().navigate(R.id.action_client_shell_to_notifications));

        // User actions → ViewModel. Every change in the search field filters the list.
        binding.searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                viewModel.setQuery(s.toString());
            }
        });

        // State → screen
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);

        // Shown again (e.g. back from a branch or the Profile tab): refresh the name, food, cart and bell.
        viewModel.refresh();

        // Something new happened: the bell's count, and maybe new food.
        ((NouriApplication) requireActivity().getApplication()).getContainer()
                .getLiveUpdates().observe(getViewLifecycleOwner(), viewModel::refresh);
    }

    private void render(ClientHomeUiState state) {
        binding.greeting.setText(state.name == null || state.name.isEmpty()
                ? getString(R.string.client_home_greeting_no_name)
                : getString(R.string.client_home_greeting, state.name));
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        CartButton.render(binding.cartButton, state.cartCount);
        NotificationButton.render(binding.notificationButton, state.unreadCount);

        adapter.submitList(state.postings);
        binding.emptyText.setVisibility(state.emptyText == null ? View.GONE : View.VISIBLE);
        if (state.emptyText != null) binding.emptyText.setText(state.emptyText);

        if (state.message != null) {
            Toaster.show(binding.getRoot(), state.message);
            viewModel.onMessageShown();
        }
    }

    /** The app's main NavController (activity_main.xml), the one that holds the client shell. */
    private NavController mainNavController() {
        return Navigation.findNavController(requireActivity(), R.id.nav_host_fragment);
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
