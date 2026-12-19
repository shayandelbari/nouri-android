package com.shayanalejandra.nouri.ui.restaurant.orders;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.Navigation;

import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.FragmentRestaurantOrdersBinding;
import com.shayanalejandra.nouri.ui.common.Ticker;
import com.shayanalejandra.nouri.ui.common.Toaster;

/**
 * The restaurant's Orders tab, the first one: the orders waiting for pickup at every branch, or the
 * past ones. It stays up to date by itself while it's open (LiveUpdates). Tapping an order opens its page.
 * Draws RestaurantOrdersUiState and forwards what the user does to RestaurantOrdersViewModel.
 */
public class RestaurantOrdersFragment extends Fragment {

    /** How often the minutes left are worked out again. No request: only the text changes. */
    private static final long TICK_MS = 10_000;

    private FragmentRestaurantOrdersBinding binding;
    private RestaurantOrdersViewModel viewModel;
    private RestaurantOrderAdapter adapter;

    public RestaurantOrdersFragment() {
        super(R.layout.fragment_restaurant_orders);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentRestaurantOrdersBinding.bind(view);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        viewModel = new ViewModelProvider(this,
                new RestaurantOrdersViewModel.Factory(container.getTransactionRepository()))
                .get(RestaurantOrdersViewModel.class);

        // User actions → ViewModel, or the order's page
        binding.listSwitch.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) viewModel.showPast(checkedId == R.id.past_button);
        });
        adapter = new RestaurantOrderAdapter(item -> openOrder(item.id));
        binding.orderList.setAdapter(adapter);

        // State → screen
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);

        container.getLiveUpdates().observe(getViewLifecycleOwner(), viewModel::load);
        Ticker.start(getViewLifecycleOwner(), TICK_MS, viewModel::tick);
    }

    /** Also runs when the user comes back to the app: load the latest list. */
    @Override
    public void onStart() {
        super.onStart();
        viewModel.load();
    }

    /** The order's page covers the bottom menu, so it's opened by the app's main NavController. */
    private void openOrder(@NonNull String orderId) {
        NavController main = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment);
        // A second, very quick tap: the first one is already opening a page.
        NavDestination current = main.getCurrentDestination();
        if (current == null || current.getId() != R.id.restaurantShellFragment) return;
        main.navigate(R.id.action_restaurant_shell_to_order, RestaurantOrderFragment.args(orderId));
    }

    private void render(RestaurantOrdersUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        binding.listSwitch.check(state.showPast ? R.id.past_button : R.id.waiting_button);
        binding.waitingButton.setText(state.waitingCount == 0
                ? getString(R.string.restaurant_orders_waiting)
                : getString(R.string.restaurant_orders_waiting_count, state.waitingCount));
        adapter.submitList(state.orders);
        binding.emptyText.setVisibility(state.empty ? View.VISIBLE : View.GONE);
        binding.emptyText.setText(state.showPast
                ? R.string.restaurant_orders_past_empty : R.string.restaurant_orders_waiting_empty);

        if (state.message != null) {
            Toaster.show(binding.getRoot(), state.message);
            viewModel.onMessageShown();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // The adapter holds views of this layout; let both go with it.
        binding.orderList.setAdapter(null);
        binding = null;
        adapter = null;
    }
}
