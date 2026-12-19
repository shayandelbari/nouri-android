package com.shayanalejandra.nouri.ui.client.cart;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.BuildConfig;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.order.PickupLimit;
import com.shayanalejandra.nouri.data.order.TransactionStatus;
import com.shayanalejandra.nouri.databinding.FragmentClientCartBinding;
import com.shayanalejandra.nouri.ui.client.shell.ClientShellFragment;
import com.shayanalejandra.nouri.ui.common.Formats;
import com.shayanalejandra.nouri.ui.common.Toaster;
import com.shayanalejandra.nouri.ui.common.UiMessage;
import com.stripe.android.paymentsheet.PaymentSheet;
import com.stripe.android.paymentsheet.PaymentSheetResult;

/**
 * The client's cart (opened with the cart button on Home or a branch page): its food with
 * quantities, the subtotal and Checkout. After checkout it shows the order: Pay (Stripe's payment
 * sheet) or Cancel while it waits for payment. Once paid, it opens the Orders tab (pickup code).
 * Draws ClientCartUiState and forwards taps to ClientCartViewModel.
 */
public class ClientCartFragment extends Fragment {

    private FragmentClientCartBinding binding;
    private ClientCartViewModel viewModel;
    private CartLineAdapter adapter;
    /** Stripe's payment screen. Created in onCreate: it has to be registered before the screen starts. */
    private PaymentSheet paymentSheet;

    public ClientCartFragment() {
        super(R.layout.fragment_client_cart);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Stripe reports how the sheet ended here; the ViewModel decides what it means for the order.
        paymentSheet = new PaymentSheet.Builder(this::onPaymentSheetResult).build(this);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentClientCartBinding.bind(view);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        ClientCartViewModel.Factory factory = new ClientCartViewModel.Factory(
                container.getCartRepository(), container.getTransactionRepository(),
                container.getBranchRepository());
        viewModel = new ViewModelProvider(this, factory).get(ClientCartViewModel.class);

        // User actions → ViewModel (or straight to another screen when there's no logic).
        binding.backButton.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        adapter = new CartLineAdapter(new CartLineAdapter.Actions() {
            @Override
            public void increase(@NonNull CartLineItem line) {
                viewModel.increase(line);
            }

            @Override
            public void decrease(@NonNull CartLineItem line) {
                viewModel.decrease(line);
            }

            @Override
            public void remove(@NonNull CartLineItem line) {
                viewModel.remove(line);
            }
        });
        binding.lineList.setAdapter(adapter);
        binding.clearButton.setOnClickListener(v -> confirmClear());
        binding.checkoutButton.setOnClickListener(v -> viewModel.checkout());
        binding.payButton.setOnClickListener(v -> viewModel.pay());
        binding.cancelOrderButton.setOnClickListener(v -> confirmCancelOrder());
        binding.doneButton.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        // State → screen
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);

        // Shown again: load the latest order and cart.
        viewModel.start();

