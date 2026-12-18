package com.shayanalejandra.nouri.ui.client.branch;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.catalogue.PostingRepository;
import com.shayanalejandra.nouri.data.client.ClientRepository;
import com.shayanalejandra.nouri.data.client.FavoriteRepository;
import com.shayanalejandra.nouri.data.order.CartRepository;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.data.remote.dto.CartResponse;
import com.shayanalejandra.nouri.data.remote.dto.ClientResponse;
import com.shayanalejandra.nouri.data.remote.dto.FavoriteResponse;
import com.shayanalejandra.nouri.data.remote.dto.PostingResponse;
import com.shayanalejandra.nouri.data.restaurant.BranchRepository;
import com.shayanalejandra.nouri.data.restaurant.BranchStatus;
import com.shayanalejandra.nouri.data.shared.Allergen;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The branch page's logic and state (client only). Clients deal with branches, not restaurants:
 * a branch is where the food is sold and picked up. From here the client saves the branch to
 * their favorites and adds its food to their cart.
 *
 * The cart can only hold food from one branch (the server enforces it). The app checks it first,
 * so it can ask "empty your cart?" instead of showing an error.
 */
public class ClientBranchViewModel extends ViewModel {

    private final String branchId;
    @Nullable private final String logoUrl;

    private final ClientRepository clientRepository;
    private final BranchRepository branchRepository;
    private final PostingRepository postingRepository;
    private final FavoriteRepository favoriteRepository;
    private final CartRepository cartRepository;

    private final MutableLiveData<ClientBranchUiState> state;

    /** True once the food loaded, so coming back to the page doesn't load it again. */
    private boolean loaded;
    /** Paused by the restaurant (TEMPORARILY_CLOSED): no food for now. */
    private boolean paused;
    /** The client's allergen filter (their profile): food with these is hidden. */
    @NonNull private Set<Allergen> hiddenAllergens = EnumSet.noneOf(Allergen.class);
    /** The branch's postings as the server sent them; null until loaded. */
    @Nullable private List<PostingResponse> branchPostings;
    /** The branch the cart's food comes from, or null when the cart is empty. */
    @Nullable private String cartBranchId;
    /** Posting id -> units of it in the cart. */
    @NonNull private Map<String, Integer> cartQuantities = new HashMap<>();
    /** Food waiting for the client's answer to "empty your cart?". */
    @Nullable private PostingListItem pendingAdd;

    public ClientBranchViewModel(@NonNull String branchId, @Nullable String restaurantName,
                                 @Nullable String branchName, @Nullable String logoUrl,
                                 @NonNull ClientRepository clientRepository,
                                 @NonNull BranchRepository branchRepository,
                                 @NonNull PostingRepository postingRepository,
                                 @NonNull FavoriteRepository favoriteRepository,
                                 @NonNull CartRepository cartRepository) {
        this.branchId = branchId;
        this.logoUrl = logoUrl;
        this.clientRepository = clientRepository;
        this.branchRepository = branchRepository;
        this.postingRepository = postingRepository;
        this.favoriteRepository = favoriteRepository;
        this.cartRepository = cartRepository;
        this.state = new MutableLiveData<>(ClientBranchUiState.initial(restaurantName, branchName));
    }

    @NonNull
    public LiveData<ClientBranchUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with initial(). */
    @NonNull
    private ClientBranchUiState current() {
        ClientBranchUiState current = state.getValue();
        return current == null ? ClientBranchUiState.initial(null, null) : current;
    }

    /**
     * Called every time the page is shown. The cart and favorites are reloaded (they may have
     * changed on the cart screen or the Favorites tab); the food only the first time.
     */
    public void start() {
        loadCart();
        loadFavorites();
        if (!loaded && !current().loading) loadAllergensThenBranch();
    }

    // The branch and its food

    /** Step 1: the client's allergen filter. Step 2: the branch (names, paused?). Step 3: its food. */
    private void loadAllergensThenBranch() {
        state.setValue(current().withLoading(true));
        clientRepository.getProfile(new ApiCallback<ClientResponse>() {
            @Override
            public void onSuccess(@NonNull ClientResponse profile) {
                Set<Allergen> hidden = EnumSet.noneOf(Allergen.class);
                for (Allergen allergen : profile.getAllergenFilter()) {
                    if (allergen != null) hidden.add(allergen);   // null = unknown to this app version
                }
                hiddenAllergens = hidden;
                loadBranch();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // The page still works without the filter, so carry on and show all the food.
                loadBranch();
            }
        });
    }

