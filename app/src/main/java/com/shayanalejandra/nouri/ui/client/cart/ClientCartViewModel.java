package com.shayanalejandra.nouri.ui.client.cart;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.order.CartRepository;
import com.shayanalejandra.nouri.data.order.TransactionRepository;
import com.shayanalejandra.nouri.data.order.TransactionStatus;
import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiError;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.data.remote.dto.CartResponse;
import com.shayanalejandra.nouri.data.remote.dto.PaymentResponse;
import com.shayanalejandra.nouri.data.remote.dto.TransactionResponse;
import com.shayanalejandra.nouri.data.restaurant.BranchRepository;
import com.shayanalejandra.nouri.ui.common.ApiErrorMessages;
import com.shayanalejandra.nouri.ui.common.UiMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The cart screen's logic and state (client only): change quantities, remove food, check out,
 * then pay with Stripe.
 *
 * The order flow on the server: checkout turns the cart into an order waiting for payment
 * (PENDING_PAYMENT) and deletes the cart; the app then asks for a payment (clientSecret) and
 * Stripe's payment sheet takes the card. Stripe tells the server the result through its webhook,
 * which marks the order PAID. An unpaid order is cancelled by the server after a while, and a
 * client has one order in progress at a time.
 */
public class ClientCartViewModel extends ViewModel {

    /** How Stripe's payment sheet ended. The screen translates Stripe's result into this. */
    public enum PaymentOutcome {
        COMPLETED,
        CANCELED,
        FAILED
    }

    private final CartRepository cartRepository;
    private final TransactionRepository transactionRepository;
    private final BranchRepository branchRepository;
    private final MutableLiveData<ClientCartUiState> state =
            new MutableLiveData<>(ClientCartUiState.idle());

    /** The branch whose name is shown, so it's only loaded again when the cart's branch changes. */
    @Nullable private String shownBranchId;

    public ClientCartViewModel(@NonNull CartRepository cartRepository,
                               @NonNull TransactionRepository transactionRepository,
                               @NonNull BranchRepository branchRepository) {
        this.cartRepository = cartRepository;
        this.transactionRepository = transactionRepository;
        this.branchRepository = branchRepository;
    }

    @NonNull
    public LiveData<ClientCartUiState> getState() {
        return state;
    }

    /** The current state; never null, since the LiveData starts with idle(). */
    @NonNull
    private ClientCartUiState current() {
        ClientCartUiState current = state.getValue();
        return current == null ? ClientCartUiState.idle() : current;
    }

    /** Called every time the screen is shown: an unpaid order first, then the cart. */
    public void start() {
        if (current().loading) return;   // already on its way
        loadOrderThenCart();
    }

    // Loading

    /**
     * Step 1: an order still waiting for payment (e.g. the client closed the payment sheet and
     * left), so they can pay or cancel it here. Step 2: the cart.
     */
    private void loadOrderThenCart() {
        state.setValue(current().withLoading(true));
        transactionRepository.getMyOrders(new ApiCallback<List<TransactionResponse>>() {
            @Override
            public void onSuccess(@NonNull List<TransactionResponse> orders) {
                OrderSummary unpaid = null;
                for (TransactionResponse order : orders) {
                    if (order.getStatus() == TransactionStatus.PENDING_PAYMENT) {
                        unpaid = OrderSummary.from(order);
                        break;
                    }
                }
                // Keep an order just paid on this screen (to show its pickup code); else show the unpaid one.
                OrderSummary shown = current().order;
                if (shown == null || shown.status != TransactionStatus.PAID) {
                    state.setValue(current().withOrder(unpaid));
                }
                loadCart();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // The cart still works without it, so carry on.
                loadCart();
            }
        });
    }

    private void loadCart() {
        state.setValue(current().withLoading(true));
        cartRepository.getCart(new ApiCallback<CartResponse>() {
            @Override
            public void onSuccess(@NonNull CartResponse cart) {
                state.setValue(current().withLoading(false));
                applyCart(cart);
            }

            @Override
            public void onError(@NonNull ApiError error) {
                if (error == ApiError.NOT_FOUND) {
                    // No cart = empty cart (the server deletes it with its last item).
                    state.setValue(current().withLoading(false));
                    applyCart(null);
                } else {
                    showError(error);
                }
            }
        });
    }

