package com.shayanalejandra.nouri.ui.client.branch;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.ItemClientPostingBinding;
import com.shayanalejandra.nouri.ui.common.Formats;

/**
 * Draws food rows, one item_client_posting per posting. Used twice:
 * - the branch page: with an Add button ({@link OnAdd}) and "2 in your cart";
 * - the Home tab: with where it's picked up, and a tap on the row opens that branch ({@link OnOpen}).
 * Same kind of adapter as FavoriteAdapter.
 */
public class PostingAdapter extends ListAdapter<PostingListItem, PostingAdapter.RowHolder> {

    /** What the screen does when a row's Add is tapped (it asks the ViewModel to add it to the cart). */
    public interface OnAdd {
        void add(@NonNull PostingListItem item);
    }

    /** What the screen does when a row is tapped (it opens the branch selling it). */
    public interface OnOpen {
        void open(@NonNull PostingListItem item);
    }

    /** Null: no Add button (Home). */
    @Nullable private final OnAdd onAdd;
    /** Null: rows aren't tappable, and the place isn't shown (the branch page, which is that place). */
    @Nullable private final OnOpen onOpen;

    public PostingAdapter(@Nullable OnAdd onAdd, @Nullable OnOpen onOpen) {
        super(DIFF);
        this.onAdd = onAdd;
        this.onOpen = onOpen;
    }

    @NonNull
    @Override
    public RowHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemClientPostingBinding row = ItemClientPostingBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RowHolder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull RowHolder holder, int position) {
        holder.bind(getItem(position), onAdd, onOpen);
    }

    /** One row's views. RecyclerView reuses rows while scrolling, so bind() sets every view. */
    static final class RowHolder extends RecyclerView.ViewHolder {

        private final ItemClientPostingBinding row;

        RowHolder(@NonNull ItemClientPostingBinding row) {
            super(row.getRoot());
            this.row = row;
        }

        void bind(@NonNull PostingListItem item, @Nullable OnAdd onAdd, @Nullable OnOpen onOpen) {
            Context context = row.getRoot().getContext();

            row.foodName.setText(item.foodName);

            // "Test Bistro · Downtown", only where rows come from several branches (Home).
            boolean showPlace = onOpen != null && item.restaurantName != null;
            row.place.setVisibility(showPlace ? View.VISIBLE : View.GONE);
            if (showPlace) {
                row.place.setText(item.branchName == null ? item.restaurantName
                        : context.getString(R.string.client_posting_place, item.restaurantName, item.branchName));
            }
            row.description.setText(item.description);
            row.description.setVisibility(item.description == null || item.description.isEmpty()
                    ? View.GONE : View.VISIBLE);

            // Price, and the usual price crossed out when this is a deal.
            row.price.setText(Formats.price(item.price));
            boolean deal = item.originalPrice > item.price;
            row.originalPrice.setVisibility(deal ? View.VISIBLE : View.GONE);
            if (deal) {
                row.originalPrice.setText(Formats.price(item.originalPrice));
                row.originalPrice.setPaintFlags(
                        row.originalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            }

            // "3 left · Pick up by 8:30 PM" (the time part only when it can be read).
            String left = context.getResources().getQuantityString(
                    R.plurals.client_posting_left, item.left, item.left);
            String pickupBy = Formats.time(item.pickupEnd);
            row.details.setText(pickupBy == null ? left
                    : context.getString(R.string.client_posting_details, left, pickupBy));

            row.inCart.setVisibility(item.inCart > 0 ? View.VISIBLE : View.GONE);
            if (item.inCart > 0) {
                row.inCart.setText(context.getString(R.string.client_posting_in_cart, item.inCart));
            }

            // Same as the restaurant logos: Glide loads it in the background; null shows the placeholder.
            Glide.with(row.image)
                    .load(item.imageUrl)
                    .placeholder(R.drawable.bg_logo_placeholder)
                    .into(row.image);

            row.addButton.setVisibility(onAdd == null ? View.GONE : View.VISIBLE);
            row.addButton.setOnClickListener(onAdd == null ? null : v -> onAdd.add(item));
            row.getRoot().setOnClickListener(onOpen == null ? null : v -> onOpen.open(item));
            row.getRoot().setClickable(onOpen != null);
        }
    }

    /** How DiffUtil tells rows apart (same posting) and whether one changed (same content). */
    private static final DiffUtil.ItemCallback<PostingListItem> DIFF =
            new DiffUtil.ItemCallback<PostingListItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull PostingListItem a, @NonNull PostingListItem b) {
                    return a.id.equals(b.id);
                }

                @Override
                public boolean areContentsTheSame(@NonNull PostingListItem a, @NonNull PostingListItem b) {
                    return a.equals(b);
                }
            };
}
