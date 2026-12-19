package com.shayanalejandra.nouri.ui.restaurant.shell;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.shayanalejandra.nouri.R;
import com.shayanalejandra.nouri.databinding.FragmentRestaurantPlaceholderBinding;

/**
 * Stands in for a tab that isn't built yet. Its title and text are the arguments that
 * nav_restaurant_tabs.xml gives it. TODO: delete it once Orders, Postings and Branches have their screens.
 */
public class RestaurantPlaceholderFragment extends Fragment {

    public RestaurantPlaceholderFragment() {
        super(R.layout.fragment_restaurant_placeholder);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentRestaurantPlaceholderBinding binding = FragmentRestaurantPlaceholderBinding.bind(view);
        binding.title.setText(requireArguments().getInt("title"));
        binding.text.setText(requireArguments().getInt("text"));
    }
}
