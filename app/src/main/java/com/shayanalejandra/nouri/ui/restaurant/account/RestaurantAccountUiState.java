package com.shayanalejandra.nouri.ui.restaurant.account;

/** Everything the restaurant Account tab needs to draw itself. Immutable, like LoginUiState. */
public final class RestaurantAccountUiState {

    /** Signing out: show the progress bar and disable the button. */
    public final boolean loading;

    /** Signed out: the screen goes back to login. Handled once. */
    public final boolean signedOut;

    private RestaurantAccountUiState(boolean loading, boolean signedOut) {
        this.loading = loading;
        this.signedOut = signedOut;
    }

    static RestaurantAccountUiState idle() {
        return new RestaurantAccountUiState(false, false);
    }

    static RestaurantAccountUiState loading() {
        return new RestaurantAccountUiState(true, false);
    }

    static RestaurantAccountUiState signedOut() {
        return new RestaurantAccountUiState(false, true);
    }
}
