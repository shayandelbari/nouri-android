package com.shayanalejandra.nouri.ui.client.profile;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.FragmentClientAccountBinding;
import com.shayanalejandra.nouri.ui.common.Toaster;

/**
 * The client Profile tab (person in the bottom menu): edit profile, sign out, delete account.
 * Draws ClientAccountUiState and forwards user actions to ClientAccountViewModel.
 */
public class ClientAccountFragment extends Fragment {

    private FragmentClientAccountBinding binding;
    private ClientAccountViewModel viewModel;

    public ClientAccountFragment() {
        super(R.layout.fragment_client_account);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentClientAccountBinding.bind(view);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        ClientAccountViewModel.Factory factory = new ClientAccountViewModel.Factory(
                container.getClientRepository(), container.getAuthRepository(),
                container.getDeviceRepository());
        viewModel = new ViewModelProvider(this, factory).get(ClientAccountViewModel.class);

        // User actions → ViewModel (or straight to another screen when there's no logic).
        // findNavController(this) is the tabs' NavController, since this fragment is a tab.
        binding.editProfileButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_client_account_to_profile));
        binding.signOutButton.setOnClickListener(v -> viewModel.signOut());
        binding.deleteAccountButton.setOnClickListener(v -> confirmDelete());

        // State → screen
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);

        // Shown again (e.g. back from editing): refresh the name.
        viewModel.loadName();
    }

    /** Deleting can't be undone, so ask first. */
    private void confirmDelete() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.client_delete_title)
                .setMessage(R.string.client_delete_message)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> viewModel.deleteAccount())
                .show();
    }

    private void render(ClientAccountUiState state) {
        binding.name.setText(state.name == null || state.name.isEmpty()
                ? getString(R.string.client_profile_title)
                : state.name);
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        binding.editProfileButton.setEnabled(!state.loading);
        binding.signOutButton.setEnabled(!state.loading);
        binding.deleteAccountButton.setEnabled(!state.loading);

        if (state.message != null) {
            Toaster.show(binding.getRoot(), state.message);
            viewModel.onMessageShown();
        }
        if (state.signedOut) {
            viewModel.onSignedOutHandled();
            // Leaving the whole client area, so this uses the app's main NavController (the one in
            // activity_main.xml), not the tabs' one. Its current screen is ClientShellFragment.
            Navigation.findNavController(requireActivity(), R.id.nav_host_fragment)
                    .navigate(R.id.action_client_shell_to_login);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
