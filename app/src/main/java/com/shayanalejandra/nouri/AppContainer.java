package com.shayanalejandra.nouri;

import android.content.Context;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.installations.FirebaseInstallations;
import com.google.firebase.messaging.FirebaseMessaging;
import com.shayanalejandra.nouri.data.auth.AuthRepository;
import com.shayanalejandra.nouri.data.auth.FirebaseAuthRepository;
import com.shayanalejandra.nouri.data.catalogue.ApiFoodItemRepository;
import com.shayanalejandra.nouri.data.catalogue.ApiPostingRepository;
import com.shayanalejandra.nouri.data.catalogue.FoodItemRepository;
import com.shayanalejandra.nouri.data.catalogue.PostingRepository;
import com.shayanalejandra.nouri.data.client.ApiClientRepository;
import com.shayanalejandra.nouri.data.client.ApiFavoriteRepository;
import com.shayanalejandra.nouri.data.client.ClientRepository;
import com.shayanalejandra.nouri.data.client.FavoriteRepository;
import com.shayanalejandra.nouri.data.feedback.ApiReportRepository;
import com.shayanalejandra.nouri.data.feedback.ApiReviewRepository;
import com.shayanalejandra.nouri.data.feedback.ReportRepository;
import com.shayanalejandra.nouri.data.feedback.ReviewRepository;
import com.shayanalejandra.nouri.data.image.ApiImageRepository;
import com.shayanalejandra.nouri.data.image.ImageRepository;
import com.shayanalejandra.nouri.data.notification.ApiDeviceRepository;
import com.shayanalejandra.nouri.data.notification.ApiNotificationRepository;
import com.shayanalejandra.nouri.data.notification.DeviceRepository;
import com.shayanalejandra.nouri.data.notification.NotificationRepository;
import com.shayanalejandra.nouri.data.order.ApiCartRepository;
import com.shayanalejandra.nouri.data.order.ApiTransactionRepository;
import com.shayanalejandra.nouri.data.order.CartRepository;
import com.shayanalejandra.nouri.data.order.TransactionRepository;
import com.shayanalejandra.nouri.data.remote.ApiCalls;
import com.shayanalejandra.nouri.data.remote.AuthInterceptor;
import com.shayanalejandra.nouri.data.remote.CatalogueApi;
import com.shayanalejandra.nouri.data.remote.ClientApi;
import com.shayanalejandra.nouri.data.remote.FeedbackApi;
import com.shayanalejandra.nouri.data.remote.ImageApi;
import com.shayanalejandra.nouri.data.remote.NetworkStatus;
import com.shayanalejandra.nouri.data.remote.NotificationApi;
import com.shayanalejandra.nouri.data.remote.OrderApi;
import com.shayanalejandra.nouri.data.remote.RestaurantApi;
import com.shayanalejandra.nouri.data.remote.UserApi;
import com.shayanalejandra.nouri.data.restaurant.ApiBranchRepository;
import com.shayanalejandra.nouri.data.restaurant.ApiRestaurantRepository;
import com.shayanalejandra.nouri.data.restaurant.BranchRepository;
import com.shayanalejandra.nouri.data.restaurant.RestaurantRepository;
import com.shayanalejandra.nouri.data.user.ApiUserRepository;
import com.shayanalejandra.nouri.data.user.UserRepository;
import com.shayanalejandra.nouri.ui.notification.LiveUpdates;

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
    private final RestaurantRepository restaurantRepository;
    private final FavoriteRepository favoriteRepository;
    private final BranchRepository branchRepository;
    private final PostingRepository postingRepository;
    private final FoodItemRepository foodItemRepository;
    private final CartRepository cartRepository;
    private final TransactionRepository transactionRepository;
    private final ReviewRepository reviewRepository;
    private final ReportRepository reportRepository;
    private final NotificationRepository notificationRepository;
    private final DeviceRepository deviceRepository;
    private final ImageRepository imageRepository;
    private final LiveUpdates liveUpdates;

    /** @param context the Application, which lives as long as the app (never an Activity). */
    public AppContainer(@NonNull Context context) {
        // One HTTP client for the whole app: it reuses connections between calls.
        OkHttpClient httpClient = new OkHttpClient.Builder()
                .addInterceptor(new AuthInterceptor(authRepository))
                .build();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .client(httpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        // One Retrofit interface per endpoint group (data/remote/*Api). They all come from the
        // same Retrofit, so they share the base URL, the HTTP client and the auth header.
        UserApi userApi = retrofit.create(UserApi.class);
        ClientApi clientApi = retrofit.create(ClientApi.class);
        RestaurantApi restaurantApi = retrofit.create(RestaurantApi.class);
        CatalogueApi catalogueApi = retrofit.create(CatalogueApi.class);
        OrderApi orderApi = retrofit.create(OrderApi.class);
        FeedbackApi feedbackApi = retrofit.create(FeedbackApi.class);
        NotificationApi notificationApi = retrofit.create(NotificationApi.class);
        ImageApi imageApi = retrofit.create(ImageApi.class);

        ApiCalls apiCalls = new ApiCalls(new NetworkStatus(context));

        // Each repository only gets the endpoints of its own data package.
        userRepository = new ApiUserRepository(userApi, apiCalls);
        clientRepository = new ApiClientRepository(clientApi, apiCalls);
        favoriteRepository = new ApiFavoriteRepository(clientApi, apiCalls);
        restaurantRepository = new ApiRestaurantRepository(restaurantApi, apiCalls);
        branchRepository = new ApiBranchRepository(restaurantApi, apiCalls);
        postingRepository = new ApiPostingRepository(catalogueApi, apiCalls);
        foodItemRepository = new ApiFoodItemRepository(catalogueApi, apiCalls);
        cartRepository = new ApiCartRepository(orderApi, apiCalls);
        transactionRepository = new ApiTransactionRepository(orderApi, apiCalls);
        reviewRepository = new ApiReviewRepository(feedbackApi, apiCalls);
        reportRepository = new ApiReportRepository(feedbackApi, apiCalls);
        notificationRepository = new ApiNotificationRepository(notificationApi, apiCalls);
        deviceRepository = new ApiDeviceRepository(notificationApi, apiCalls,
                FirebaseInstallations.getInstance(), FirebaseMessaging.getInstance());
        imageRepository = new ApiImageRepository(imageApi, apiCalls, context);
        liveUpdates = new LiveUpdates(notificationRepository);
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

    @NonNull
    public RestaurantRepository getRestaurantRepository() {
        return restaurantRepository;
    }

    @NonNull
    public FavoriteRepository getFavoriteRepository() {
        return favoriteRepository;
    }

    @NonNull
    public BranchRepository getBranchRepository() {
        return branchRepository;
    }

    @NonNull
    public PostingRepository getPostingRepository() {
        return postingRepository;
    }

    @NonNull
    public FoodItemRepository getFoodItemRepository() {
        return foodItemRepository;
    }

    @NonNull
    public CartRepository getCartRepository() {
        return cartRepository;
    }

    @NonNull
    public TransactionRepository getTransactionRepository() {
        return transactionRepository;
    }

    @NonNull
    public ReviewRepository getReviewRepository() {
        return reviewRepository;
    }

    @NonNull
    public ReportRepository getReportRepository() {
        return reportRepository;
    }

    @NonNull
    public NotificationRepository getNotificationRepository() {
        return notificationRepository;
    }

    @NonNull
    public DeviceRepository getDeviceRepository() {
        return deviceRepository;
    }

    @NonNull
    public ImageRepository getImageRepository() {
        return imageRepository;
    }

    @NonNull
    public LiveUpdates getLiveUpdates() {
        return liveUpdates;
    }
}