        // The unpaid order may have been cancelled: not paid in time, or by the restaurant.
        container.getLiveUpdates().observe(getViewLifecycleOwner(), viewModel::start);
    }

    private void render(ClientCartUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);

        renderOrder(state.order, state.loading);

        // The cart
        adapter.submitList(state.lines);
        binding.emptyText.setVisibility(state.cartEmpty && state.order == null ? View.VISIBLE : View.GONE);
        boolean hasLines = !state.lines.isEmpty();
        binding.place.setVisibility(hasLines && state.restaurantName != null ? View.VISIBLE : View.GONE);
        if (state.restaurantName != null) {
            binding.place.setText(state.branchName == null
                    ? getString(R.string.client_cart_place_restaurant, state.restaurantName)
                    : getString(R.string.client_cart_place, state.restaurantName, state.branchName));
        }
        binding.cartFooter.setVisibility(hasLines ? View.VISIBLE : View.GONE);
        binding.subtotal.setText(Formats.price(state.subtotal));
        binding.clearButton.setEnabled(!state.loading);
        // Only one order at a time: no checkout while one is open.
        binding.checkoutButton.setEnabled(!state.loading && state.subtotal > 0 && state.order == null);

        if (state.paymentClientSecret != null) {
            viewModel.onPaymentSheetShown();
            presentPaymentSheet(state.paymentClientSecret);
        }
        if (state.message != null) {
            Toaster.show(binding.getRoot(), state.message);
            viewModel.onMessageShown();
        }
        // Last: it leaves this screen. The toast above stays, it belongs to the Activity.
        if (state.openOrders) {
            viewModel.onOpenOrdersHandled();
            openOrders();
        }
    }

    /**
     * After a payment: back to the shell (the cart may have been opened from Home or a branch
     * page), and the shell switches to the Orders tab. The shell is asked through its back stack
     * entry's SavedStateHandle, Navigation's way of handing a result to an earlier screen.
     */
    private void openOrders() {
        NavController navController = NavHostFragment.findNavController(this);
        navController.getBackStackEntry(R.id.clientShellFragment).getSavedStateHandle()
                .set(ClientShellFragment.OPEN_ORDERS, true);
        navController.popBackStack(R.id.clientShellFragment, false);
    }

    /** The order card: waiting for payment (Pay / Cancel) or paid (pickup code, Done). */
    private void renderOrder(@Nullable OrderSummary order, boolean loading) {
        binding.orderCard.setVisibility(order == null ? View.GONE : View.VISIBLE);
        if (order == null) return;

        boolean paid = order.status == TransactionStatus.PAID;
        binding.orderTitle.setText(paid ? R.string.client_order_paid_title : R.string.client_order_pending_title);
        if (order.restaurantName == null || order.branchName == null) {
            binding.orderPlace.setText(order.restaurantName == null ? order.branchName : order.restaurantName);
        } else {
            binding.orderPlace.setText(getString(R.string.client_order_place, order.restaurantName, order.branchName));
        }
        binding.orderTotals.setText(getString(R.string.client_order_totals,
                Formats.price(order.subtotal), Formats.price(order.taxesAndFees), Formats.price(order.total)));

        // The pickup code only matters once it's paid: that's what the client shows at the restaurant.
        binding.pickupCode.setVisibility(paid && order.pickupCode != null ? View.VISIBLE : View.GONE);
        binding.pickupCode.setText(getString(R.string.client_order_pickup_code, order.pickupCode));
        // Paid: the pickup time the server set at payment (30 minutes to pick up, or less).
        // Not paid: only a heads-up when there's less than 30 minutes left, and why.
        String pickupTime = Formats.time(order.pickupEnd);
        String pickupText = null;
        if (pickupTime != null && paid) {
            pickupText = getString(R.string.client_order_pickup_by, pickupTime);
        } else if (pickupTime != null && order.shortPickup != null) {
            pickupText = getString(order.shortPickup == PickupLimit.BRANCH_CLOSING
                    ? R.string.client_order_heads_up_closing : R.string.client_order_heads_up_expiry, pickupTime);
        }
        binding.pickupBy.setVisibility(pickupText == null ? View.GONE : View.VISIBLE);
        binding.pickupBy.setText(pickupText);

        binding.payButton.setVisibility(paid ? View.GONE : View.VISIBLE);
        binding.cancelOrderButton.setVisibility(paid ? View.GONE : View.VISIBLE);
        binding.doneButton.setVisibility(paid ? View.VISIBLE : View.GONE);
        binding.payButton.setEnabled(!loading);
        binding.cancelOrderButton.setEnabled(!loading);
    }

    /** Opens Stripe's payment sheet for the order. It needs the publishable key (see app/build.gradle.kts). */
    private void presentPaymentSheet(@NonNull String clientSecret) {
        if (BuildConfig.STRIPE_PUBLISHABLE_KEY.isEmpty()) {
            Toaster.show(binding.getRoot(), UiMessage.error(R.string.client_payment_not_configured));
            return;
        }
        // The name shown on the sheet (and on card statements for some payment methods).
        PaymentSheet.Configuration configuration =
                new PaymentSheet.Configuration.Builder(getString(R.string.app_name)).build();
        paymentSheet.presentWithPaymentIntent(clientSecret, configuration);
    }

    /** Stripe's result → the ViewModel's PaymentOutcome, so the ViewModel doesn't depend on Stripe. */
    private void onPaymentSheetResult(@NonNull PaymentSheetResult result) {
        if (result instanceof PaymentSheetResult.Completed) {
            viewModel.onPaymentResult(ClientCartViewModel.PaymentOutcome.COMPLETED);
        } else if (result instanceof PaymentSheetResult.Canceled) {
            viewModel.onPaymentResult(ClientCartViewModel.PaymentOutcome.CANCELED);
        } else {
            viewModel.onPaymentResult(ClientCartViewModel.PaymentOutcome.FAILED);
        }
    }

    private void confirmClear() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.client_cart_clear_title)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.client_cart_clear_confirm, (dialog, which) -> viewModel.clearCart())
                .show();
    }

    /** Cancelling gives the food back to the restaurant, so ask first. */
    private void confirmCancelOrder() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.client_order_cancel_title)
                .setMessage(R.string.client_order_cancel_message)
                .setNegativeButton(R.string.client_order_cancel_keep, null)
                .setPositiveButton(R.string.client_order_cancel_confirm, (dialog, which) -> viewModel.cancelOrder())
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // The adapter holds views of this layout; let both go with it.
        binding.lineList.setAdapter(null);
        binding = null;
        adapter = null;
    }
}
