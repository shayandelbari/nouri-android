package com.shayanalejandra.nouri.ui.client.branch;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.Collections;
import java.util.List;

/** Everything the branch page needs to draw itself. Immutable, like LoginUiState. */
public final class ClientBranchUiState {

    /** Loading the food, or a cart/favorite request is on its way: show the progress bar. */
    public final boolean loading;

    /** For the header. Start as the screen's arguments, then come from the server. */
    @Nullable public final String restaurantName;
    @Nullable public final String branchName;

    /** Whether this branch is one of the client's favorites (filled heart). */
    public final boolean favorite;

    /** The branch's food. */
    @NonNull public final List<PostingListItem> postings;

    /** Why there's no food to show, or null to show the list. */
    @Nullable @StringRes public final Integer emptyText;

    /** Units in the cart, for the cart button's badge. */
    public final int cartCount;

    /**
     * One-time event: the client tapped Add while the cart holds another branch's food.
     * The screen asks whether to empty the cart first, then calls onReplaceCartAsked().
     */
    public final boolean askReplaceCart;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    ClientBranchUiState(boolean loading, @Nullable String restaurantName,
                        @Nullable String branchName, boolean favorite,
                        @NonNull List<PostingListItem> postings, @Nullable Integer emptyText,
                        int cartCount, boolean askReplaceCart, @Nullable UiMessage message) {
        this.loading = loading;
        this.restaurantName = restaurantName;
        this.branchName = branchName;
        this.favorite = favorite;
        this.postings = postings;
        this.emptyText = emptyText;
        this.cartCount = cartCount;
        this.askReplaceCart = askReplaceCart;
        this.message = message;
    }

    /** The first state, with the names the screen was opened with (so the header shows right away). */
    static ClientBranchUiState initial(@Nullable String restaurantName, @Nullable String branchName) {
        return new ClientBranchUiState(false, restaurantName, branchName, false,
                Collections.emptyList(), null, 0, false, null);
    }

    ClientBranchUiState withLoading(boolean loading) {
        return new ClientBranchUiState(loading, restaurantName, branchName, favorite, postings,
                emptyText, cartCount, askReplaceCart, message);
    }

    ClientBranchUiState withNames(@Nullable String restaurantName, @Nullable String branchName) {
        return new ClientBranchUiState(loading, restaurantName, branchName, favorite, postings,
                emptyText, cartCount, askReplaceCart, message);
    }

    ClientBranchUiState withFavorite(boolean favorite) {
        return new ClientBranchUiState(loading, restaurantName, branchName, favorite, postings,
                emptyText, cartCount, askReplaceCart, message);
    }

    /** A new food list; emptyText is used only if the list is empty. */
    ClientBranchUiState withPostings(@NonNull List<PostingListItem> postings,
                                     @StringRes int emptyText) {
        return new ClientBranchUiState(loading, restaurantName, branchName, favorite, postings,
                postings.isEmpty() ? emptyText : null, cartCount, askReplaceCart, message);
    }

    ClientBranchUiState withCartCount(int cartCount) {
        return new ClientBranchUiState(loading, restaurantName, branchName, favorite, postings,
                emptyText, cartCount, askReplaceCart, message);
    }

    ClientBranchUiState withAskReplaceCart(boolean askReplaceCart) {
        return new ClientBranchUiState(loading, restaurantName, branchName, favorite, postings,
                emptyText, cartCount, askReplaceCart, message);
    }

    ClientBranchUiState withMessage(@Nullable UiMessage message) {
        return new ClientBranchUiState(loading, restaurantName, branchName, favorite, postings,
                emptyText, cartCount, askReplaceCart, message);
    }
}
