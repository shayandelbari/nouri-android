package com.shayanalejandra.nouri.ui.client.onboarding;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.remote.dto.CreateMeRequest.SignupRole;
import com.shayanalejandra.nouri.databinding.FragmentClientSignUpBinding;
import com.shayanalejandra.nouri.ui.auth.SignUpForm;

/** First step of client onboarding: create the account. */
public class ClientSignUpFragment extends Fragment {

    public ClientSignUpFragment() {
        super(R.layout.fragment_client_sign_up);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentClientSignUpBinding binding = FragmentClientSignUpBinding.bind(view);
        // Account created: continue to step 2, the client profile.
        SignUpForm.attach(this, binding.accountForm, SignupRole.CLIENT, () ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_client_sign_up_to_profile_setup));
    }
}
