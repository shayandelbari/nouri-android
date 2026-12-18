package com.shayanalejandra.nouri.data.feedback;

/**
 * What a client's report is about, as stored by the backend (Report.ReportTypes). The backend's
 * NO_SHOW is left out: it's for restaurants (a client who didn't come), and clients can't send it.
 */
public enum ReportCategory {
    FOOD_QUALITY,
    /** e.g. an allergen that wasn't listed. */
    FOOD_SAFETY,
    WRONG_ITEM,
    ABUSE,
    OTHER
}
