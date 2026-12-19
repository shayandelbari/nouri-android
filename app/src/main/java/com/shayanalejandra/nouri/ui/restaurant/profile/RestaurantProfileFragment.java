package com.shayanalejandra.nouri.ui.restaurant.profile;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.FragmentRestaurantProfileBinding;

/**
 * Edits the restaurant's profile, opened from the Account tab. Also from the card that says the
 * restaurant wasn't approved: saving then sends it to the admins again. Same form as onboarding.
 */
public class RestaurantProfileFragment extends Fragment {

    private final RestaurantProfileForm form = new RestaurantProfileForm(this, true);

    public RestaurantProfileFragment() {
        super(R.layout.fragment_restaurant_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentRestaurantProfileBinding binding = FragmentRestaurantProfileBinding.bind(view);
        Runnable goBack = () -> NavHostFragment.findNavController(this).navigateUp();
        binding.backButton.setOnClickListener(v -> goBack.run());
        form.attach(binding.profileForm, goBack);
    }
}
