package com.shayanalejandra.nouri.ui.restaurant.onboarding;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.FragmentRestaurantProfileSetupBinding;
import com.shayanalejandra.nouri.ui.restaurant.profile.RestaurantProfileForm;

/**
 * Second step of restaurant onboarding: create the restaurant profile (name, phone, logo and
 * category). Until it exists, the backend refuses every other restaurant endpoint (403), so this
 * comes before the restaurant home. Same role as ClientProfileSetupFragment.
 */
public class RestaurantProfileSetupFragment extends Fragment {

    private final RestaurantProfileForm form = new RestaurantProfileForm(this, false);

    public RestaurantProfileSetupFragment() {
        super(R.layout.fragment_restaurant_profile_setup);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentRestaurantProfileSetupBinding binding = FragmentRestaurantProfileSetupBinding.bind(view);
        form.attach(binding.profileForm, () -> NavHostFragment.findNavController(this)
                .navigate(R.id.action_restaurant_profile_setup_to_restaurant_home));
    }
}
