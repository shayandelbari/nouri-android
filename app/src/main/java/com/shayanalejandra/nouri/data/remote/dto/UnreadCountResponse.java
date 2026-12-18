package com.shayanalejandra.nouri.data.remote.dto;

/** The number on the bell's badge, as GET /api/me/notifications/unread-count returns it. */
public final class UnreadCountResponse {

    private long count;

    public long getCount() { return count; }
}
