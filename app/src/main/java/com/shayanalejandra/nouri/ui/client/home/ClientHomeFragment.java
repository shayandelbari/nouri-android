package com.shayanalejandra.nouri.ui.client.home;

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
import com.shayanalejandra.nouri.databinding.FragmentClientHomeBinding;
import com.shayanalejandra.nouri.ui.common.Toaster;

/**
 * The client's home, the first screen of nav_client.xml. Draws ClientHomeUiState and forwards
 * user actions to ClientHomeViewModel. No logic lives here.
 */
public class ClientHomeFragment extends Fragment {

    private FragmentClientHomeBinding binding;
    private ClientHomeViewModel viewModel;

    public ClientHomeFragment() {
        super(R.layout.fragment_client_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentClientHomeBinding.bind(view);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        ClientHomeViewModel.Factory factory = new ClientHomeViewModel.Factory(
                container.getClientRepository(), container.getAuthRepository());
        viewModel = new ViewModelProvider(this, factory).get(ClientHomeViewModel.class);

        // User actions → ViewModel (or straight to another screen when there's no logic)
        binding.editProfileButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_client_home_to_profile));
        binding.signOutButton.setOnClickListener(v -> viewModel.signOut());

        // State → screen
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);

        // The view is created again when coming back from the profile screen: refresh the name.
        viewModel.loadProfile();
    }

    private void render(ClientHomeUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        binding.greeting.setText(state.name == null || state.name.isEmpty()
                ? getString(R.string.client_home_greeting_no_name)
                : getString(R.string.client_home_greeting, state.name));

        if (state.message != null) {
            Toaster.show(binding.getRoot(), state.message);
            viewModel.onMessageShown();
        }
        if (state.signedOut) {
            viewModel.onSignedOutHandled();
            NavHostFragment.findNavController(this).navigate(R.id.action_client_home_to_login);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
