package com.shayanalejandra.nouri.ui.client.home;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.shayanalejandra.nouri.ui.client.branch.PostingListItem;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.Collections;
import java.util.List;

/** Everything the client Home tab needs to draw itself. Immutable, like LoginUiState. */
public final class ClientHomeUiState {

    /** Today's food is loading: show the progress bar. */
    public final boolean loading;

    /** The client's name for the greeting, or null until it's loaded. */
    @Nullable public final String name;

    /** The rows to show: all of today's food, or what matches the search. */
    @NonNull public final List<PostingListItem> postings;

    /** Why the list is empty ("nothing today" or "no matches"), or null to show the list. */
    @Nullable @StringRes public final Integer emptyText;

    /** Units in the cart, for the cart button's badge. */
    public final int cartCount;

    /** Unread notifications, for the bell's badge. */
    public final long unreadCount;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    ClientHomeUiState(boolean loading, @Nullable String name,
                      @NonNull List<PostingListItem> postings, @Nullable Integer emptyText,
                      int cartCount, long unreadCount, @Nullable UiMessage message) {
        this.loading = loading;
        this.name = name;
        this.postings = postings;
        this.emptyText = emptyText;
        this.cartCount = cartCount;
        this.unreadCount = unreadCount;
        this.message = message;
    }

    static ClientHomeUiState idle() {
        return new ClientHomeUiState(false, null, Collections.emptyList(), null, 0, 0, null);
    }

    ClientHomeUiState withLoading(boolean loading) {
        return new ClientHomeUiState(loading, name, postings, emptyText, cartCount, unreadCount, message);
    }

    ClientHomeUiState withName(@Nullable String name) {
        return new ClientHomeUiState(loading, name, postings, emptyText, cartCount, unreadCount, message);
    }

    /** A new list to show; emptyText is used only if the list is empty. */
    ClientHomeUiState withPostings(@NonNull List<PostingListItem> postings,
                                   @StringRes int emptyText) {
        return new ClientHomeUiState(loading, name, postings,
                postings.isEmpty() ? emptyText : null, cartCount, unreadCount, message);
    }

    ClientHomeUiState withCartCount(int cartCount) {
        return new ClientHomeUiState(loading, name, postings, emptyText, cartCount, unreadCount, message);
    }

    ClientHomeUiState withUnreadCount(long unreadCount) {
        return new ClientHomeUiState(loading, name, postings, emptyText, cartCount, unreadCount, message);
    }

    ClientHomeUiState withMessage(@Nullable UiMessage message) {
        return new ClientHomeUiState(loading, name, postings, emptyText, cartCount, unreadCount, message);
    }
}
