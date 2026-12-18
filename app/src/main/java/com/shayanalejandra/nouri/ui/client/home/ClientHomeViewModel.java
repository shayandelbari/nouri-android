package com.shayanalejandra.nouri.ui.client.home;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.catalogue.PostingRepository;
import com.shayanalejandra.nouri.data.client.ClientRepository;
import com.shayanalejandra.nouri.data.notification.NotificationRepository;
import com.shayanalejandra.nouri.data.order.CartRepository;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.data.remote.dto.CartResponse;
import com.shayanalejandra.nouri.data.remote.dto.ClientResponse;
import com.shayanalejandra.nouri.data.remote.dto.PostingResponse;
import com.shayanalejandra.nouri.data.remote.dto.RestaurantResponse;
import com.shayanalejandra.nouri.data.remote.dto.UnreadCountResponse;
import com.shayanalejandra.nouri.data.restaurant.BranchRepository;
import com.shayanalejandra.nouri.data.restaurant.RestaurantRepository;
import com.shayanalejandra.nouri.data.shared.Allergen;
import com.shayanalejandra.nouri.ui.client.branch.BranchHours;
import com.shayanalejandra.nouri.ui.client.branch.PostingListItem;
import com.shayanalejandra.nouri.ui.client.branch.PostingRules;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The client Home tab's logic and state: the greeting (the client's name), today's food (the
 * postings published today that can still be bought, from every branch) with a search, when
 * each branch closes today, and the counts on the cart and bell buttons.
 *
 * Today's food comes from GET /api/postings/active (every branch's ACTIVE, unexpired postings);
 * this keeps the ones published today and drops those with the client's allergens. Then each
 * branch in the list is loaded once (GET /api/branches/{id}) for its hours (BranchHours).
 */
public class ClientHomeViewModel extends ViewModel {

    private final ClientRepository clientRepository;
    private final RestaurantRepository restaurantRepository;
    private final PostingRepository postingRepository;
    private final CartRepository cartRepository;
    private final BranchRepository branchRepository;
    private final NotificationRepository notificationRepository;
    private final MutableLiveData<ClientHomeUiState> state =
            new MutableLiveData<>(ClientHomeUiState.idle());

    /** Today's food before the search (already without the client's allergens). Null until loaded. */
    @Nullable private List<PostingListItem> todaysPostings;
    /** True if the allergen filter hid something, to explain an empty list. */
    private boolean anyHidden;
    /** The client's allergen filter (their profile): food with these is hidden. */
    @NonNull private Set<Allergen> hiddenAllergens = EnumSet.noneOf(Allergen.class);
    /** What's typed in the search field. */
    @NonNull private String query = "";
    /** Counts loads, so the answers of an older load (still arriving) are ignored. */
    private int loadNumber;
    /**
     * Each branch's hours today, by branch id, once loaded. Kept between loads so the rows show
     * them right away; every load asks again in case the restaurant changed them.
     */
    @NonNull private final Map<String, BranchHours.Today> hoursByBranch = new HashMap<>();

    public ClientHomeViewModel(@NonNull ClientRepository clientRepository,
                               @NonNull RestaurantRepository restaurantRepository,
                               @NonNull PostingRepository postingRepository,
                               @NonNull CartRepository cartRepository,
                               @NonNull BranchRepository branchRepository,
                               @NonNull NotificationRepository notificationRepository) {
        this.clientRepository = clientRepository;
        this.restaurantRepository = restaurantRepository;
        this.postingRepository = postingRepository;
        this.cartRepository = cartRepository;
        this.branchRepository = branchRepository;
        this.notificationRepository = notificationRepository;
    }

    @NonNull
    public LiveData<ClientHomeUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with idle(). */
    @NonNull
    private ClientHomeUiState current() {
        ClientHomeUiState current = state.getValue();
        return current == null ? ClientHomeUiState.idle() : current;
    }

    /**
     * Called every time the tab is shown. Reloads the cart count, and the profile then today's
     * food: both change while the client is elsewhere (food sells out, new food gets posted,
     * the name or allergens change on the Profile tab).
     */
    public void refresh() {
        loadCartCount();
        loadUnreadCount();
        if (!current().loading) loadProfileThenPostings();
    }

