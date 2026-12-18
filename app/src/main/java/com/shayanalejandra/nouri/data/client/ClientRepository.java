package com.shayanalejandra.nouri.data.client;

import androidx.annotation.NonNull;

import com.shayanalejandra.nouri.data.remote.ApiCallback;
import com.shayanalejandra.nouri.data.remote.NoContent;
import com.shayanalejandra.nouri.data.remote.dto.ClientRequest;
import com.shayanalejandra.nouri.data.remote.dto.ClientResponse;

/**
 * The signed-in client's profile on our backend (clients/{uid}): name, contact details and
 * preferences. Created once after sign-up; until then every other client endpoint answers 403.
 */
public interface ClientRepository {

    /** POST /api/clients/me. CONFLICT means the profile already exists. */
    void createProfile(@NonNull ClientRequest request, @NonNull ApiCallback<ClientResponse> callback);

    /** GET /api/clients/me. NOT_FOUND means the client never created their profile. */
    void getProfile(@NonNull ApiCallback<ClientResponse> callback);

    /** PUT /api/clients/me. Replaces every editable field. */
    void updateProfile(@NonNull ClientRequest request, @NonNull ApiCallback<ClientResponse> callback);

    /**
     * DELETE /api/clients/me: deletes the whole account, including the sign-in (the server removes
     * the Firebase account too). CONFLICT means an order is still in progress.
     */
    void deleteAccount(@NonNull ApiCallback<NoContent> callback);
}
