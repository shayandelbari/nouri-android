package com.shayanalejandra.nouri.ui.restaurant.onboarding;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.data.remote.dto.CreateMeRequest.SignupRole;
import com.shayanalejandra.nouri.databinding.FragmentRestaurantSignUpBinding;
import com.shayanalejandra.nouri.ui.auth.SignUpForm;

/** First step of restaurant onboarding: create the account. */
public class RestaurantSignUpFragment extends Fragment {

    public RestaurantSignUpFragment() {
        super(R.layout.fragment_restaurant_sign_up);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentRestaurantSignUpBinding binding = FragmentRestaurantSignUpBinding.bind(view);
        // Account created: continue to step 2, the restaurant profile.
        SignUpForm.attach(this, binding.accountForm, SignupRole.RESTAURANT, () ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_restaurant_sign_up_to_profile_setup));
    }
}
