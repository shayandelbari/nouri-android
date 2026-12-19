package com.shayanalejandra.nouri.ui.client.orders;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.feedback.ReportCategory;
import com.shayanalejandra.nouri.data.feedback.ReportRepository;
import com.shayanalejandra.nouri.data.feedback.ReviewRepository;
import com.shayanalejandra.nouri.data.order.TransactionRepository;
import com.shayanalejandra.nouri.data.order.TransactionStatus;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.dto.ReportRequest;
import com.shayanalejandra.nouri.data.remote.dto.ReviewRequest;
import com.shayanalejandra.nouri.data.remote.dto.ReviewResponse;
import com.shayanalejandra.nouri.data.remote.dto.TransactionResponse;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The Orders tab's logic and state: loads the client's orders (GET /api/transactions/me) and
 * puts the ones in progress (waiting for payment, or paid with a pickup code) on top.
 * Picked-up orders can be reviewed and reported, each once per order (the server enforces the same rules).
 * Paying or cancelling an unpaid order happens on the cart screen, which the tab opens.
 */
public class ClientOrdersViewModel extends ViewModel {

    /**
     * How long before pickup closes a paid order's card warns "Pickup closes soon". Same as the
     * backend's orders.pickup-reminder (application.yaml), which sends the "Pickup closes soon"
     * notification at that moment: keep both in sync.
     */
    private static final Duration PICKUP_REMINDER = Duration.ofMinutes(15);

    /** In progress first (false sorts before true); then the newest first, unknown dates last. */
    private static final Comparator<OrderListItem> ORDER =
            Comparator.comparing((OrderListItem item) -> !item.isActive())
                    .thenComparing(item -> parse(item.createdAt),
                            Comparator.nullsLast(Comparator.<Instant>reverseOrder()));

    private final TransactionRepository transactionRepository;
    private final ReviewRepository reviewRepository;
    private final ReportRepository reportRepository;
    private final MutableLiveData<ClientOrdersUiState> state =
            new MutableLiveData<>(ClientOrdersUiState.idle());

    /** The orders as the server sent them; the rows are rebuilt from these when a review or report is sent. */
    @NonNull private List<TransactionResponse> orders = Collections.emptyList();
    /** Orders that already have a review (their "Review" button is hidden). */
    @NonNull private final Set<String> reviewedOrderIds = new HashSet<>();
    /** Orders that were already reported (their "Report" button is hidden). */
    @NonNull private final Set<String> reportedOrderIds = new HashSet<>();

    /** Something new happened while a request was running: its answer may be too old. */
    private boolean loadAgain;

    public ClientOrdersViewModel(@NonNull TransactionRepository transactionRepository,
                                 @NonNull ReviewRepository reviewRepository,
                                 @NonNull ReportRepository reportRepository) {
        this.transactionRepository = transactionRepository;
        this.reviewRepository = reviewRepository;
        this.reportRepository = reportRepository;
    }

    @NonNull
    public LiveData<ClientOrdersUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with idle(). */
    @NonNull
    private ClientOrdersUiState current() {
        ClientOrdersUiState current = state.getValue();
        return current == null ? ClientOrdersUiState.idle() : current;
    }

    // Loading

    /**
     * Called every time the tab is shown, and each time something new happens (LiveUpdates): orders are
     * paid in the cart, marked PAID by Stripe's webhook, picked up, or cancelled by the server.
     * Step 1: the orders. Step 2: which ones were reviewed. Step 3: which restaurants were reported.
     */
    public void loadOrders() {
        if (current().loading) {
            loadAgain = true;   // once this request is done
            return;
        }
        loadAgain = false;
        state.setValue(current().withLoading(true));
        transactionRepository.getMyOrders(new ApiCallback<List<TransactionResponse>>() {
            @Override
            public void onSuccess(@NonNull List<TransactionResponse> result) {
                orders = result;
                loadReviews();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                state.setValue(current().withLoading(false)
                        .withMessage(UiMessage.error(ApiErrorMessages.of(error))));
            }
        });
    }

    /** Step 2. If it fails the orders still show; the server refuses a second review anyway (CONFLICT). */
    private void loadReviews() {
        reviewRepository.getMyReviews(new ApiCallback<List<ReviewResponse>>() {
            @Override
            public void onSuccess(@NonNull List<ReviewResponse> reviews) {
                reviewedOrderIds.clear();
                for (ReviewResponse review : reviews) {
                    if (review.getTransactionId() != null) reviewedOrderIds.add(review.getTransactionId());
                }
                loadReports();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                loadReports();
            }
        });
    }

    /** Step 3. Same as step 2: a failure only means the buttons may show where the server will say no. */
    private void loadReports() {
        reportRepository.getMyReportedOrders(new ApiCallback<List<String>>() {
            @Override
            public void onSuccess(@NonNull List<String> orderIds) {
                reportedOrderIds.clear();
                reportedOrderIds.addAll(orderIds);
                showOrders();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                showOrders();
            }
        });
    }

    /** Builds the rows from the orders and what was reviewed or reported, and publishes them. */
    private void showOrders() {
        List<OrderListItem> items = new ArrayList<>();
        for (TransactionResponse order : orders) {
            // Without an id or a status (unknown to this app version) there's nothing to show.
            if (order.getId() == null || order.getStatus() == null) continue;
            items.add(toItem(order));
        }
        items.sort(ORDER);
        state.setValue(current().withLoading(false).withOrders(items));
        if (loadAgain) loadOrders();
    }

