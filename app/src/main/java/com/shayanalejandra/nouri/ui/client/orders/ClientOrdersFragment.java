package com.shayanalejandra.nouri.ui.client.orders;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.view.View;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.feedback.ReportCategory;
import com.shayanalejandra.nouri.databinding.DialogClientReportBinding;
import com.shayanalejandra.nouri.databinding.DialogClientReviewBinding;
import com.shayanalejandra.nouri.databinding.FragmentClientOrdersBinding;
import com.shayanalejandra.nouri.ui.common.Toaster;

/**
 * Client Orders tab (list in the bottom menu): the client's orders, the ones in progress on top
 * with their pickup code once paid, then the past ones, with Review and Report. An order waiting
 * for payment opens the cart, where it can be paid or cancelled.
 * Draws ClientOrdersUiState and forwards taps to ClientOrdersViewModel.
 *
 * Live updates: orders change on the server while the tab is open (the restaurant confirms the pickup,
 * Stripe confirms the payment, the pickup time runs out). The app isn't told, so while the tab is on
 * screen it asks again every 30 seconds, and right away when the app comes back. Same as the web's
 * bell (notifications.js).
 */
public class ClientOrdersFragment extends Fragment {

    /** How often the list is reloaded while the tab is on screen. Same as POLL_MS in the web's notifications.js. */
    private static final long REFRESH_MS = 30_000;

    /** Runs the reloads on the main thread, where the ViewModel expects its calls. */
    private final Handler refreshHandler = new Handler(Looper.getMainLooper());
    private final Runnable refresh = new Runnable() {
        @Override
        public void run() {
            viewModel.loadOrders();   // skipped by the ViewModel if a request is already running
            refreshHandler.postDelayed(this, REFRESH_MS);
        }
    };

    private FragmentClientOrdersBinding binding;
    private ClientOrdersViewModel viewModel;
    private OrderAdapter adapter;

    public ClientOrdersFragment() {
        super(R.layout.fragment_client_orders);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentClientOrdersBinding.bind(view);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        viewModel = new ViewModelProvider(this,
                new ClientOrdersViewModel.Factory(container.getTransactionRepository(),
                        container.getReviewRepository(), container.getReportRepository()))
                .get(ClientOrdersViewModel.class);

        // User actions: an unpaid order is finished in the cart; Review and Report open a dialog,
        // whose answers go to the ViewModel.
        adapter = new OrderAdapter(new OrderAdapter.Actions() {
            @Override
            public void openUnpaid(@NonNull OrderListItem item) {
                openCart();
            }

            @Override
            public void review(@NonNull OrderListItem item) {
                showReviewDialog(item);
            }

            @Override
            public void report(@NonNull OrderListItem item) {
                showReportDialog(item);
            }
        });
        binding.orderList.setAdapter(adapter);

        // State → screen
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
        // The list itself is loaded in onResume.
    }

    /**
     * On screen (after switching tabs, paying, or coming back to the app): load the latest list now,
     * then every REFRESH_MS until onPause.
     */
    @Override
    public void onResume() {
        super.onResume();
        refreshHandler.removeCallbacks(refresh);
        refresh.run();
    }

    /** Off screen (another tab, or the app in the background): stop asking. */
    @Override
    public void onPause() {
        super.onPause();
        refreshHandler.removeCallbacks(refresh);
    }

    /**
     * Opens the cart, which shows the unpaid order with Pay and Cancel. It's a screen of the
     * app's main NavController (nav_client.xml), like from the Home tab, so it covers the bottom menu.
     */
    private void openCart() {
        Navigation.findNavController(requireActivity(), R.id.nav_host_fragment)
                .navigate(R.id.action_client_shell_to_cart);
    }

    /** Stars, a title and an optional comment. The ViewModel checks them when Send is tapped. */
    private void showReviewDialog(@NonNull OrderListItem item) {
        DialogClientReviewBinding form = DialogClientReviewBinding.inflate(getLayoutInflater());
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.client_review_title)
                .setView(form.getRoot())
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_send, (dialog, which) -> viewModel.submitReview(item,
                        Math.round(form.rating.getRating()), textOf(form.labelInput.getText()),
                        textOf(form.descriptionInput.getText())))
                .show();
    }

    /** What it's about and what happened. The ViewModel checks them when Send is tapped. */
    private void showReportDialog(@NonNull OrderListItem item) {
        DialogClientReportBinding form = DialogClientReportBinding.inflate(getLayoutInflater());
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.client_report_title)
                .setView(form.getRoot())
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_send, (dialog, which) -> viewModel.submitReport(item,
                        categoryOf(form.categoryGroup.getCheckedRadioButtonId()),
                        textOf(form.descriptionInput.getText())))
                .show();
    }

    /** The checked radio button (dialog_client_report.xml) -> the backend's category. Null if none. */
    @Nullable
    private static ReportCategory categoryOf(@IdRes int checkedId) {
        if (checkedId == R.id.category_wrong_item) return ReportCategory.WRONG_ITEM;
        if (checkedId == R.id.category_food_quality) return ReportCategory.FOOD_QUALITY;
        if (checkedId == R.id.category_food_safety) return ReportCategory.FOOD_SAFETY;
        if (checkedId == R.id.category_abuse) return ReportCategory.ABUSE;
        if (checkedId == R.id.category_other) return ReportCategory.OTHER;
        return null;
    }

    /** An input's text, never null. */
    @NonNull
    private static String textOf(@Nullable Editable text) {
        return text == null ? "" : text.toString();
    }

    private void render(ClientOrdersUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        adapter.submitList(state.orders);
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
        binding.orderList.setAdapter(null);
        binding = null;
        adapter = null;
    }
}
