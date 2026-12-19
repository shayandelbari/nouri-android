package com.shayanalejandra.nouri.ui.restaurant.postings;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.ItemRestaurantPostingBinding;
import com.shayanalejandra.nouri.ui.common.Formats;

/**
 * Draws the Postings tab, one item_restaurant_posting card per posting. A draft can be tapped to edit
 * it, published, or discarded from its ⋮ menu. One on sale can only be cancelled.
 */
public class RestaurantPostingAdapter extends ListAdapter<RestaurantPostingItem, RestaurantPostingAdapter.RowHolder> {

    /** What the screen does for each tap on a row. */
    public interface Actions {
        void edit(@NonNull RestaurantPostingItem item);

        void publish(@NonNull RestaurantPostingItem item);

        /** Cancels a posting on sale, or discards a draft. */
        void cancel(@NonNull RestaurantPostingItem item);
    }

    private final Actions actions;

    public RestaurantPostingAdapter(@NonNull Actions actions) {
        super(DIFF);
        this.actions = actions;
    }

    @NonNull
    @Override
    public RowHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new RowHolder(ItemRestaurantPostingBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RowHolder holder, int position) {
        holder.bind(getItem(position), actions);
    }

    /** One row's views. RecyclerView reuses rows while scrolling, so bind() sets every view. */
    static final class RowHolder extends RecyclerView.ViewHolder {

        private final ItemRestaurantPostingBinding row;

        RowHolder(@NonNull ItemRestaurantPostingBinding row) {
            super(row.getRoot());
            this.row = row;
            row.regularPrice.setPaintFlags(row.regularPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }

        void bind(@NonNull RestaurantPostingItem item, @NonNull Actions actions) {
            Context context = row.getRoot().getContext();
            row.foodName.setText(item.foodName);
            row.price.setText(Formats.price(item.price));
            row.regularPrice.setText(Formats.price(item.regularPrice));
            row.percentOff.setText(context.getString(R.string.restaurant_posting_percent_off, item.percentOff()));
            row.details.setText(context.getString(R.string.restaurant_posting_details,
                    item.left, Formats.dateTime(item.expiryDate)));
            row.branch.setText(item.branchName);
            row.branch.setVisibility(item.branchName == null ? View.GONE : View.VISIBLE);
            Glide.with(row.image)
                    .load(item.imageUrl)
                    .placeholder(R.drawable.bg_logo_placeholder)
                    .into(row.image);

            row.publishButton.setVisibility(item.draft ? View.VISIBLE : View.GONE);
            row.publishButton.setOnClickListener(v -> actions.publish(item));
            row.menuButton.setContentDescription(
                    context.getString(R.string.restaurant_branch_menu_description, item.foodName));
            row.menuButton.setOnClickListener(v -> showMenu(item, actions));
            row.getRoot().setOnClickListener(item.draft ? v -> actions.edit(item) : null);
            row.getRoot().setClickable(item.draft);
        }

        private void showMenu(@NonNull RestaurantPostingItem item, @NonNull Actions actions) {
            PopupMenu menu = new PopupMenu(row.menuButton.getContext(), row.menuButton);
            menu.inflate(R.menu.menu_restaurant_posting);
            menu.getMenu().findItem(R.id.posting_edit).setVisible(item.draft);
            menu.getMenu().findItem(R.id.posting_cancel).setTitle(item.draft
                    ? R.string.action_discard_draft : R.string.action_cancel_posting);
            menu.setOnMenuItemClickListener(choice -> {
                if (choice.getItemId() == R.id.posting_edit) actions.edit(item);
                else actions.cancel(item);
                return true;
            });
            menu.show();
        }
    }

    /** How DiffUtil tells rows apart (same posting) and whether one changed (same content). */
    private static final DiffUtil.ItemCallback<RestaurantPostingItem> DIFF =
            new DiffUtil.ItemCallback<RestaurantPostingItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull RestaurantPostingItem a, @NonNull RestaurantPostingItem b) {
                    return a.id.equals(b.id);
                }

                @Override
                public boolean areContentsTheSame(@NonNull RestaurantPostingItem a, @NonNull RestaurantPostingItem b) {
                    return a.equals(b);
                }
            };
}
