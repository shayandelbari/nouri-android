package com.shayanalejandra.nouri.data.restaurant;

/** A branch's status, as stored by the backend (Branch.BranchStatus). */
public enum BranchStatus {
    /** Taking orders. */
    OPEN,
    /** Paused by the restaurant for now: listed, but it has no active postings. */
    TEMPORARILY_CLOSED,
    /** Closed for good. Clients never get these from GET /api/branches/restaurant/{id}. */
    CLOSED
}