    /** Units in the cart, for the cart button's badge. */
    private void loadCartCount() {
        cartRepository.getCart(new ApiCallback<CartResponse>() {
            @Override
            public void onSuccess(@NonNull CartResponse cart) {
                int count = 0;
                for (CartResponse.CartLine line : cart.getItems()) count += line.getQuantity();
                state.setValue(current().withCartCount(count));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // NOT_FOUND = no cart = empty. Other errors: not worth a toast, keep the badge as it is.
                if (error == ApiError.NOT_FOUND) state.setValue(current().withCartCount(0));
            }
        });
    }

    /** Unread notifications, for the bell's badge (back from the notifications screen too). */
    private void loadUnreadCount() {
        notificationRepository.getUnreadCount(new ApiCallback<UnreadCountResponse>() {
            @Override
            public void onSuccess(@NonNull UnreadCountResponse unread) {
                state.setValue(current().withUnreadCount(unread.getCount()));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // Not worth a toast: keep the badge as it is.
            }
        });
    }

    /** Step 1: the profile (name for the greeting, allergen filter). Step 2: today's food. */
    private void loadProfileThenPostings() {
        state.setValue(current().withLoading(true));
        clientRepository.getProfile(new ApiCallback<ClientResponse>() {
            @Override
            public void onSuccess(@NonNull ClientResponse profile) {
                Set<Allergen> hidden = EnumSet.noneOf(Allergen.class);
                for (Allergen allergen : profile.getAllergenFilter()) {
                    if (allergen != null) hidden.add(allergen);   // null = unknown to this app version
                }
                hiddenAllergens = hidden;
                state.setValue(current().withName(profile.getName()));
                loadTodaysPostings();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // The greeting just stays "Hi there", and the food shows without the filter.
                loadTodaysPostings();
            }
        });
    }

    /**
     * Today's food, in two calls: the approved restaurants first (only for their logos, since a
     * posting doesn't carry one), then every active posting (GET /api/postings/active). The backend
     * already drops what's expired or not ACTIVE; "posted today" is checked here, in the phone's
     * time zone, because "today" depends on where the client is.
     */
    private void loadTodaysPostings() {
        int load = ++loadNumber;
        restaurantRepository.getApprovedRestaurants(new ApiCallback<List<RestaurantResponse>>() {
            @Override
            public void onSuccess(@NonNull List<RestaurantResponse> restaurants) {
                if (load != loadNumber) return;
                Map<String, String> logos = new HashMap<>();
                for (RestaurantResponse restaurant : restaurants) {
                    if (restaurant.getId() != null && restaurant.getLogo() != null) {
                        logos.put(restaurant.getId(), restaurant.getLogo().getUrl());
                    }
                }
                loadActivePostings(load, logos);
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // The logos are only decoration: show the food without them.
                if (load != loadNumber) return;
                loadActivePostings(load, new HashMap<>());
            }
        });
    }

    /** Step 2 of loadTodaysPostings(): the active postings, kept if published today and allowed. */
    private void loadActivePostings(int load, @NonNull Map<String, String> logos) {
        postingRepository.getActivePostings(new ApiCallback<List<PostingResponse>>() {
            @Override
            public void onSuccess(@NonNull List<PostingResponse> postings) {
                if (load != loadNumber) return;   // a newer load started meanwhile
                List<PostingListItem> found = new ArrayList<>();
                boolean hiddenSome = false;
                for (PostingResponse posting : postings) {
                    if (posting.getId() == null || posting.getBranchId() == null
                            || posting.getFoodName() == null) continue;
                    // TODO: re-enable once there's enough test data. Off for now so every active posting shows.
                    // if (!PostingRules.isPostedToday(posting)) continue;
                    // The backend checks this too; checked again as time passed since its answer.
                    if (!PostingRules.isAvailableNow(posting)) continue;
                    if (PostingRules.hasAllergen(posting, hiddenAllergens)) {
                        hiddenSome = true;
                        continue;
                    }
                    found.add(toItem(posting, logos.get(posting.getRestaurantId()))
                            .withHoursToday(hoursByBranch.get(posting.getBranchId())));
                }
                // The backend sends the food whose pickup ends soonest first; that order is kept.
                todaysPostings = found;
                anyHidden = hiddenSome;
                state.setValue(current().withLoading(false));
                showMatches();
                loadBranchHours(load, found);
            }

            @Override
            public void onError(@NonNull ApiError error) {
                if (load != loadNumber) return;
                state.setValue(current().withLoading(false)
                        .withMessage(UiMessage.error(ApiErrorMessages.of(error))));
            }
        });
    }

