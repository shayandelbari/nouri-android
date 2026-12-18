package com.shayanalejandra.nouri.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.FragmentAuthLoginBinding;
import com.shayanalejandra.nouri.ui.common.Toaster;

/**
 * Draws LoginUiState and forwards user actions to LoginViewModel. No logic lives here.
 */
public class LoginFragment extends Fragment {

    private FragmentAuthLoginBinding binding;
    private LoginViewModel viewModel;

    public LoginFragment() {
        super(R.layout.fragment_auth_login);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentAuthLoginBinding.bind(view);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        LoginViewModel.Factory factory = new LoginViewModel.Factory(
                container.getAuthRepository(), container.getUserRepository());
        viewModel = new ViewModelProvider(this, factory).get(LoginViewModel.class);

        // User actions → ViewModel
        binding.signInButton.setOnClickListener(v -> submit());
        binding.passwordInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit();
                return true;
            }
            return false;
        });
        binding.forgotPasswordButton.setOnClickListener(v -> {
            // Bring along the email they already typed, so they don't have to type it again.
            Bundle args = new Bundle();
            args.putString(ForgotPasswordFragment.ARG_EMAIL, textOf(binding.emailInput.getText()));
            NavHostFragment.findNavController(this).navigate(R.id.action_login_to_forgot_password, args);
        });
        binding.goToRegisterButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_login_to_register));

        // State → screen. Called now with the current state, then on every change.
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
    }

    private void submit() {
        viewModel.signIn(textOf(binding.emailInput.getText()), textOf(binding.passwordInput.getText()));
    }

    private void render(LoginUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        binding.signInButton.setEnabled(!state.loading);
        binding.emailLayout.setError(state.emailError == null ? null : getString(state.emailError));
        binding.passwordLayout.setError(state.passwordError == null ? null : getString(state.passwordError));

        if (state.message != null) {
            Toaster.show(binding.getRoot(), state.message);
            viewModel.onMessageShown();
        }
        if (state.destination != null) {
            LoginUiState.Destination destination = state.destination;
            viewModel.onNavigated();
            navigateTo(destination);
        }
    }

    /** Each destination has its action in nav_main.xml; they all clear the back stack. */
    private void navigateTo(@NonNull LoginUiState.Destination destination) {
        switch (destination) {
            case CLIENT_HOME:
                NavHostFragment.findNavController(this).navigate(R.id.action_login_to_client_home);
                break;
            case CLIENT_PROFILE_SETUP:
                NavHostFragment.findNavController(this).navigate(R.id.action_login_to_client_profile_setup);
                break;
            case RESTAURANT_HOME:
                NavHostFragment.findNavController(this).navigate(R.id.action_login_to_restaurant_home);
                break;
            case RESTAURANT_PROFILE_SETUP:
                NavHostFragment.findNavController(this).navigate(R.id.action_login_to_restaurant_profile_setup);
                break;
        }
    }

    private static String textOf(@Nullable CharSequence text) {
        return text == null ? "" : text.toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
