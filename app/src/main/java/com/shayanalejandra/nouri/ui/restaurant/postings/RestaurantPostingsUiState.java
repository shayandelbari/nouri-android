package com.shayanalejandra.nouri.ui.restaurant.postings;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.Collections;
import java.util.List;

/** Everything the restaurant's Postings tab needs to draw itself. Immutable, like LoginUiState. */
public final class RestaurantPostingsUiState {

    /** The first load, or publishing or cancelling one: show the progress bar. */
    public final boolean loading;

    /** Which list is shown: the drafts, or what's on sale. */
    public final boolean showDrafts;

    /** The rows of that list. */
    @NonNull public final List<RestaurantPostingItem> postings;

    /** How many drafts there are, whichever list is shown. */
    public final int draftCount;

    /** They loaded and this list has none: show its "nothing here" text. */
    public final boolean empty;

    /** A message to show once as a toast, or null. */
    @Nullable public final UiMessage message;

    private RestaurantPostingsUiState(boolean loading, boolean showDrafts,
                                      @NonNull List<RestaurantPostingItem> postings, int draftCount,
                                      boolean empty, @Nullable UiMessage message) {
        this.loading = loading;
        this.showDrafts = showDrafts;
        this.postings = postings;
        this.draftCount = draftCount;
        this.empty = empty;
        this.message = message;
    }

    static RestaurantPostingsUiState idle() {
        return new RestaurantPostingsUiState(false, false, Collections.emptyList(), 0, false, null);
    }

    RestaurantPostingsUiState withLoading(boolean loading) {
        return new RestaurantPostingsUiState(loading, showDrafts, postings, draftCount, empty, message);
    }

    /** Switches lists before the postings loaded: nothing to show yet. */
    RestaurantPostingsUiState withShowDrafts(boolean showDrafts) {
        return new RestaurantPostingsUiState(loading, showDrafts, postings, draftCount, empty, message);
    }

    RestaurantPostingsUiState withPostings(boolean showDrafts, @NonNull List<RestaurantPostingItem> postings,
                                           int draftCount) {
        return new RestaurantPostingsUiState(loading, showDrafts, postings, draftCount, postings.isEmpty(), message);
    }

    RestaurantPostingsUiState withMessage(@Nullable UiMessage message) {
        return new RestaurantPostingsUiState(loading, showDrafts, postings, draftCount, empty, message);
    }
}
