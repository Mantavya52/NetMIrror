package com.example.netmirror.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.netmirror.data.UserPreferencesManager;
import com.example.netmirror.databinding.FragmentOnboardingWatchMostBinding;

/**
 * Onboarding Screen 4: Reference Image 3 ("WHAT DO YOU WATCH MOST?").
 */
public class OnboardingWatchMostFragment extends Fragment {
    public static final String WATCH_MOVIES = "movies";
    public static final String WATCH_SERIES = "series";
    public static final String WATCH_BOTH = "both";

    private FragmentOnboardingWatchMostBinding binding;
    private OnboardingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingWatchMostBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        binding.cardMovies.setOnClickListener(v -> selectPreference(WATCH_MOVIES));
        binding.cardSeries.setOnClickListener(v -> selectPreference(WATCH_SERIES));
        binding.cardBoth.setOnClickListener(v -> selectPreference(WATCH_BOTH));

        viewModel.getSelectedWatchPreference().observe(getViewLifecycleOwner(), selected -> {
            OnboardingUiHelper.styleSelectableCard(
                    binding.cardMovies, binding.tvMoviesTitle, binding.tvMoviesDesc, null,
                    WATCH_MOVIES.equals(selected), false);
            OnboardingUiHelper.styleSelectableCard(
                    binding.cardSeries, binding.tvSeriesTitle, binding.tvSeriesDesc, null,
                    WATCH_SERIES.equals(selected), false);
            OnboardingUiHelper.styleSelectableCard(
                    binding.cardBoth, binding.tvBothTitle, binding.tvBothDesc, null,
                    WATCH_BOTH.equals(selected), false);
        });
    }

    private void selectPreference(String pref) {
        viewModel.selectWatchPreference(pref);
        new UserPreferencesManager(requireContext()).setWatchPreference(pref);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
