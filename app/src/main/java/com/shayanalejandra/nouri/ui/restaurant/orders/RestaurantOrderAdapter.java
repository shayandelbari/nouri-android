package com.shayanalejandra.nouri.ui.restaurant.orders;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.order.TransactionStatus;
import com.shayanalejandra.nouri.databinding.ItemRestaurantOrderBinding;
import com.shayanalejandra.nouri.ui.common.Formats;

/**
 * Draws the restaurant's Orders tab, one item_restaurant_order card per order. Same kind of adapter
 * as the client's OrderAdapter. Tapping a card opens the order's page.
 */
public class RestaurantOrderAdapter extends ListAdapter<RestaurantOrderItem, RestaurantOrderAdapter.RowHolder> {

    /** What the screen does when a card is tapped. */
    public interface OnOpen {
        void open(@NonNull RestaurantOrderItem item);
    }

    private final OnOpen onOpen;

    public RestaurantOrderAdapter(@NonNull OnOpen onOpen) {
        super(DIFF);
        this.onOpen = onOpen;
    }

    @NonNull
    @Override
    public RowHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new RowHolder(ItemRestaurantOrderBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RowHolder holder, int position) {
        holder.bind(getItem(position), onOpen);
    }

    /** One row's views. RecyclerView reuses rows while scrolling, so bind() sets every view. */
    static final class RowHolder extends RecyclerView.ViewHolder {

        private final ItemRestaurantOrderBinding row;

        RowHolder(@NonNull ItemRestaurantOrderBinding row) {
            super(row.getRoot());
            this.row = row;
        }

        void bind(@NonNull RestaurantOrderItem item, @NonNull OnOpen onOpen) {
            Context context = row.getRoot().getContext();
            row.items.setText(item.itemsText);
            row.total.setText(Formats.price(item.total));
            row.branch.setText(item.branchName);
            row.branch.setVisibility(item.branchName == null ? View.GONE : View.VISIBLE);

            // Waiting: until when, and how long is left. Over: when it was paid, and how it ended.
            boolean waiting = item.status == TransactionStatus.PAID;
            String time = waiting ? Formats.time(item.pickupEnd) : Formats.dateTime(item.paidAt);
            row.when.setText(time == null ? null : context.getString(waiting
                    ? R.string.restaurant_order_pickup_until : R.string.restaurant_order_paid_on, time));
            if (!waiting) {
                row.status.setText(OrderTexts.status(item.status));
                row.status.setTextColor(ContextCompat.getColor(context, OrderTexts.statusColor(item.status)));
            } else if (item.minutesLeft != null) {
                row.status.setText(OrderTexts.timeLeft(context, item.minutesLeft));
                row.status.setTextColor(ContextCompat.getColor(context, OrderTexts.timeLeftColor(item.minutesLeft)));
            } else {
                row.status.setText(null);
            }
            row.getRoot().setOnClickListener(v -> onOpen.open(item));
        }
    }

    /** How DiffUtil tells rows apart (same order) and whether one changed (same content). */
    private static final DiffUtil.ItemCallback<RestaurantOrderItem> DIFF =
            new DiffUtil.ItemCallback<RestaurantOrderItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull RestaurantOrderItem a, @NonNull RestaurantOrderItem b) {
                    return a.id.equals(b.id);
                }

                @Override
                public boolean areContentsTheSame(@NonNull RestaurantOrderItem a, @NonNull RestaurantOrderItem b) {
                    return a.equals(b);
                }
            };
}
