package com.shayanalejandra.nouri.ui.client.profile;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.FragmentClientProfileBinding;

/** Edit the client profile, opened from the client home. Saving returns to the home. */
public class ClientProfileFragment extends Fragment {

    public ClientProfileFragment() {
        super(R.layout.fragment_client_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentClientProfileBinding binding = FragmentClientProfileBinding.bind(view);
        // navigateUp() = the same as pressing Back: returns to the client home.
        ClientProfileForm.attach(this, binding.profileForm, true, () ->
                NavHostFragment.findNavController(this).navigateUp());
    }
}
