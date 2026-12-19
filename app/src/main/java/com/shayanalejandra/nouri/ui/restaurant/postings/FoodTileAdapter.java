package com.shayanalejandra.nouri.ui.restaurant.postings;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.remote.dto.FoodItemResponse;
import com.shayanalejandra.nouri.databinding.ItemRestaurantFoodTileBinding;
import com.shayanalejandra.nouri.ui.common.Formats;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * The foods to choose from in the posting form: a row of tiles that scrolls sideways. The first tile
 * is always "New food". A plain adapter, since the list only changes when a food is added.
 */
final class FoodTileAdapter extends RecyclerView.Adapter<FoodTileAdapter.TileHolder> {

    private final Consumer<String> onSelect;
    @NonNull private List<FoodItemResponse> foods = Collections.emptyList();
    @Nullable private String selectedId;

    /** @param onSelect gets the tapped food's id, or NEW_FOOD. */
    FoodTileAdapter(@NonNull Consumer<String> onSelect) {
        this.onSelect = onSelect;
    }

    void show(@NonNull List<FoodItemResponse> foods, @Nullable String selectedId) {
        if (foods == this.foods && Objects.equals(selectedId, this.selectedId)) return;
        this.foods = foods;
        this.selectedId = selectedId;
        notifyDataSetChanged();
    }

    /** Where the chosen tile is, or 0. */
    int selectedPosition() {
        for (int i = 0; i < foods.size(); i++) {
            if (Objects.equals(foods.get(i).getId(), selectedId)) return i + 1;
        }
        return 0;
    }

    @Override
    public int getItemCount() {
        return foods.size() + 1;
    }

    @NonNull
    @Override
    public TileHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new TileHolder(ItemRestaurantFoodTileBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull TileHolder holder, int position) {
        holder.bind(position == 0 ? null : foods.get(position - 1), selectedId, onSelect);
    }

    static final class TileHolder extends RecyclerView.ViewHolder {

        private final ItemRestaurantFoodTileBinding tile;

        TileHolder(@NonNull ItemRestaurantFoodTileBinding tile) {
            super(tile.getRoot());
            this.tile = tile;
        }

        /** @param food null for the "New food" tile. */
        void bind(@Nullable FoodItemResponse food, @Nullable String selectedId, @NonNull Consumer<String> onSelect) {
            Context context = tile.getRoot().getContext();
            String id = food == null ? RestaurantPostingFormUiState.NEW_FOOD : food.getId();
            if (food == null) {
                Glide.with(tile.image).clear(tile.image);   // the tile may have shown a photo before
                tile.image.setScaleType(ImageView.ScaleType.CENTER);
                tile.image.setImageResource(R.drawable.ic_plus);
                tile.name.setText(R.string.restaurant_posting_new_food);
                tile.price.setText(null);
            } else {
                tile.image.setScaleType(ImageView.ScaleType.CENTER_CROP);
                Glide.with(tile.image)
                        .load(food.getImage() == null ? null : food.getImage().getUrl())
                        .placeholder(R.drawable.bg_logo_placeholder)
                        .into(tile.image);
                tile.name.setText(food.getName());
                tile.price.setText(context.getString(
                        R.string.restaurant_posting_regular_price, Formats.price(food.getRegularPrice())));
            }
            tile.getRoot().setChecked(Objects.equals(id, selectedId));
            tile.getRoot().setOnClickListener(v -> onSelect.accept(id));
        }
    }
}
