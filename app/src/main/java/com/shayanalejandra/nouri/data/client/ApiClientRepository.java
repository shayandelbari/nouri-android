package com.shayanalejandra.nouri.data.client;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.ApiService;
import com.shayanalejandra.nouri.data.remote.dto.ClientRequest;
import com.shayanalejandra.nouri.data.remote.dto.ClientResponse;

/** ClientRepository backed by our Spring Boot API. Same shape as ApiUserRepository. */
public class ApiClientRepository implements ClientRepository {

    private final ApiService api;
    private final ApiCalls apiCalls;

    public ApiClientRepository(@NonNull ApiService api, @NonNull ApiCalls apiCalls) {
        this.api = api;
        this.apiCalls = apiCalls;
    }

    @Override
    public void createProfile(@NonNull ClientRequest request,
                              @NonNull ApiCallback<ClientResponse> callback) {
        apiCalls.enqueue(api.createClientProfile(request), callback);
    }

    @Override
    public void getProfile(@NonNull ApiCallback<ClientResponse> callback) {
        apiCalls.enqueue(api.getClientProfile(), callback);
    }

    @Override
    public void updateProfile(@NonNull ClientRequest request,
                              @NonNull ApiCallback<ClientResponse> callback) {
        apiCalls.enqueue(api.updateClientProfile(request), callback);
    }

    @Override
    public void deleteAccount(@NonNull ApiCallback<NoContent> callback) {
        apiCalls.enqueueNoContent(api.deleteClientAccount(), callback);
    }
}