    /** Publishes the cart (null = empty) and loads the name of its branch if it changed. */
    private void applyCart(@Nullable CartResponse cart) {
        List<CartLineItem> lines = new ArrayList<>();
        if (cart != null) {
            for (CartResponse.CartLine line : cart.getItems()) {
                if (line.getPostingId() == null) continue;
                lines.add(new CartLineItem(line.getPostingId(), line.getFoodName(), line.getPrice(),
                        line.getQuantity(), line.getLineTotal(), line.isAvailable()));
            }
        }
        state.setValue(current().withCart(lines, cart == null ? 0 : cart.getSubtotal()));

        String branchId = lines.isEmpty() || cart == null ? null : cart.getBranchId();
        if (!Objects.equals(branchId, shownBranchId)) {
            shownBranchId = branchId;
            state.setValue(current().withPlace(null, null));
            if (branchId != null) loadPlace(branchId);
        }
    }

    /** The restaurant and branch names for "Pick up at ..." (the cart itself only has the branch id). */
    private void loadPlace(@NonNull String branchId) {
        branchRepository.getBranch(branchId, new ApiCallback<BranchResponse>() {
            @Override
            public void onSuccess(@NonNull BranchResponse branch) {
                if (!branchId.equals(shownBranchId)) return;   // the cart changed meanwhile
                state.setValue(current().withPlace(branch.getRestaurantName(), branch.getName()));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // Not worth a toast: the line just isn't shown.
            }
        });
    }

    // Changing the cart

    /** "+" on a row: one more unit. */
    public void increase(@NonNull CartLineItem line) {
        setQuantity(line, line.quantity + 1);
    }

    /** "-" on a row: one less unit, or remove it if it was the last one. */
    public void decrease(@NonNull CartLineItem line) {
        if (line.quantity <= 1) remove(line);
        else setQuantity(line, line.quantity - 1);
    }

    private void setQuantity(@NonNull CartLineItem line, int quantity) {
        if (current().loading) return;   // one request at a time
        state.setValue(current().withLoading(true));
        cartRepository.updateQuantity(line.postingId, quantity, new ApiCallback<CartResponse>() {
            @Override
            public void onSuccess(@NonNull CartResponse cart) {
                state.setValue(current().withLoading(false));
                applyCart(cart);
            }

            @Override
            public void onError(@NonNull ApiError error) {
                if (error == ApiError.CONFLICT) {
                    // Not that many left, over the limit per order, or no longer on sale.
                    state.setValue(current().withLoading(false)
                            .withMessage(UiMessage.warning(R.string.client_cart_quantity_conflict)));
                } else if (error == ApiError.NOT_FOUND) {
                    loadCart();   // the cart changed elsewhere: show it as it is now
                } else {
                    showError(error);
                }
            }
        });
    }

    /** The remove button on a row. */
    public void remove(@NonNull CartLineItem line) {
        if (current().loading) return;
        state.setValue(current().withLoading(true));
        cartRepository.removeItem(line.postingId, new ApiCallback<NoContent>() {
            @Override
            public void onSuccess(@NonNull NoContent result) {
                loadCart();   // reloaded rather than edited here: removing the last item deletes the cart
            }

            @Override
            public void onError(@NonNull ApiError error) {
                if (error == ApiError.NOT_FOUND) loadCart();   // it was already gone
                else showError(error);
            }
        });
    }

    /** "Empty cart" (after the screen asked to confirm). */
    public void clearCart() {
        if (current().loading) return;
        state.setValue(current().withLoading(true));
        cartRepository.clearCart(new ApiCallback<NoContent>() {
            @Override
            public void onSuccess(@NonNull NoContent result) {
                state.setValue(current().withLoading(false));
                applyCart(null);
            }

            @Override
            public void onError(@NonNull ApiError error) {
                if (error == ApiError.NOT_FOUND) {
                    state.setValue(current().withLoading(false));
                    applyCart(null);
                } else {
                    showError(error);
                }
            }
        });
    }

    // Ordering and paying

    /** "Checkout": place the order, then open the payment right away. */
    public void checkout() {
        if (current().loading || current().lines.isEmpty()) return;
        state.setValue(current().withLoading(true));
        cartRepository.checkout(new ApiCallback<TransactionResponse>() {
            @Override
            public void onSuccess(@NonNull TransactionResponse order) {
                // The server deleted the cart: it's an order now.
                applyCart(null);
                OrderSummary summary = OrderSummary.from(order);
                state.setValue(current().withOrder(summary));
                if (summary != null) requestPayment(summary.id);
                else state.setValue(current().withLoading(false));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                if (error == ApiError.CONFLICT) {
                    // Another order is in progress, or something in the cart can't be bought anymore.
                    state.setValue(current().withLoading(false)
                            .withMessage(UiMessage.warning(R.string.client_checkout_conflict)));
                    loadOrderThenCart();
                } else if (error == ApiError.NOT_FOUND) {
                    state.setValue(current().withLoading(false));
                    applyCart(null);   // the cart was already empty
                } else {
                    showError(error);
                }
            }
        });
    }

