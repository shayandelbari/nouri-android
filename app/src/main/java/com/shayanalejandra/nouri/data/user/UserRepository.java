package com.shayanalejandra.nouri.data.user;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.dto.CreateMeRequest;
import com.shayanalejandra.nouri.data.remote.dto.MeResponse;

/**
 * The signed-in user's account on our backend (users/{uid}): created once after sign-up,
 * read after every sign-in to know the user's role.
 */
public interface UserRepository {

    /** POST /api/me. Call once, right after the Firebase account is created. */
    void createMe(@NonNull CreateMeRequest.SignupRole role, @NonNull ApiCallback<MeResponse> callback);

    /** GET /api/me. NOT_FOUND means the Firebase account exists but createMe never succeeded. */
    void getMe(@NonNull ApiCallback<MeResponse> callback);
}
