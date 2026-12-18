package com.shayanalejandra.nouri.data.feedback;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.FeedbackApi;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.dto.ReportRequest;

import java.util.List;

/** ReportRepository backed by our Spring Boot API. Same shape as ApiFavoriteRepository. */
public class ApiReportRepository implements ReportRepository {

    private final FeedbackApi api;
    private final ApiCalls apiCalls;

    public ApiReportRepository(@NonNull FeedbackApi api, @NonNull ApiCalls apiCalls) {
        this.api = api;
        this.apiCalls = apiCalls;
    }

    @Override
    public void getMyReportedOrders(@NonNull ApiCallback<List<String>> callback) {
        apiCalls.enqueue(api.getMyReportedOrders(), callback);
    }

    @Override
    public void createReport(@NonNull ReportRequest request, @NonNull ApiCallback<NoContent> callback) {
        apiCalls.enqueueNoContent(api.createReport(request), callback);
    }
}