    @NonNull
    private OrderListItem toItem(@NonNull TransactionResponse order) {
        TransactionStatus status = order.getStatus();
        // Only an order the client actually received can be reviewed or reported.
        boolean pickedUp = status == TransactionStatus.PICKED_UP;
        boolean canReview = pickedUp && !reviewedOrderIds.contains(order.getId());
        boolean canReport = pickedUp && !reportedOrderIds.contains(order.getId());
        return new OrderListItem(order.getId(), order.getRestaurantName(),
                order.getBranchName(), itemsText(order), order.getTotal(), status,
                order.getPickupCode(), order.getPickupEnd(), order.getCreatedAt(), canReview, canReport,
                isPickupSoon(status, order.getPickupEnd()));
    }

    /** Paid (waiting to be picked up) and pickup closes within PICKUP_REMINDER from now. */
    private static boolean isPickupSoon(@Nullable TransactionStatus status, @Nullable String pickupEnd) {
        Instant end = parse(pickupEnd);
        if (status != TransactionStatus.PAID || end == null) return false;
        Instant now = Instant.now();
        return now.isBefore(end) && !now.isBefore(end.minus(PICKUP_REMINDER));
    }

    // Reviewing and reporting

    /**
     * The review dialog was sent. score: 1 to 5 stars (0 = none picked). label: the short title,
     * required by the server. description: optional.
     */
    public void submitReview(@NonNull OrderListItem item, int score, @NonNull String label,
                             @NonNull String description) {
        if (current().loading) return;   // one request at a time
        String title = label.trim();
        if (score < 1 || score > 5 || title.isEmpty()) {
            state.setValue(current().withMessage(UiMessage.error(R.string.client_review_missing)));
            return;
        }
        String comment = description.trim();
        state.setValue(current().withLoading(true));
        reviewRepository.createReview(
                new ReviewRequest(item.id, title, comment.isEmpty() ? null : comment, score),
                new ApiCallback<ReviewResponse>() {
                    @Override
                    public void onSuccess(@NonNull ReviewResponse review) {
                        reviewedOrderIds.add(item.id);
                        showOrders();
                        state.setValue(current().withMessage(UiMessage.success(R.string.client_review_sent)));
                    }

                    @Override
                    public void onError(@NonNull ApiError error) {
                        if (error == ApiError.CONFLICT) {
                            // Already reviewed (e.g. from another device), or not picked up after all.
                            reviewedOrderIds.add(item.id);
                            showOrders();
                            state.setValue(current().withMessage(UiMessage.warning(R.string.client_review_conflict)));
                        } else {
                            state.setValue(current().withLoading(false)
                                    .withMessage(UiMessage.error(ApiErrorMessages.of(error))));
                        }
                    }
                });
    }

    /** The report dialog was sent: what it's about, and what happened (required by the server). */
    public void submitReport(@NonNull OrderListItem item, @Nullable ReportCategory category,
                             @NonNull String description) {
        if (current().loading) return;   // one request at a time
        String text = description.trim();
        if (category == null || text.isEmpty()) {
            state.setValue(current().withMessage(UiMessage.error(R.string.client_report_missing)));
            return;
        }
        state.setValue(current().withLoading(true));
        reportRepository.createReport(new ReportRequest(item.id, category, text),
                new ApiCallback<NoContent>() {
                    @Override
                    public void onSuccess(@NonNull NoContent result) {
                        reportedOrderIds.add(item.id);
                        showOrders();
                        state.setValue(current().withMessage(UiMessage.success(R.string.client_report_sent)));
                    }

                    @Override
                    public void onError(@NonNull ApiError error) {
                        if (error == ApiError.CONFLICT) {
                            // Already reported (e.g. from another device), or not picked up after all.
                            reportedOrderIds.add(item.id);
                            showOrders();
                            state.setValue(current().withMessage(UiMessage.warning(R.string.client_report_conflict)));
                        } else if (error == ApiError.NOT_FOUND) {
                            state.setValue(current().withLoading(false)
                                    .withMessage(UiMessage.error(R.string.client_report_unavailable)));
                        } else {
                            state.setValue(current().withLoading(false)
                                    .withMessage(UiMessage.error(ApiErrorMessages.of(error))));
                        }
                    }
                });
    }

    // Helpers

    /** "2 × Bagel", one line per item. Built here so the adapter only sets text. */
    @NonNull
    private static String itemsText(@NonNull TransactionResponse order) {
        StringBuilder text = new StringBuilder();
        for (TransactionResponse.TransactionLine line : order.getItems()) {
            if (line.getItemName() == null) continue;
            if (text.length() > 0) text.append('\n');
            text.append(line.getQuantity()).append(" × ").append(line.getItemName());
        }
        return text.toString();
    }

    /** The backend's ISO-8601 time, or null if missing or unreadable. */
    @Nullable
    private static Instant parse(@Nullable String isoInstant) {
        if (isoInstant == null) return null;
        try {
            return Instant.parse(isoInstant);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        if (current().message != null) {
            state.setValue(current().withMessage(null));
        }
    }

    /**
     * Tells Android how to create a ClientOrdersViewModel, since it needs repositories in its
     * constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final TransactionRepository transactionRepository;
        private final ReviewRepository reviewRepository;
        private final ReportRepository reportRepository;

        public Factory(@NonNull TransactionRepository transactionRepository,
                       @NonNull ReviewRepository reviewRepository,
                       @NonNull ReportRepository reportRepository) {
            this.transactionRepository = transactionRepository;
            this.reviewRepository = reviewRepository;
            this.reportRepository = reportRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(ClientOrdersViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new ClientOrdersViewModel(transactionRepository, reviewRepository,
                    reportRepository));
        }
    }
}
