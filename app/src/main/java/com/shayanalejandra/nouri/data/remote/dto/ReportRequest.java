package com.shayanalejandra.nouri.data.remote.dto;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.feedback.ReportCategory;

/**
 * Body of POST /api/reports. Matches the backend's ReportRequest. The server only uses the order
 * to check it and find its branch; it doesn't store it, so the report stays anonymous.
 */
public final class ReportRequest {

    /** The picked-up order reported. */
    private final String transactionId;
    private final ReportCategory category;
    /** What happened. Required. */
    private final String description;

    public ReportRequest(@NonNull String transactionId, @NonNull ReportCategory category,
                         @NonNull String description) {
        this.transactionId = transactionId;
        this.category = category;
        this.description = description;
    }

    @NonNull public String getTransactionId() { return transactionId; }
    @NonNull public ReportCategory getCategory() { return category; }
    @NonNull public String getDescription() { return description; }
}
