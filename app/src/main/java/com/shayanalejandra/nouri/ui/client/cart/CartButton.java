package com.shayanalejandra.nouri.ui.client.cart;

import android.view.View;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.ViewCartButtonBinding;

/**
 * The cart button (view_cart_button.xml) shown in the top bar of the client's Home tab and
 * branch page: a cart icon with a badge counting the units in the cart.
 */
public final class CartButton {

    private CartButton() {}

    /** Shows the count on the badge, or hides the badge when the cart is empty. */
    public static void render(@NonNull ViewCartButtonBinding button, int count) {
        button.cartCount.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
        // Past 99 the badge would be too wide, so it says "99+".
        button.cartCount.setText(count > 99 ? "99+" : String.valueOf(count));
        button.cartIcon.setContentDescription(button.getRoot().getResources()
                .getQuantityString(R.plurals.client_cart_button_description, count, count));
    }
}