    /** "Pay" on an order waiting for payment (e.g. after closing the payment sheet). */
    public void pay() {
        OrderSummary order = current().order;
        if (order == null || order.status != TransactionStatus.PENDING_PAYMENT || current().loading) return;
        state.setValue(current().withLoading(true));
        requestPayment(order.id);
    }

    /** Asks the server for this order's payment, then has the screen open Stripe's sheet with it. */
    private void requestPayment(@NonNull String orderId) {
        transactionRepository.startPayment(orderId, new ApiCallback<PaymentResponse>() {
            @Override
            public void onSuccess(@NonNull PaymentResponse payment) {
                if (payment.getClientSecret() == null) {
                    showError(ApiError.UNKNOWN);
                    return;
                }
                state.setValue(current().withLoading(false)
                        .withPaymentClientSecret(payment.getClientSecret()));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                if (error == ApiError.CONFLICT) {
                    // Not payable anymore: paid, cancelled, it took too long, or too late to pick it up in time.
                    state.setValue(current().withLoading(false).withOrder(null)
                            .withMessage(UiMessage.warning(R.string.client_payment_not_pending)));
                    loadOrderThenCart();
                } else {
                    showError(error);
                }
            }
        });
    }

    /** Called by the screen once the payment sheet is open, so rotation doesn't open it again. */
    public void onPaymentSheetShown() {
        if (current().paymentClientSecret != null) {
            state.setValue(current().withPaymentClientSecret(null));
        }
    }

    /** How the payment sheet ended. */
    public void onPaymentResult(@NonNull PaymentOutcome outcome) {
        OrderSummary order = current().order;
        switch (outcome) {
            case COMPLETED:
                // Stripe took the payment. The server marks the order PAID when Stripe's webhook
                // reaches it (a moment later). The order is done here: the screen opens the Orders
                // tab, where it shows with its pickup code.
                if (order != null) state.setValue(current().withOrder(order.withStatus(TransactionStatus.PAID)));
                state.setValue(current().withOpenOrders(true)
                        .withMessage(UiMessage.success(R.string.client_payment_done)));
                break;
            case CANCELED:
                // The order stays, waiting for payment: the Pay button is still there.
                state.setValue(current().withMessage(UiMessage.info(R.string.client_payment_canceled)));
                break;
            case FAILED:
            default:
                state.setValue(current().withMessage(UiMessage.error(R.string.client_payment_failed)));
                break;
        }
    }

    /** "Cancel order" on an unpaid order (after the screen asked to confirm). Its food goes back on sale. */
    public void cancelOrder() {
        OrderSummary order = current().order;
        if (order == null || current().loading) return;
        state.setValue(current().withLoading(true));
        transactionRepository.cancelOrder(order.id, new ApiCallback<TransactionResponse>() {
            @Override
            public void onSuccess(@NonNull TransactionResponse result) {
                state.setValue(current().withLoading(false).withOrder(null)
                        .withMessage(UiMessage.info(R.string.client_order_cancelled)));
            }

            @Override
            public void onError(@NonNull ApiError error) {
                if (error == ApiError.CONFLICT) {
                    // Too late: it was paid or already cancelled. Show it as it is now.
                    state.setValue(current().withLoading(false).withOrder(null)
                            .withMessage(UiMessage.warning(R.string.client_order_cancel_conflict)));
                    loadOrderThenCart();
                } else {
                    showError(error);
                }
            }
        });
    }

    // Messages

    private void showError(@NonNull ApiError error) {
        state.setValue(current().withLoading(false)
                .withMessage(UiMessage.error(ApiErrorMessages.of(error))));
    }

    /** Called by the screen once it opened the Orders tab, so rotation doesn't open it again. */
    public void onOpenOrdersHandled() {
        if (current().openOrders) {
            state.setValue(current().withOpenOrders(false));
        }
    }

    /** Called by the screen after showing the toast, so rotation doesn't show it again. */
    public void onMessageShown() {
        if (current().message != null) {
            state.setValue(current().withMessage(null));
        }
    }

    /**
     * Tells Android how to create a ClientCartViewModel, since it needs repositories in its
     * constructor and Android only knows how to call empty constructors.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final CartRepository cartRepository;
        private final TransactionRepository transactionRepository;
        private final BranchRepository branchRepository;

        public Factory(@NonNull CartRepository cartRepository,
                       @NonNull TransactionRepository transactionRepository,
                       @NonNull BranchRepository branchRepository) {
            this.cartRepository = cartRepository;
            this.transactionRepository = transactionRepository;
            this.branchRepository = branchRepository;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (!modelClass.isAssignableFrom(ClientCartViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel: " + modelClass);
            }
            return modelClass.cast(new ClientCartViewModel(cartRepository, transactionRepository,
                    branchRepository));
        }
    }
}
