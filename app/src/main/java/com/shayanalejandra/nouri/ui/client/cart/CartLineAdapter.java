package com.shayanalejandra.nouri.ui.client.cart;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.ItemClientCartLineBinding;
import com.shayanalejandra.nouri.ui.common.Formats;

/**
 * Draws the cart's rows, one item_client_cart_line per line: name, price, - quantity +, and a
 * remove button. Same kind of adapter as FavoriteAdapter; taps are reported through {@link Actions}.
 */
public class CartLineAdapter extends ListAdapter<CartLineItem, CartLineAdapter.RowHolder> {

    /** What the screen does when a row's buttons are tapped (it asks the ViewModel). */
    public interface Actions {
        void increase(@NonNull CartLineItem line);

        void decrease(@NonNull CartLineItem line);

        void remove(@NonNull CartLineItem line);
    }

    private final Actions actions;

    public CartLineAdapter(@NonNull Actions actions) {
        super(DIFF);
        this.actions = actions;
    }

    @NonNull
    @Override
    public RowHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemClientCartLineBinding row = ItemClientCartLineBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RowHolder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull RowHolder holder, int position) {
        holder.bind(getItem(position), actions);
    }

    /** One row's views. RecyclerView reuses rows while scrolling, so bind() sets every view. */
    static final class RowHolder extends RecyclerView.ViewHolder {

        private final ItemClientCartLineBinding row;

        RowHolder(@NonNull ItemClientCartLineBinding row) {
            super(row.getRoot());
            this.row = row;
        }

        void bind(@NonNull CartLineItem line, @NonNull Actions actions) {
            Context context = row.getRoot().getContext();

            if (line.foodName == null) row.foodName.setText(R.string.client_cart_line_gone);
            else row.foodName.setText(line.foodName);

            // An unavailable line isn't counted in the subtotal: say so instead of showing a price.
            if (line.available) {
                row.priceDetails.setText(context.getString(R.string.client_cart_line_price,
                        Formats.price(line.price)));
                row.lineTotal.setText(Formats.price(line.lineTotal));
            } else {
                row.priceDetails.setText(R.string.client_cart_line_unavailable);
                row.lineTotal.setText(null);
            }
            row.getRoot().setAlpha(line.available ? 1f : 0.6f);

            // Only the remove button makes sense for food that can't be bought anymore.
            row.quantity.setText(String.valueOf(line.quantity));
            int stepperVisibility = line.available ? View.VISIBLE : View.INVISIBLE;
            row.decreaseButton.setVisibility(stepperVisibility);
            row.increaseButton.setVisibility(stepperVisibility);

            row.decreaseButton.setOnClickListener(v -> actions.decrease(line));
            row.increaseButton.setOnClickListener(v -> actions.increase(line));
            row.removeButton.setOnClickListener(v -> actions.remove(line));
        }
    }

    /** How DiffUtil tells rows apart (same posting) and whether one changed (same content). */
    private static final DiffUtil.ItemCallback<CartLineItem> DIFF =
            new DiffUtil.ItemCallback<CartLineItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull CartLineItem a, @NonNull CartLineItem b) {
                    return a.postingId.equals(b.postingId);
                }

                @Override
                public boolean areContentsTheSame(@NonNull CartLineItem a, @NonNull CartLineItem b) {
                    return a.equals(b);
                }
            };
}
