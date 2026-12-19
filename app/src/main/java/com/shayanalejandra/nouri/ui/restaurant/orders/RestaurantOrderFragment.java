package com.shayanalejandra.nouri.ui.restaurant.orders;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.order.TransactionStatus;
import com.shayanalejandra.nouri.data.remote.dto.TransactionResponse;
import com.shayanalejandra.nouri.databinding.DialogRestaurantCancelOrderBinding;
import com.shayanalejandra.nouri.databinding.FragmentRestaurantOrderBinding;
import com.shayanalejandra.nouri.databinding.ItemRestaurantOrderLineBinding;
import com.shayanalejandra.nouri.ui.common.Formats;
import com.shayanalejandra.nouri.ui.common.Ticker;
import com.shayanalejandra.nouri.ui.common.Toaster;

import java.util.ArrayList;
import java.util.List;

/**
 * One order, for the restaurant: until when it can be picked up and the client's code (the one thing
 * to do here, so it's first), what to hand over, and what happened so far. Opened from the Orders tab
 * or a "New order" notification; covers the bottom menu.
 * Draws RestaurantOrderUiState and forwards what the user does to RestaurantOrderViewModel.
 */
public class RestaurantOrderFragment extends Fragment {

    /** Same name as the argument in nav_restaurant.xml. */
    private static final String ARG_ORDER_ID = "orderId";
    /** How often the minutes left are worked out again. */
    private static final long TICK_MS = 10_000;

    private FragmentRestaurantOrderBinding binding;
    private RestaurantOrderViewModel viewModel;

    public RestaurantOrderFragment() {
        super(R.layout.fragment_restaurant_order);
    }