    private void loadBranch() {
        branchRepository.getBranch(branchId, new ApiCallback<BranchResponse>() {
            @Override
            public void onSuccess(@NonNull BranchResponse branch) {
                paused = branch.getStatus() == BranchStatus.TEMPORARILY_CLOSED;
                state.setValue(current().withNames(branch.getRestaurantName(), branch.getName()));
                loadPostings();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                if (error == ApiError.NOT_FOUND) {
                    // The branch is gone: nothing to show or buy here.
                    loaded = true;
                    state.setValue(current().withLoading(false)
                            .withPostings(new ArrayList<>(), R.string.client_branch_unavailable));
                } else {
                    // The names from the arguments are enough: still show the food.
                    loadPostings();
                }
            }
        });
    }

    private void loadPostings() {
        state.setValue(current().withLoading(true));
        postingRepository.getBranchPostings(branchId, new ApiCallback<List<PostingResponse>>() {
            @Override
            public void onSuccess(@NonNull List<PostingResponse> postings) {
                loaded = true;
                branchPostings = postings;
                state.setValue(current().withLoading(false));
                showPostings();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                showError(error);
            }
        });
    }

    /**
     * Publishes the branch's food as rows: only what can be bought right now, without the food the
     * client's allergen filter hides, and with how many of each are already in the cart.
     * Called again when the cart changes.
     */
    private void showPostings() {
        if (branchPostings == null) return;
        ClientBranchUiState now = current();
        List<PostingListItem> items = new ArrayList<>();
        boolean anyHidden = false;
        for (PostingResponse posting : branchPostings) {
            if (posting.getId() == null || posting.getFoodName() == null) continue;
            if (!PostingRules.isAvailableNow(posting)) continue;
            if (PostingRules.hasAllergen(posting, hiddenAllergens)) {
                anyHidden = true;
                continue;
            }
            Integer inCart = cartQuantities.get(posting.getId());
            items.add(new PostingListItem(posting.getId(), branchId, posting.getFoodName(),
                    posting.getFoodDescription(),
                    posting.getImage() == null ? null : posting.getImage().getUrl(),
                    now.restaurantName, now.branchName, logoUrl,
                    posting.getPrice(), posting.getOriginalPrice(), posting.getInventory(),
                    // No hours here (null): they're only shown on the Home tab.
                    posting.getExpiryDate(), inCart == null ? 0 : inCart, null));
        }
        int emptyText = paused ? R.string.client_branch_paused
                : anyHidden ? R.string.client_branch_all_hidden : R.string.client_branch_no_food;
        state.setValue(current().withPostings(items, emptyText));
    }

    // Favorite

    private void loadFavorites() {
        favoriteRepository.getFavorites(new ApiCallback<List<FavoriteResponse>>() {
            @Override
            public void onSuccess(@NonNull List<FavoriteResponse> favorites) {
                boolean favorite = false;
                for (FavoriteResponse saved : favorites) {
                    if (branchId.equals(saved.getBranchId())) favorite = true;
                }
                state.setValue(current().withFavorite(favorite));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // Not worth a toast: the heart just stays as it is.
            }
        });
    }

    /** The heart was tapped: save this branch to the favorites, or remove it. */
    public void toggleFavorite() {
        if (current().loading) return;
        state.setValue(current().withLoading(true));
        if (current().favorite) {
            favoriteRepository.removeFavorite(branchId, new ApiCallback<NoContent>() {
                @Override
                public void onSuccess(@NonNull NoContent result) {
                    setFavorite(false);
                }

                @Override
                public void onError(@NonNull ApiError error) {
                    // NOT_FOUND: it already wasn't a favorite, which is what the client wanted.
                    if (error == ApiError.NOT_FOUND) setFavorite(false);
                    else showError(error);
                }
            });
        } else {
            favoriteRepository.addFavorite(branchId, new ApiCallback<FavoriteResponse>() {
                @Override
                public void onSuccess(@NonNull FavoriteResponse result) {
                    setFavorite(true);
                }

                @Override
                public void onError(@NonNull ApiError error) {
                    // CONFLICT: it already was a favorite (e.g. saved on another device).
                    if (error == ApiError.CONFLICT) setFavorite(true);
                    else showError(error);
                }
            });
        }
    }

    private void setFavorite(boolean favorite) {
        state.setValue(current().withLoading(false).withFavorite(favorite).withMessage(UiMessage.success(
                favorite ? R.string.client_favorite_added : R.string.client_favorite_removed)));
    }

    // Cart

    private void loadCart() {
        cartRepository.getCart(new ApiCallback<CartResponse>() {
            @Override
            public void onSuccess(@NonNull CartResponse cart) {
                applyCart(cart);
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // NOT_FOUND = no cart = empty. Other errors: keep what's shown.
                if (error == ApiError.NOT_FOUND) applyCart(null);
            }
        });
    }

