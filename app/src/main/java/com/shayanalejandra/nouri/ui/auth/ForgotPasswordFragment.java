package com.shayanalejandra.nouri.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.snackbar.Snackbar;
import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.FragmentAuthForgotPasswordBinding;

/**
 * Asks for an email and sends a password reset link to it, then shows a confirmation in place
 * of the form. Draws ForgotPasswordUiState; the logic lives in ForgotPasswordViewModel.
 */
public class ForgotPasswordFragment extends Fragment {

    /** Optional argument: the email to start with. Same name as the argument in nav_main.xml. */
    static final String ARG_EMAIL = "email";

    private FragmentAuthForgotPasswordBinding binding;
    private ForgotPasswordViewModel viewModel;

    public ForgotPasswordFragment() {
        super(R.layout.fragment_auth_forgot_password);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentAuthForgotPasswordBinding.bind(view);

        AppContainer container = ((NouriApplication) requireActivity().getApplication()).getContainer();
        viewModel = new ViewModelProvider(this,
                new ForgotPasswordViewModel.Factory(container.getAuthRepository()))
                .get(ForgotPasswordViewModel.class);

        // After a rotation, Android restores what the user typed over this.
        binding.emailInput.setText(requireArguments().getString(ARG_EMAIL));

        // User actions → ViewModel
        binding.sendLinkButton.setOnClickListener(v -> submit());
        binding.emailInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit();
                return true;
            }
            return false;
        });
        binding.tryAgainButton.setOnClickListener(v -> viewModel.onTryAgain());

        // navigateUp() = the same as pressing Back: returns to login.
        binding.backToLoginButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigateUp());

        // State → screen
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
    }

    private void submit() {
        CharSequence email = binding.emailInput.getText();
        viewModel.sendResetLink(email == null ? "" : email.toString().trim());
    }

    private void render(ForgotPasswordUiState state) {
        boolean sent = state.sentTo != null;
        binding.formGroup.setVisibility(sent ? View.GONE : View.VISIBLE);
        binding.sentGroup.setVisibility(sent ? View.VISIBLE : View.GONE);
        if (sent) {
            binding.sentMessage.setText(getString(R.string.forgot_password_sent_message, state.sentTo));
        }

        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
        binding.sendLinkButton.setEnabled(!state.loading);
        binding.emailLayout.setError(state.emailError == null ? null : getString(state.emailError));

        if (state.message != null) {
            Snackbar.make(binding.getRoot(), state.message, Snackbar.LENGTH_LONG).show();
            viewModel.onMessageShown();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
