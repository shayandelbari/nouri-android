package com.shayanalejandra.nouri.ui.auth;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.FragmentAuthRegisterBinding;

/**
 * First sign-up screen: the user picks client or restaurant, which starts that role's
 * own onboarding flow (nav_client_onboarding / nav_restaurant_onboarding).
 */
public class RegisterFragment extends Fragment {

    private FragmentAuthRegisterBinding binding;

    public RegisterFragment() {
        super(R.layout.fragment_auth_register);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentAuthRegisterBinding.bind(view);
        NavController nav = NavHostFragment.findNavController(this);

        binding.clientButton.setOnClickListener(v ->
                nav.navigate(R.id.action_register_to_client_onboarding));
        binding.restaurantButton.setOnClickListener(v ->
                nav.navigate(R.id.action_register_to_restaurant_onboarding));

        // navigateUp() = the same as pressing Back: returns to login.
        binding.goToLoginButton.setOnClickListener(v -> nav.navigateUp());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