    /** The arguments to open this page with. */
    @NonNull
    public static Bundle args(@NonNull String orderId) {
        Bundle args = new Bundle();
        args.putString(ARG_ORDER_ID, orderId);
        return args;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentRestaurantOrderBinding.bind(view);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        viewModel = new ViewModelProvider(this, new RestaurantOrderViewModel.Factory(
                container.getTransactionRepository(), requireArguments().getString(ARG_ORDER_ID, "")))
                .get(RestaurantOrderViewModel.class);

        // User actions → ViewModel
        binding.backButton.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        binding.confirmButton.setOnClickListener(v -> confirmPickup());
        binding.codeInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_DONE) return false;
            confirmPickup();
            return true;
        });
        binding.cancelButton.setOnClickListener(v -> showCancelDialog());

        // State → screen
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);

        container.getLiveUpdates().observe(getViewLifecycleOwner(), viewModel::load);
        Ticker.start(getViewLifecycleOwner(), TICK_MS, this::renderTimeLeft);
    }

    /** Also runs when the user comes back to the app: load the latest version. */
    @Override
    public void onStart() {
        super.onStart();
        viewModel.load();
    }

    private void confirmPickup() {
        CharSequence code = binding.codeInput.getText();
        viewModel.confirmPickup(code == null ? "" : code.toString().trim());
    }

    /** Cancelling can't be undone, so it asks first, with the reason the client will read. */
    private void showCancelDialog() {
        TransactionResponse order = order();
        if (order == null) return;
        DialogRestaurantCancelOrderBinding form = DialogRestaurantCancelOrderBinding.inflate(getLayoutInflater());
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.restaurant_order_cancel_title)
                .setMessage(getString(R.string.restaurant_order_cancel_message, Formats.price(order.getTotal())))
                .setView(form.getRoot())
                .setNegativeButton(R.string.restaurant_order_cancel_keep, null)
                .setPositiveButton(R.string.restaurant_order_cancel_confirm, (dialog, which) -> {
                    CharSequence reason = form.reasonInput.getText();
                    viewModel.cancel(reason == null ? "" : reason.toString());
                })
                .show();
    }

    /** The order on screen, or null if it isn't loaded. */
    @Nullable
    private TransactionResponse order() {
        RestaurantOrderUiState state = viewModel.getState().getValue();
        return state == null ? null : state.order;
    }

    private void render(RestaurantOrderUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        binding.confirmButton.setEnabled(!state.loading);
        binding.cancelButton.setEnabled(!state.loading);
        binding.codeLayout.setError(state.codeError == null ? null : state.codeError.textIn(requireContext()));

        binding.content.setVisibility(state.order == null ? View.GONE : View.VISIBLE);
        if (state.order != null) showOrder(state.order);

        if (state.message != null) {
            Toaster.show(binding.getRoot(), state.message);
            viewModel.onMessageShown();
        }
        if (state.done) {
            viewModel.onDoneHandled();
            NavHostFragment.findNavController(this).navigateUp();
        }
    }

    private void showOrder(@NonNull TransactionResponse order) {
        TransactionStatus status = order.getStatus();
        binding.status.setVisibility(status == null ? View.GONE : View.VISIBLE);
        if (status != null) {
            binding.status.setText(OrderTexts.status(status));
            binding.status.setTextColor(ContextCompat.getColor(requireContext(), OrderTexts.statusColor(status)));
        }
        binding.branch.setText(order.getBranchName());
        binding.branch.setVisibility(order.getBranchName() == null ? View.GONE : View.VISIBLE);

        // Only an order that's waiting can be handed over or cancelled.
        boolean waiting = status == TransactionStatus.PAID;
        binding.pickupCard.setVisibility(waiting ? View.VISIBLE : View.GONE);
        binding.cancelButton.setVisibility(waiting ? View.VISIBLE : View.GONE);
        String until = Formats.time(order.getPickupEnd());
        binding.pickupUntil.setVisibility(until == null ? View.GONE : View.VISIBLE);
        if (until != null) binding.pickupUntil.setText(getString(R.string.restaurant_order_pickup_until, until));
        renderTimeLeft();

        int count = 0;
        binding.lines.removeAllViews();
        for (TransactionResponse.TransactionLine line : order.getItems()) {
            count += line.getQuantity();
            ItemRestaurantOrderLineBinding row = ItemRestaurantOrderLineBinding.inflate(
                    getLayoutInflater(), binding.lines, true);
            row.name.setText(getString(R.string.restaurant_order_line, line.getQuantity(), line.getItemName()));
            row.price.setText(Formats.price(line.getUnitPrice() * line.getQuantity()));
        }
        binding.itemsTitle.setText(getResources().getQuantityString(
                waiting ? R.plurals.restaurant_order_hand_over : R.plurals.restaurant_order_items, count, count));
        binding.subtotal.setText(Formats.price(order.getSubtotal()));
        binding.taxes.setText(Formats.price(order.getGst() + order.getQst() + order.getPlatformFee()));
        binding.total.setText(Formats.price(order.getTotal()));
        binding.activity.setText(activityOf(order));
    }

    /** Called with the order, then every few seconds. */
    private void renderTimeLeft() {
        TransactionResponse order = order();
        Integer minutes = order == null ? null : OrderTexts.minutesLeft(order.getPickupEnd());
        binding.timeLeft.setVisibility(minutes == null ? View.GONE : View.VISIBLE);
        if (minutes == null) return;
        binding.timeLeft.setText(OrderTexts.timeLeft(requireContext(), minutes));
        binding.timeLeft.setTextColor(ContextCompat.getColor(requireContext(), OrderTexts.timeLeftColor(minutes)));
    }

    /** What happened so far, oldest first. The same steps as on the web (OrderTimeline.cs). */
    @NonNull
    private String activityOf(@NonNull TransactionResponse order) {
        List<String> steps = new ArrayList<>();
        addStep(steps, R.string.restaurant_order_paid_on, Formats.dateTime(order.getPaidAt()));
        addStep(steps, R.string.restaurant_order_picked_up_on, Formats.dateTime(order.getPickedUpAt()));
        addStep(steps, R.string.restaurant_order_cancelled_on, Formats.dateTime(order.getCancelledAt()));
        // The server's text, like "Cancelled by the restaurant: we ran out".
        addStep(steps, R.string.restaurant_order_reason, order.getCancellationReason());
        if (order.getRefundedAmount() > 0) {
            addStep(steps, R.string.restaurant_order_refunded, Formats.price(order.getRefundedAmount()));
        } else if (order.getStatus() == TransactionStatus.CANCELLED && order.getPaidAt() != null) {
            // Stripe didn't answer. The backend tries again every minute.
            steps.add(getString(R.string.restaurant_order_refund_in_progress));
        }
        if (order.getStatus() == TransactionStatus.PAID) {
            steps.add(getString(R.string.restaurant_order_waiting));
        } else if (order.getStatus() == TransactionStatus.NO_SHOW) {
            steps.add(getString(R.string.restaurant_order_no_show));
        }
        return String.join("\n", steps);
    }

    /** Help function: adds the step, unless it hasn't happened (no value). */
    private void addStep(@NonNull List<String> steps, @StringRes int text, @Nullable String value) {
        if (value != null && !value.isEmpty()) steps.add(getString(text, value));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