    /** Remembers the cart (null = empty), updates the badge and the "in your cart" counts. */
    private void applyCart(@Nullable CartResponse cart) {
        Map<String, Integer> quantities = new HashMap<>();
        int count = 0;
        if (cart != null) {
            for (CartResponse.CartLine line : cart.getItems()) {
                if (line.getPostingId() == null) continue;
                quantities.put(line.getPostingId(), line.getQuantity());
                count += line.getQuantity();
            }
        }
        cartQuantities = quantities;
        cartBranchId = quantities.isEmpty() || cart == null ? null : cart.getBranchId();
        state.setValue(current().withCartCount(count));
        showPostings();
    }

    /** Add was tapped on a food row: one more unit in the cart. */
    public void addToCart(@NonNull PostingListItem item) {
        if (current().loading) return;
        if (cartBranchId != null && !cartBranchId.equals(branchId)) {
            // The cart holds another branch's food: ask before emptying it.
            pendingAdd = item;
            state.setValue(current().withAskReplaceCart(true));
            return;
        }
        sendAdd(item);
    }

    private void sendAdd(@NonNull PostingListItem item) {
        state.setValue(current().withLoading(true));
        cartRepository.addItem(item.id, 1, new ApiCallback<CartResponse>() {
            @Override
            public void onSuccess(@NonNull CartResponse cart) {
                state.setValue(current().withLoading(false)
                        .withMessage(UiMessage.success(R.string.client_cart_added)));
                applyCart(cart);
            }

            @Override
            public void onError(@NonNull ApiError error) {
                if (error == ApiError.CONFLICT) {
                    // Sold out, past its limit per order, expired, or the cart changed elsewhere.
                    state.setValue(current().withLoading(false)
                            .withMessage(UiMessage.warning(R.string.client_cart_add_conflict)));
                    loadCart();
                } else if (error == ApiError.NOT_FOUND) {
                    // The posting is gone: show the branch's food as it is now.
                    state.setValue(current().withLoading(false)
                            .withMessage(UiMessage.warning(R.string.client_posting_gone)));
                    loadPostings();
                } else {
                    showError(error);
                }
            }
        });
    }

    /** Called by the screen once the "empty your cart?" dialog is up, so rotation doesn't open it twice. */
    public void onReplaceCartAsked() {
        if (current().askReplaceCart) {
            state.setValue(current().withAskReplaceCart(false));
        }
    }

    /** "Empty and add": clear the other branch's food, then add the waiting item. */
    public void replaceCart() {
        PostingListItem item = pendingAdd;
        pendingAdd = null;
        if (item == null) return;
        state.setValue(current().withLoading(true));
        cartRepository.clearCart(new ApiCallback<NoContent>() {
            @Override
            public void onSuccess(@NonNull NoContent result) {
                applyCart(null);
                sendAdd(item);
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // NOT_FOUND: it was already empty, which is what we wanted.
                if (error == ApiError.NOT_FOUND) {
                    applyCart(null);
                    sendAdd(item);
                } else {
                    showError(error);
                }
            }
        });
    }

    /** "Keep my cart": forget the waiting item. */
    public void keepCart() {
        pendingAdd = null;
    }

    // Messages

    private void showError(@NonNull ApiError error) {
        state.setValue(current().withLoading(false)
                .withMessage(UiMessage.error(ApiErrorMessages.of(error))));
    }

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        if (current().message != null) {
            state.setValue(current().withMessage(null));
        }
    }

    /**
     * Tells Android how to create a ClientBranchViewModel, since it needs the branch and
     * repositories in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final String branchId;
        @Nullable private final String restaurantName;
        @Nullable private final String branchName;
        @Nullable private final String logoUrl;
        private final ClientRepository clientRepository;
        private final BranchRepository branchRepository;
        private final PostingRepository postingRepository;
        private final FavoriteRepository favoriteRepository;
        private final CartRepository cartRepository;

        public Factory(@NonNull String branchId, @Nullable String restaurantName,
                       @Nullable String branchName, @Nullable String logoUrl,
                       @NonNull ClientRepository clientRepository,
                       @NonNull BranchRepository branchRepository,
                       @NonNull PostingRepository postingRepository,
                       @NonNull FavoriteRepository favoriteRepository,
                       @NonNull CartRepository cartRepository) {
            this.branchId = branchId;
            this.restaurantName = restaurantName;
            this.branchName = branchName;
            this.logoUrl = logoUrl;
            this.clientRepository = clientRepository;
            this.branchRepository = branchRepository;
            this.postingRepository = postingRepository;
            this.favoriteRepository = favoriteRepository;
            this.cartRepository = cartRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(ClientBranchViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new ClientBranchViewModel(branchId, restaurantName, branchName,
                    logoUrl, clientRepository, branchRepository, postingRepository,
                    favoriteRepository, cartRepository));
        }
    }
}
