package com.shayanalejandra.nouri.ui.client.branch;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.catalogue.PostingStatus;
import com.shayanalejandra.nouri.data.remote.dto.PostingResponse;
import com.shayanalejandra.nouri.data.shared.Allergen;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Set;

/**
 * Which postings a client gets to see, shared by the Home tab and the branch page.
 * The server only sends ACTIVE postings to clients; these checks add what the app decides on top.
 */
public final class PostingRules {

    private PostingRules() {}

    /** On sale right now: ACTIVE and its pickup window hasn't ended. */
    public static boolean isAvailableNow(@NonNull PostingResponse posting) {
        Instant expiry = parse(posting.getExpiryDate());
        return posting.getStatus() == PostingStatus.ACTIVE
                && expiry != null && expiry.isAfter(Instant.now());
    }

    /** Published today, in the phone's time zone (what "today" means to the client). */
    public static boolean isPostedToday(@NonNull PostingResponse posting) {
        Instant published = parse(posting.getPublishedAt());
        if (published == null) return false;
        ZoneId zone = ZoneId.systemDefault();
        return published.atZone(zone).toLocalDate().equals(LocalDate.now(zone));
    }

    /**
     * True if the food contains, or may contain, one of these allergens (the client's filter).
     * "May contain" counts too: for an allergy, traces matter.
     */
    public static boolean hasAllergen(@NonNull PostingResponse posting, @NonNull Set<Allergen> hidden) {
        if (hidden.isEmpty()) return false;
        for (Allergen allergen : posting.getAllergens()) {
            if (hidden.contains(allergen)) return true;
        }
        for (Allergen allergen : posting.getMayContain()) {
            if (hidden.contains(allergen)) return true;
        }
        return false;
    }

    /** The backend's ISO-8601 time, or null if missing or unreadable. */
    @Nullable
    static Instant parse(@Nullable String isoInstant) {
        if (isoInstant == null) return null;
        try {
            return Instant.parse(isoInstant);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
