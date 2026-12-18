package com.shayanalejandra.nouri.data.catalogue;

/** A posting's status, as stored by the backend (Posting.PostingStatus). */
public enum PostingStatus {
    /** Being written by the restaurant; clients never see it. */
    DRAFT,
    /** On sale. GET /api/postings/branch/{id} only returns these. */
    ACTIVE,
    SOLD_OUT,
    EXPIRED,
    CANCELLED
}
