package com.shayanalejandra.nouri.ui.restaurant.branches;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.shayanalejandra.nouri.data.remote.dto.BranchResponse;
import com.shayanalejandra.nouri.data.restaurant.BranchStatus;

import java.util.Objects;

/** One row of the Branches tab, ready to draw. Built with {@link #from}. */
public final class RestaurantBranchItem {

    @NonNull public final String id;
    @Nullable public final String name;
    @Nullable public final String address;
    @NonNull public final BranchStatus status;
    /** Today's hours, or null when it's closed today. */
    @Nullable public final String todayHours;

    private RestaurantBranchItem(@NonNull String id, @Nullable String name, @Nullable String address,
                                 @NonNull BranchStatus status, @Nullable String todayHours) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.status = status;
        this.todayHours = todayHours;
    }

    /** Null without an id or a status (unknown to this app version): there's nothing to show. */
    @Nullable
    static RestaurantBranchItem from(@NonNull BranchResponse branch) {
        if (branch.getId() == null || branch.getStatus() == null) return null;
        return new RestaurantBranchItem(branch.getId(), branch.getName(),
                branch.getLocation() == null ? null : branch.getLocation().getAddress(),
                branch.getStatus(), BranchTexts.hoursOn(branch, BranchTexts.today()));
    }

    /** Same content: the row doesn't need redrawing (used by RestaurantBranchAdapter's DiffUtil). */
    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof RestaurantBranchItem)) return false;
        RestaurantBranchItem other = (RestaurantBranchItem) o;
        return id.equals(other.id) && status == other.status && Objects.equals(name, other.name)
                && Objects.equals(address, other.address) && Objects.equals(todayHours, other.todayHours);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, address, status, todayHours);
    }
}
