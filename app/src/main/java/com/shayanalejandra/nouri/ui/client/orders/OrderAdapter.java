package com.shayanalejandra.nouri.ui.client.orders;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.order.TransactionStatus;
import com.shayanalejandra.nouri.databinding.ItemClientOrderBinding;
import com.shayanalejandra.nouri.ui.common.Formats;

/**
 * Draws the Orders tab, one item_client_order card per order. Same kind of adapter as
 * FavoriteAdapter. A paid order shows its pickup code and until when to pick it up (with a warning
 * in the last 15 minutes); taps are reported through {@link Actions}:
 * an unpaid order (the screen opens the cart to pay or cancel it), and Review / Report on picked-up ones.
 */
public class OrderAdapter extends ListAdapter<OrderListItem, OrderAdapter.RowHolder> {

    /** What the screen does for each tap on a row (it opens the cart or a dialog). */
    public interface Actions {
        void openUnpaid(@NonNull OrderListItem item);

        void review(@NonNull OrderListItem item);

        void report(@NonNull OrderListItem item);
    }

    private final Actions actions;

    public OrderAdapter(@NonNull Actions actions) {
        super(DIFF);
        this.actions = actions;
    }

    @NonNull
    @Override
    public RowHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemClientOrderBinding row = ItemClientOrderBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RowHolder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull RowHolder holder, int position) {
        holder.bind(getItem(position), actions);
    }

    /** One row's views. RecyclerView reuses rows while scrolling, so bind() sets every view. */
    static final class RowHolder extends RecyclerView.ViewHolder {

        private final ItemClientOrderBinding row;

        RowHolder(@NonNull ItemClientOrderBinding row) {
            super(row.getRoot());
            this.row = row;
        }

        void bind(@NonNull OrderListItem item, @NonNull Actions actions) {
            Context context = row.getRoot().getContext();

            // Same place line as the cart's order card: "Restaurant · Branch", or whichever is known.
            if (item.restaurantName == null || item.branchName == null) {
                row.place.setText(item.restaurantName == null ? item.branchName : item.restaurantName);
            } else {
                row.place.setText(context.getString(R.string.client_order_place,
                        item.restaurantName, item.branchName));
            }
            row.status.setText(statusText(item.status));
            // Orders that are over are dimmed (not their buttons), so the ones in progress stand out.
            row.details.setAlpha(item.isActive() ? 1f : 0.6f);

            row.items.setText(item.itemsText);
            row.items.setVisibility(item.itemsText.isEmpty() ? View.GONE : View.VISIBLE);
            row.total.setText(Formats.price(item.total));

            // The pickup code only matters while it's paid and not picked up yet.
            boolean showCode = item.status == TransactionStatus.PAID && item.pickupCode != null;
            row.pickupCode.setVisibility(showCode ? View.VISIBLE : View.GONE);
            if (showCode) row.pickupCode.setText(context.getString(R.string.client_order_pickup_code, item.pickupCode));

            // Paid: "Pick it up by 8:30 PM" under the code, and "Pickup closes soon" in its last 15 minutes.
            boolean paid = item.status == TransactionStatus.PAID;
            String pickupBy = paid ? Formats.time(item.pickupEnd) : null;
            row.pickupBy.setVisibility(pickupBy == null ? View.GONE : View.VISIBLE);
            if (pickupBy != null) row.pickupBy.setText(context.getString(R.string.client_order_pick_it_up_by, pickupBy));
            row.pickupSoon.setVisibility(paid && item.pickupSoon ? View.VISIBLE : View.GONE);

            // Waiting for payment: until when it can be picked up. Over: when it was placed. Paid: shown above.
            String when = paid ? null
                    : item.isActive() ? Formats.time(item.pickupEnd) : Formats.dateTime(item.createdAt);
            row.when.setVisibility(when == null ? View.GONE : View.VISIBLE);
            if (when != null) {
                row.when.setText(item.isActive()
                        ? context.getString(R.string.client_order_pickup_by, when)
                        : context.getString(R.string.client_order_placed_on, when));
            }

            // Unpaid: a hint and a tap to finish (or cancel) it in the cart.
            boolean unpaid = item.status == TransactionStatus.PENDING_PAYMENT;
            row.payHint.setVisibility(unpaid ? View.VISIBLE : View.GONE);
            row.getRoot().setOnClickListener(unpaid ? v -> actions.openUnpaid(item) : null);
            row.getRoot().setClickable(unpaid);

            // Picked-up orders: Review and Report, each until it has been used once for this order.
            // The ViewModel decides; the row only shows what it allows.
            row.reviewButton.setVisibility(item.canReview ? View.VISIBLE : View.GONE);
            row.reportButton.setVisibility(item.canReport ? View.VISIBLE : View.GONE);
            row.actions.setVisibility(item.canReview || item.canReport ? View.VISIBLE : View.GONE);
            row.reviewButton.setOnClickListener(v -> actions.review(item));
            row.reportButton.setOnClickListener(v -> actions.report(item));
        }

        /** The status label shown on the card. */
        @StringRes
        private static int statusText(@NonNull TransactionStatus status) {
            switch (status) {
                case PENDING_PAYMENT: return R.string.client_order_status_pending;
                case PAID: return R.string.client_order_status_paid;
                case PICKED_UP: return R.string.client_order_status_picked_up;
                case CANCELLED: return R.string.client_order_status_cancelled;
                case REFUNDED: return R.string.client_order_status_refunded;
                case NO_SHOW:
                default: return R.string.client_order_status_no_show;
            }
        }
    }

    /** How DiffUtil tells rows apart (same order) and whether one changed (same content). */
    private static final DiffUtil.ItemCallback<OrderListItem> DIFF =
            new DiffUtil.ItemCallback<OrderListItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull OrderListItem a, @NonNull OrderListItem b) {
                    return a.id.equals(b.id);
                }

                @Override
                public boolean areContentsTheSame(@NonNull OrderListItem a, @NonNull OrderListItem b) {
                    return a.equals(b);
                }
            };
}
