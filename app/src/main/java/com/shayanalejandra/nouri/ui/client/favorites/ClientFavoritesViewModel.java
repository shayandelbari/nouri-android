package com.shayanalejandra.nouri.ui.client.favorites;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.client.FavoriteRepository;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.dto.FavoriteResponse;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.ArrayList;
import java.util.List;

/** The Favorites tab's logic and state: loads the client's favorites and removes them. */
public class ClientFavoritesViewModel extends ViewModel {

    private final FavoriteRepository favoriteRepository;
    private final MutableLiveData<ClientFavoritesUiState> state =
            new MutableLiveData<>(ClientFavoritesUiState.idle());

    public ClientFavoritesViewModel(@NonNull FavoriteRepository favoriteRepository) {
        this.favoriteRepository = favoriteRepository;
    }

    @NonNull
    public LiveData<ClientFavoritesUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with idle(). */
    @NonNull
    private ClientFavoritesUiState current() {
        ClientFavoritesUiState current = state.getValue();
        return current == null ? ClientFavoritesUiState.idle() : current;
    }

    /**
     * Called every time the tab is shown, so a place saved elsewhere (the branch page)
     * shows up here.
     */
    public void loadFavorites() {
        if (current().loading) return;   // already on its way
        state.setValue(current().withLoading(true));
        favoriteRepository.getFavorites(new ApiCallback<List<FavoriteResponse>>() {
            @Override
            public void onSuccess(@NonNull List<FavoriteResponse> favorites) {
                List<FavoriteListItem> items = new ArrayList<>();
                for (FavoriteResponse favorite : favorites) {
                    if (favorite.getBranchId() == null) continue;
                    items.add(new FavoriteListItem(favorite.getBranchId(),
                            favorite.getRestaurantName(), favorite.getBranchName()));
                }
                state.setValue(current().withLoading(false).withFavorites(items));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                state.setValue(current().withLoading(false)
                        .withMessage(UiMessage.error(ApiErrorMessages.of(error))));
            }
        });
    }

    /** The heart was tapped: remove this place from the favorites. */
    public void removeFavorite(@NonNull FavoriteListItem item) {
        if (current().loading) return;   // one request at a time
        state.setValue(current().withLoading(true));
        favoriteRepository.removeFavorite(item.branchId, new ApiCallback<NoContent>() {
            @Override
            public void onSuccess(@NonNull NoContent result) {
                removeFromList(item);
                state.setValue(current().withMessage(UiMessage.success(R.string.client_favorite_removed)));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                if (error == ApiError.NOT_FOUND) {
                    // It already wasn't a favorite (e.g. removed on another device): same result.
                    removeFromList(item);
                } else {
                    state.setValue(current().withLoading(false)
                            .withMessage(UiMessage.error(ApiErrorMessages.of(error))));
                }
            }
        });
    }

    /** Takes the row out of the list on screen, without loading the whole list again. */
    private void removeFromList(@NonNull FavoriteListItem item) {
        List<FavoriteListItem> remaining = new ArrayList<>(current().favorites);
        remaining.remove(item);
        state.setValue(current().withLoading(false).withFavorites(remaining));
    }

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        if (current().message != null) {
            state.setValue(current().withMessage(null));
        }
    }

    /**
     * Tells Android how to create a ClientFavoritesViewModel, since it needs a FavoriteRepository
     * in its constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final FavoriteRepository favoriteRepository;

        public Factory(@NonNull FavoriteRepository favoriteRepository) {
            this.favoriteRepository = favoriteRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(ClientFavoritesViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new ClientFavoritesViewModel(favoriteRepository));
        }
    }
}
