package com.shayanalejandra.nouri.ui.client.onboarding;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.FragmentClientProfileSetupBinding;
import com.shayanalejandra.nouri.ui.client.profile.ClientProfileForm;

/**
 * Second step of client onboarding: create the client profile. Until it exists, the backend
 * refuses every other client endpoint (403), so this comes before the client home.
 */
public class ClientProfileSetupFragment extends Fragment {

    public ClientProfileSetupFragment() {
        super(R.layout.fragment_client_profile_setup);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentClientProfileSetupBinding binding = FragmentClientProfileSetupBinding.bind(view);
        ClientProfileForm.attach(this, binding.profileForm, false, () ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_client_profile_setup_to_client_home));
    }
}
