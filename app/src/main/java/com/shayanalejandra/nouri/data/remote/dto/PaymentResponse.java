package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.Nullable;

/**
 * What POST /api/transactions/{id}/payment returns: what Stripe's payment sheet needs to pay one
 * order. Matches the backend's PaymentResponse. clientSecret can only confirm this one payment.
 */
public final class PaymentResponse {

    private String transactionId;
    private String clientSecret;
    /** Cents, same as the order's total. */
    private long amount;
    /** Lowercase ISO code, e.g. "cad". */
    private String currency;

    @Nullable public String getTransactionId() { return transactionId; }
    @Nullable public String getClientSecret() { return clientSecret; }
    public long getAmount() { return amount; }
    @Nullable public String getCurrency() { return currency; }
}
