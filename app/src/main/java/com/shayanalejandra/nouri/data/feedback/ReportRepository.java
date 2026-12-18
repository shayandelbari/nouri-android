package com.shayanalejandra.nouri.data.feedback;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.dto.ReportRequest;

import java.util.List;

/**
 * Reports about an order the client picked up (so about its branch), one per order, like reviews.
 * Same place as the backend's ReportController (controller/feedback). Reports are anonymous on the server.
 */
public interface ReportRepository {

    /** GET /api/reports/me: ids of the client's orders it already reported. */
    void getMyReportedOrders(@NonNull ApiCallback<List<String>> callback);

    /**
     * POST /api/reports: 204 with no body. CONFLICT if the order wasn't picked up or was already
     * reported; NOT_FOUND if it or its restaurant isn't there anymore.
     */
    void createReport(@NonNull ReportRequest request, @NonNull ApiCallback<NoContent> callback);
}
