package com.example.netmirror.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.netmirror.databinding.FragmentOnboardingLanguagesBinding;
import com.example.netmirror.databinding.ItemOnboardingChipBinding;
import com.example.netmirror.model.LanguageOption;
import com.example.netmirror.util.PreferenceOptionsProvider;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Step 1 of Onboarding: Multi-select watch languages (minimum 2).
 */
public class LanguageStepFragment extends Fragment {
    private FragmentOnboardingLanguagesBinding binding;
    private OnboardingViewModel viewModel;
    private final Map<String, ItemOnboardingChipBinding> chipMap = new LinkedHashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingLanguagesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        chipMap.clear();
        binding.chipGroupLanguages.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (LanguageOption option : PreferenceOptionsProvider.getLanguages()) {
            ItemOnboardingChipBinding chip = OnboardingUiHelper.inflateChip(
                    inflater, binding.chipGroupLanguages,
                    option.getEnglishName(), option.getNativeName());
            chip.cardChip.setOnClickListener(v -> viewModel.toggleLanguage(option.getCode()));
            binding.chipGroupLanguages.addView(chip.getRoot());
            chipMap.put(option.getCode(), chip);
        }

        viewModel.getSelectedLanguages().observe(getViewLifecycleOwner(), selected -> {
            for (Map.Entry<String, ItemOnboardingChipBinding> entry : chipMap.entrySet()) {
                boolean isSelected = selected != null && selected.contains(entry.getKey());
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
