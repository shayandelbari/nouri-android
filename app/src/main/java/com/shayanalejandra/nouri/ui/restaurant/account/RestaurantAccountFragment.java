package com.shayanalejandra.nouri.ui.restaurant.account;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.FragmentRestaurantAccountBinding;

/**
 * The restaurant Account tab (person in the bottom menu): sign out, for now.
 * TODO: editing the restaurant's profile.
 */
public class RestaurantAccountFragment extends Fragment {

    public RestaurantAccountFragment() {
        super(R.layout.fragment_restaurant_account);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentRestaurantAccountBinding binding = FragmentRestaurantAccountBinding.bind(view);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        RestaurantAccountViewModel viewModel = new ViewModelProvider(this,
                new RestaurantAccountViewModel.Factory(container.getAuthRepository(), container.getDeviceRepository()))
                .get(RestaurantAccountViewModel.class);

        binding.signOutButton.setOnClickListener(v -> viewModel.signOut());

        viewModel.getState().observe(getViewLifecycleOwner(), state -> {
            binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
            binding.signOutButton.setEnabled(!state.loading);
            if (state.signedOut) {
                viewModel.onSignedOutHandled();
                // Leaving the whole restaurant area, so this uses the app's main NavController (the one
                // in activity_main.xml), not the tabs' one. Its current screen is RestaurantShellFragment.
                Navigation.findNavController(requireActivity(), R.id.nav_host_fragment)
                        .navigate(R.id.action_restaurant_shell_to_login);
            }
        });
    }
}
