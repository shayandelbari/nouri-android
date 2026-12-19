package com.shayanalejandra.nouri.ui.launch;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.FragmentLaunchBinding;
import com.shayanalejandra.nouri.ui.common.Toaster;

/**
 * First screen: opens the right one for whoever is signed in on this phone, or login if nobody is.
 * Usually on screen for a moment; it stays, with "Try again", when the server can't be reached.
 * Draws LaunchUiState; LaunchViewModel decides.
 */
public class LaunchFragment extends Fragment {

    public LaunchFragment() {
        super(R.layout.fragment_launch);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentLaunchBinding binding = FragmentLaunchBinding.bind(view);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        LaunchViewModel viewModel = new ViewModelProvider(this, new LaunchViewModel.Factory(
                container.getAuthRepository(), container.getUserRepository())).get(LaunchViewModel.class);

        binding.retryButton.setOnClickListener(v -> viewModel.check());

        viewModel.getState().observe(getViewLifecycleOwner(), state -> {
            binding.progress.setVisibility(state.loading ? View.VISIBLE : View.GONE);
            int errorVisibility = state.error == null ? View.GONE : View.VISIBLE;
            binding.error.setVisibility(errorVisibility);
            binding.retryButton.setVisibility(errorVisibility);
            if (state.error != null) binding.error.setText(state.error);

            if (state.message != null) Toaster.show(binding.getRoot(), state.message);
            // Both leave this screen for good (it's removed from the back stack), so nothing to reset.
            if (state.open != null) {
                NavHostFragment.findNavController(this).navigate(state.open.action);
            } else if (state.signInNeeded) {
                NavHostFragment.findNavController(this).navigate(R.id.action_launch_to_login);
            }
        });
    }
}
