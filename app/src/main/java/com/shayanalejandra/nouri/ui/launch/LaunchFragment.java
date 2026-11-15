package com.shayanalejandra.nouri.ui.launch;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.shayanalejandra.nouri.R;

/**
 * First screen. It will decide where the user goes (signed in or not).
 * For now it always sends them to login.
 */
public class LaunchFragment extends Fragment {

    public LaunchFragment() {
        super(R.layout.fragment_launch);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        NavHostFragment.findNavController(this).navigate(R.id.action_launch_to_login);
    }
}
