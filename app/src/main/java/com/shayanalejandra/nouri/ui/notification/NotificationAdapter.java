package com.shayanalejandra.nouri.ui.notification;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.shayanalejandra.nouri.databinding.ItemNotificationBinding;
import com.shayanalejandra.nouri.ui.common.Formats;

/**
 * Draws a notifications list, one item_notification card per notification: the client's
 * notifications screen and the restaurant's home. Same kind of adapter as FavoriteAdapter. Unread rows have a dot; read ones are dimmed. A tap is reported
 * through {@link OnOpen}.
 */
public class NotificationAdapter extends ListAdapter<NotificationListItem, NotificationAdapter.RowHolder> {

    /** What the screen does when a row is tapped (it asks its ViewModel to open it or mark it read). */
    public interface OnOpen {
        void open(@NonNull NotificationListItem item);
    }

    private final OnOpen onOpen;

    public NotificationAdapter(@NonNull OnOpen onOpen) {
        super(DIFF);
        this.onOpen = onOpen;
    }

    @NonNull
    @Override
    public RowHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNotificationBinding row = ItemNotificationBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RowHolder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull RowHolder holder, int position) {
        holder.bind(getItem(position), onOpen);
    }

    /** One row's views. RecyclerView reuses rows while scrolling, so bind() sets every view. */
    static final class RowHolder extends RecyclerView.ViewHolder {

        private final ItemNotificationBinding row;

        RowHolder(@NonNull ItemNotificationBinding row) {
            super(row.getRoot());
            this.row = row;
        }

        void bind(@NonNull NotificationListItem item, @NonNull OnOpen onOpen) {
            row.title.setText(item.title);
            row.body.setText(item.body);
            row.body.setVisibility(item.body.isEmpty() ? View.GONE : View.VISIBLE);

            String when = Formats.dateTime(item.createdAt);
            row.time.setVisibility(when == null ? View.GONE : View.VISIBLE);
            row.time.setText(when);

            // Unread: the dot. Read: dimmed, so the new ones stand out.
            row.unreadDot.setVisibility(item.read ? View.INVISIBLE : View.VISIBLE);
            row.content.setAlpha(item.read ? 0.6f : 1f);

            row.getRoot().setOnClickListener(v -> onOpen.open(item));
        }
    }

    /** How DiffUtil tells rows apart (same notification) and whether one changed (same content). */
    private static final DiffUtil.ItemCallback<NotificationListItem> DIFF =
            new DiffUtil.ItemCallback<NotificationListItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull NotificationListItem a, @NonNull NotificationListItem b) {
                    return a.id.equals(b.id);
                }

                @Override
                public boolean areContentsTheSame(@NonNull NotificationListItem a, @NonNull NotificationListItem b) {
                    return a.equals(b);
                }
            };
}
