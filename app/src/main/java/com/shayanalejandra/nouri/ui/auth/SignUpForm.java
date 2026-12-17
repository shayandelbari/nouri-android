package com.shayanalejandra.nouri.ui.auth;

import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.shayanalejandra.nouri.AppContainer;
import com.shayanalejandra.nouri.NouriApplication;
import com.shayanalejandra.nouri.data.remote.dto.CreateMeRequest.SignupRole;
import com.shayanalejandra.nouri.databinding.ViewAuthAccountFormBinding;
import com.shayanalejandra.nouri.ui.common.Toaster;

/**
 * Connects the shared account form (view_auth_account_form.xml) to a SignUpViewModel.
 * Each sign-up screen calls {@link #attach} once, so the wiring is written once and both
 * screens stay small. (Composition: the screens use this; they don't inherit from it.)
 */
public final class SignUpForm {

    private SignUpForm() {}

    /**
     * Call from onViewCreated, after inflating the screen's binding. Stays on the screen when done.
     * TODO(step 7): the restaurant sign-up uses this one until its next onboarding step exists.
     */
    public static void attach(@NonNull Fragment fragment, @NonNull ViewAuthAccountFormBinding form,
                              @NonNull SignupRole role) {
        attach(fragment, form, role, null);
    }

    /**
     * Same, and runs {@code onAccountCreated} once both steps succeeded, e.g. to go to the role's
     * next onboarding step.
     */
    public static void attach(@NonNull Fragment fragment, @NonNull ViewAuthAccountFormBinding form,
                              @NonNull SignupRole role, @Nullable Runnable onAccountCreated) {
        AppContainer container = ((NouriApplication) fragment.requireActivity().getApplication())
                .getContainer();
        SignUpViewModel.Factory factory = new SignUpViewModel.Factory(
                container.getAuthRepository(), container.getUserRepository(), role);
        SignUpViewModel viewModel = new ViewModelProvider(fragment, factory).get(SignUpViewModel.class);

        Runnable submit = () -> viewModel.createAccount(
                textOf(form.emailInput.getText()),
                textOf(form.passwordInput.getText()),
                textOf(form.confirmPasswordInput.getText()));

        form.createAccountButton.setOnClickListener(v -> submit.run());
        form.confirmPasswordInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit.run();
                return true;
            }
            return false;
        });

        viewModel.getState().observe(fragment.getViewLifecycleOwner(), state -> {
            form.progress.setVisibility(state.loading ? View.VISIBLE : View.INVISIBLE);
            form.createAccountButton.setEnabled(!state.loading);
            form.emailLayout.setError(errorText(fragment, state.emailError));
            form.passwordLayout.setError(errorText(fragment, state.passwordError));
            form.confirmPasswordLayout.setError(errorText(fragment, state.confirmPasswordError));

            if (state.message != null) {
                Toaster.show(form.getRoot(), state.message);
                viewModel.onMessageShown();
            }
            if (state.accountCreated && onAccountCreated != null) {
                viewModel.onAccountCreatedHandled();
                onAccountCreated.run();
            }
        });
    }

    @Nullable
    private static String errorText(@NonNull Fragment fragment, @Nullable Integer resId) {
        return resId == null ? null : fragment.getString(resId);
    }

    @NonNull
    private static String textOf(@Nullable CharSequence text) {
        // Passwords are not trimmed: a space can be part of a password.
        return text == null ? "" : text.toString();
    }
}
