package com.shayanalejandra.nouri.data.user;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.ApiService;
import com.shayanalejandra.nouri.data.remote.dto.CreateMeRequest;
import com.shayanalejandra.nouri.data.remote.dto.MeResponse;

/** UserRepository backed by our Spring Boot API. */
public class ApiUserRepository implements UserRepository {

    private final ApiService api;

    public ApiUserRepository(@NonNull ApiService api) {
        this.api = api;
    }

    @Override
    public void createMe(@NonNull CreateMeRequest.SignupRole role,
                         @NonNull ApiCallback<MeResponse> callback) {
        ApiCalls.enqueue(api.createMe(new CreateMeRequest(role)), callback);
    }

    @Override
    public void getMe(@NonNull ApiCallback<MeResponse> callback) {
        ApiCalls.enqueue(api.getMe(), callback);
    }
}