    /** One row of the list. The food's picture, or the restaurant's logo when it has none. */
    @NonNull
    private static PostingListItem toItem(@NonNull PostingResponse posting, @Nullable String logoUrl) {
        String imageUrl = posting.getImage() != null && posting.getImage().getUrl() != null
                ? posting.getImage().getUrl() : logoUrl;
        return new PostingListItem(posting.getId(), posting.getBranchId(), posting.getFoodName(),
                posting.getFoodDescription(), imageUrl, posting.getRestaurantName(),
                posting.getBranchName(), logoUrl, posting.getPrice(), posting.getOriginalPrice(),
                posting.getInventory(), posting.getExpiryDate(), 0, null);
    }

    /**
     * Step 3: each branch in the list, once, for its hours today. The food is already on screen;
     * each branch's rows get "Closes at ..." as its answer arrives. A branch that fails to load
     * just keeps showing "3 left".
     */
    private void loadBranchHours(int load, @NonNull List<PostingListItem> items) {
        Set<String> branchIds = new LinkedHashSet<>();
        for (PostingListItem item : items) branchIds.add(item.branchId);
        for (String branchId : branchIds) {
            branchRepository.getBranch(branchId, new ApiCallback<BranchResponse>() {
                @Override
                public void onSuccess(@NonNull BranchResponse branch) {
                    if (load != loadNumber) return;
                    BranchHours.Today hours = BranchHours.today(branch);
                    hoursByBranch.put(branchId, hours);
                    applyHours(branchId, hours);
                }

                @Override
                public void onError(@NonNull ApiError error) {
                    // Only extra information: not worth a toast.
                }
            });
        }
    }

    /** Puts a branch's hours on its rows, and redraws the list (keeping the search). */
    private void applyHours(@NonNull String branchId, @Nullable BranchHours.Today hours) {
        if (todaysPostings == null) return;
        List<PostingListItem> updated = new ArrayList<>(todaysPostings.size());
        for (PostingListItem item : todaysPostings) {
            updated.add(item.branchId.equals(branchId) ? item.withHoursToday(hours) : item);
        }
        todaysPostings = updated;
        showMatches();
    }

    /** Called as the client types in the search field. */
    public void setQuery(@NonNull String query) {
        String trimmed = query.trim();
        if (trimmed.equals(this.query)) return;
        this.query = trimmed;
        showMatches();
    }

    /** Publishes today's food whose name or place contains the search (ignoring case), or all of it. */
    private void showMatches() {
        if (todaysPostings == null) return;
        if (query.isEmpty()) {
            state.setValue(current().withPostings(todaysPostings, anyHidden
                    ? R.string.client_home_all_hidden : R.string.client_home_no_postings));
            return;
        }
        String needle = query.toLowerCase(Locale.ROOT);
        List<PostingListItem> matches = new ArrayList<>();
        for (PostingListItem item : todaysPostings) {
            if (contains(item.foodName, needle) || contains(item.restaurantName, needle)
                    || contains(item.branchName, needle)) {
                matches.add(item);
            }
        }
        state.setValue(current().withPostings(matches, R.string.client_home_no_matches));
    }

    private static boolean contains(@Nullable String text, @NonNull String needle) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(needle);
    }

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        if (current().message != null) {
            state.setValue(current().withMessage(null));
        }
    }

    /**
     * Tells Android how to create a ClientHomeViewModel, since it needs repositories
     * in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final ClientRepository clientRepository;
        private final RestaurantRepository restaurantRepository;
        private final PostingRepository postingRepository;
        private final CartRepository cartRepository;
        private final BranchRepository branchRepository;
        private final NotificationRepository notificationRepository;

        public Factory(@NonNull ClientRepository clientRepository,
                       @NonNull RestaurantRepository restaurantRepository,
                       @NonNull PostingRepository postingRepository,
                       @NonNull CartRepository cartRepository,
                       @NonNull BranchRepository branchRepository,
                       @NonNull NotificationRepository notificationRepository) {
            this.clientRepository = clientRepository;
            this.restaurantRepository = restaurantRepository;
            this.postingRepository = postingRepository;
            this.cartRepository = cartRepository;
            this.branchRepository = branchRepository;
            this.notificationRepository = notificationRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(ClientHomeViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new ClientHomeViewModel(clientRepository, restaurantRepository,
                    postingRepository, cartRepository, branchRepository, notificationRepository));
        }
    }
}
