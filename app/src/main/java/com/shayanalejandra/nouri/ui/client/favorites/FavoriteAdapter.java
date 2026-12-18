package com.shayanalejandra.nouri.ui.client.favorites;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.ItemClientFavoriteBinding;

/**
 * Draws the Favorites tab, one item_client_favorite row per place. Same kind of adapter as
 * PostingAdapter; the heart button reports which favorite to remove through {@link OnRemove},
 * and a tap on the row which place to open through {@link OnOpen}.
 */
public class FavoriteAdapter extends ListAdapter<FavoriteListItem, FavoriteAdapter.RowHolder> {

    /** What the screen does when a row's heart is tapped (it asks the ViewModel to remove it). */
    public interface OnRemove {
        void remove(@NonNull FavoriteListItem item);
    }

    /** What the screen does when a row is tapped (it opens that branch's page). */
    public interface OnOpen {
        void open(@NonNull FavoriteListItem item);
    }

    private final OnRemove onRemove;
    private final OnOpen onOpen;

    public FavoriteAdapter(@NonNull OnRemove onRemove, @NonNull OnOpen onOpen) {
        super(DIFF);
        this.onRemove = onRemove;
        this.onOpen = onOpen;
    }

    @NonNull
    @Override
    public RowHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemClientFavoriteBinding row = ItemClientFavoriteBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RowHolder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull RowHolder holder, int position) {
        holder.bind(getItem(position), onRemove, onOpen);
    }

    /** One row's views. RecyclerView reuses rows while scrolling, so bind() sets every view. */
    static final class RowHolder extends RecyclerView.ViewHolder {

        private final ItemClientFavoriteBinding row;

        RowHolder(@NonNull ItemClientFavoriteBinding row) {
            super(row.getRoot());
            this.row = row;
        }

        void bind(@NonNull FavoriteListItem item, @NonNull OnRemove onRemove, @NonNull OnOpen onOpen) {
            if (item.branchName == null) {
                //The server sends no names only when the branch itself is gone
                row.restaurantName.setText(R.string.client_favorite_unavailable);
                row.branchName.setVisibility(View.GONE);
            } else if (item.restaurantName == null) {
                //The branch exists but its document has no restaurantName (e.g. added by hand
                //in Firestore): show the branch name as the title instead of hiding the place
                row.restaurantName.setText(item.branchName);
                row.branchName.setVisibility(View.GONE);
            } else {
                row.restaurantName.setText(item.restaurantName);
                row.branchName.setText(item.branchName);
                row.branchName.setVisibility(View.VISIBLE);
            }
            row.removeButton.setOnClickListener(v -> onRemove.remove(item));

            // A branch that's gone has no page to open.
            boolean canOpen = item.branchName != null;
            row.getRoot().setOnClickListener(canOpen ? v -> onOpen.open(item) : null);
            row.getRoot().setClickable(canOpen);
        }
    }

    /** How DiffUtil tells rows apart (same branch) and whether one changed (same content). */
    private static final DiffUtil.ItemCallback<FavoriteListItem> DIFF =
            new DiffUtil.ItemCallback<FavoriteListItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull FavoriteListItem a, @NonNull FavoriteListItem b) {
                    return a.branchId.equals(b.branchId);
                }

                @Override
                public boolean areContentsTheSame(@NonNull FavoriteListItem a, @NonNull FavoriteListItem b) {
                    return a.equals(b);
                }
            };
}
