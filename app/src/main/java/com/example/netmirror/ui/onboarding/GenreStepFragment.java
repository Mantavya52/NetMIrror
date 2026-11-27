package com.example.netmirror.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.netmirror.adapter.GenreGridAdapter;
import com.example.netmirror.databinding.FragmentOnboardingGenresBinding;
import com.example.netmirror.util.PreferenceOptionsProvider;

/**
 * Step 3 of Onboarding: 2-column grid of favourite genres (minimum 2).
 */
public class GenreStepFragment extends Fragment {
    private FragmentOnboardingGenresBinding binding;
    private OnboardingViewModel viewModel;
    private GenreGridAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingGenresBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        adapter = new GenreGridAdapter(
                PreferenceOptionsProvider.getGenres(),
                genre -> viewModel.toggleGenre(genre.getMovieGenreId())
        );
        binding.rvGenres.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvGenres.setAdapter(adapter);

        viewModel.getSelectedGenres().observe(getViewLifecycleOwner(), adapter::setSelectedIds);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
