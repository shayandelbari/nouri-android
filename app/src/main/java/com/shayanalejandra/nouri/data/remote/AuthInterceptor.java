package com.shayanalejandra.nouri.data.remote;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.auth.AuthRepository;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Adds "Authorization: Bearer <Firebase ID token>" to every request, so no API call has to
 * remember it. The backend checks this token to know who is calling.
 *
 * OkHttp runs interceptors on its own background threads, which is why waiting for the
 * token here (getIdTokenBlocking) is allowed.
 */
public final class AuthInterceptor implements Interceptor {

    private final AuthRepository authRepository;

    public AuthInterceptor(@NonNull AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        String token = authRepository.getIdTokenBlocking();
        if (token == null) {
            // Nobody signed in: send the request as is; the backend will answer 401.
            return chain.proceed(chain.request());
        }
        Request withToken = chain.request().newBuilder()
                .header("Authorization", "Bearer " + token)
                .build();
        return chain.proceed(withToken);
    }
}
