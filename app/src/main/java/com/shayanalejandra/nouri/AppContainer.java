package com.shayanalejandra.nouri;

import android.content.Context;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.shayanalejandra.nouri.data.auth.AuthRepository;
import com.shayanalejandra.nouri.data.auth.FirebaseAuthRepository;
import com.shayanalejandra.nouri.data.client.ApiClientRepository;
import com.shayanalejandra.nouri.data.client.ClientRepository;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.ApiService;
import com.shayanalejandra.nouri.data.remote.AuthInterceptor;
import com.shayanalejandra.nouri.data.remote.NetworkStatus;
import com.shayanalejandra.nouri.data.user.ApiUserRepository;
import com.shayanalejandra.nouri.data.user.UserRepository;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * The one place that creates the app's shared objects (repositories, the API client)
 * and decides which implementation is used. Screens ask the container instead of creating
 * them, so there is a single instance of each. This is manual dependency injection.
 */
public class AppContainer {

    private final AuthRepository authRepository =
            new FirebaseAuthRepository(FirebaseAuth.getInstance());
    private final UserRepository userRepository;
    private final ClientRepository clientRepository;

    /** @param context the Application, which lives as long as the app (never an Activity). */
    public AppContainer(@NonNull Context context) {
        // One HTTP client for the whole app: it reuses connections between calls.
        OkHttpClient httpClient = new OkHttpClient.Builder()
                .addInterceptor(new AuthInterceptor(authRepository))
                .build();
        ApiService api = new Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .client(httpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService.class);

        ApiCalls apiCalls = new ApiCalls(new NetworkStatus(context));

        userRepository = new ApiUserRepository(api, apiCalls);
        clientRepository = new ApiClientRepository(api, apiCalls);
    }

    @NonNull
    public AuthRepository getAuthRepository() {
        return authRepository;
    }

    @NonNull
    public UserRepository getUserRepository() {
        return userRepository;
    }

    @NonNull
    public ClientRepository getClientRepository() {
        return clientRepository;
    }
}
