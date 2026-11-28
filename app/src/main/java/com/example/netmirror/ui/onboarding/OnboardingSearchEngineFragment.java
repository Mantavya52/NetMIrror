package com.example.netmirror.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.netmirror.databinding.FragmentOnboardingSearchEngineBinding;

/**
 * Onboarding Screen 8: 2x2 Preferred Search selection grid matching reference design.
 */
public class OnboardingSearchEngineFragment extends Fragment {
    public static final String SEARCH_BRAVE = "brave";
    public static final String SEARCH_DUCKDUCKGO = "duckduckgo";
    public static final String SEARCH_YAHOO = "yahoo";
    public static final String SEARCH_GOOGLE = "google";

    private FragmentOnboardingSearchEngineBinding binding;
    private OnboardingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingSearchEngineBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        binding.cardBrave.setOnClickListener(v -> viewModel.selectSearchEngine(SEARCH_BRAVE));
        binding.cardDuckduckgo.setOnClickListener(v -> viewModel.selectSearchEngine(SEARCH_DUCKDUCKGO));
        binding.cardYahoo.setOnClickListener(v -> viewModel.selectSearchEngine(SEARCH_YAHOO));
        binding.cardGoogle.setOnClickListener(v -> viewModel.selectSearchEngine(SEARCH_GOOGLE));

        viewModel.getSelectedSearchEngine().observe(getViewLifecycleOwner(), selected -> {
            OnboardingUiHelper.styleGridOptionCard(
                    binding.cardBrave, binding.tvBrave, binding.ivRadioBrave,
                    SEARCH_BRAVE.equals(selected));
            OnboardingUiHelper.styleGridOptionCard(
                    binding.cardDuckduckgo, binding.tvDuckduckgo, binding.ivRadioDuckduckgo,
                    SEARCH_DUCKDUCKGO.equals(selected));
            OnboardingUiHelper.styleGridOptionCard(
                    binding.cardYahoo, binding.tvYahoo, binding.ivRadioYahoo,
                    SEARCH_YAHOO.equals(selected));
            OnboardingUiHelper.styleGridOptionCard(
                    binding.cardGoogle, binding.tvGoogle, binding.ivRadioGoogle,
                    SEARCH_GOOGLE.equals(selected));
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
