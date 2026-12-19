package com.shayanalejandra.nouri.ui.restaurant.branches;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.restaurant.BranchStatus;
import com.shayanalejandra.nouri.databinding.ItemRestaurantBranchBinding;

/**
 * Draws the Branches tab, one item_restaurant_branch card per branch. Tapping a card opens the
 * branch's page; its ⋮ menu pauses, closes or reopens it.
 */
public class RestaurantBranchAdapter extends ListAdapter<RestaurantBranchItem, RestaurantBranchAdapter.RowHolder> {

    /** What the screen does for each tap on a row. */
    public interface Actions {
        void open(@NonNull RestaurantBranchItem item);

        void setStatus(@NonNull RestaurantBranchItem item, @NonNull BranchStatus status);
    }

    private final Actions actions;

    public RestaurantBranchAdapter(@NonNull Actions actions) {
        super(DIFF);
        this.actions = actions;
    }

    @NonNull
    @Override
    public RowHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new RowHolder(ItemRestaurantBranchBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RowHolder holder, int position) {
        holder.bind(getItem(position), actions);
    }

    /** One row's views. RecyclerView reuses rows while scrolling, so bind() sets every view. */
    static final class RowHolder extends RecyclerView.ViewHolder {

        private final ItemRestaurantBranchBinding row;

        RowHolder(@NonNull ItemRestaurantBranchBinding row) {
            super(row.getRoot());
            this.row = row;
        }

        void bind(@NonNull RestaurantBranchItem item, @NonNull Actions actions) {
            Context context = row.getRoot().getContext();
            row.name.setText(item.name);
            row.status.setText(BranchTexts.status(item.status));
            row.status.setTextColor(ContextCompat.getColor(context, BranchTexts.statusColor(item.status)));
            row.address.setText(item.address);
            row.address.setVisibility(item.address == null ? View.GONE : View.VISIBLE);
            row.today.setText(item.todayHours == null
                    ? context.getString(R.string.restaurant_branch_today_closed)
                    : context.getString(R.string.restaurant_branch_today, item.todayHours));

            row.menuButton.setContentDescription(
                    context.getString(R.string.restaurant_branch_menu_description, item.name));
            row.menuButton.setOnClickListener(v -> showMenu(item, actions));
            row.getRoot().setOnClickListener(v -> actions.open(item));
        }

        /** Only what the branch isn't already. */
        private void showMenu(@NonNull RestaurantBranchItem item, @NonNull Actions actions) {
            PopupMenu menu = new PopupMenu(row.menuButton.getContext(), row.menuButton);
            menu.inflate(R.menu.menu_restaurant_branch);
            menu.getMenu().findItem(R.id.branch_reopen).setVisible(item.status != BranchStatus.OPEN);
            menu.getMenu().findItem(R.id.branch_pause).setVisible(item.status == BranchStatus.OPEN);
            menu.getMenu().findItem(R.id.branch_close).setVisible(item.status != BranchStatus.CLOSED);
            menu.setOnMenuItemClickListener(choice -> {
                int id = choice.getItemId();
                if (id == R.id.branch_reopen) actions.setStatus(item, BranchStatus.OPEN);
                else if (id == R.id.branch_pause) actions.setStatus(item, BranchStatus.TEMPORARILY_CLOSED);
                else if (id == R.id.branch_close) actions.setStatus(item, BranchStatus.CLOSED);
                return true;
            });
            menu.show();
        }
    }

    /** How DiffUtil tells rows apart (same branch) and whether one changed (same content). */
    private static final DiffUtil.ItemCallback<RestaurantBranchItem> DIFF =
            new DiffUtil.ItemCallback<RestaurantBranchItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull RestaurantBranchItem a, @NonNull RestaurantBranchItem b) {
                    return a.id.equals(b.id);
                }

                @Override
                public boolean areContentsTheSame(@NonNull RestaurantBranchItem a, @NonNull RestaurantBranchItem b) {
                    return a.equals(b);
                }
            };
}
