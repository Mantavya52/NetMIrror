package com.example.netmirror.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.netmirror.databinding.FragmentOnboardingCountryBinding;
import com.example.netmirror.databinding.ItemOnboardingChipBinding;
import com.example.netmirror.model.CountryOption;
import com.example.netmirror.util.PreferenceOptionsProvider;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Step 2 of Onboarding: Single-select viewing country.
 */
public class CountryStepFragment extends Fragment {
    private FragmentOnboardingCountryBinding binding;
    private OnboardingViewModel viewModel;
    private final Map<String, ItemOnboardingChipBinding> chipMap = new LinkedHashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingCountryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        chipMap.clear();
        binding.chipGroupCountries.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (CountryOption option : PreferenceOptionsProvider.getCountries()) {
            ItemOnboardingChipBinding chip = OnboardingUiHelper.inflateChip(
                    inflater, binding.chipGroupCountries, option.getDisplayName(), null);
            chip.cardChip.setOnClickListener(v -> viewModel.selectCountry(option.getIsoCode()));
            binding.chipGroupCountries.addView(chip.getRoot());
            chipMap.put(option.getIsoCode(), chip);
        }

        viewModel.getSelectedCountry().observe(getViewLifecycleOwner(), selectedCode -> {
            for (Map.Entry<String, ItemOnboardingChipBinding> entry : chipMap.entrySet()) {
                boolean isSelected = entry.getKey().equals(selectedCode);
                OnboardingUiHelper.applyChipSelectionStyle(entry.getValue(), isSelected);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        chipMap.clear();
        binding = null;
    }
}
