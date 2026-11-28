package com.example.netmirror.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.netmirror.databinding.FragmentOnboardingLanguageSelectBinding;
import com.example.netmirror.databinding.ItemOnboardingChipBinding;
import com.example.netmirror.model.LanguageOption;
import com.example.netmirror.util.PreferenceOptionsProvider;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Onboarding Screen 1: Single-select app UI language selection.
 */
public class OnboardingLanguageFragment extends Fragment {
    private FragmentOnboardingLanguageSelectBinding binding;
    private OnboardingViewModel viewModel;
    private final Map<String, ItemOnboardingChipBinding> chipMap = new LinkedHashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingLanguageSelectBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        chipMap.clear();
        binding.chipGroupAppLanguages.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (LanguageOption option : PreferenceOptionsProvider.getAppLanguages()) {
            String secondary = option.getNativeName().equalsIgnoreCase(option.getEnglishName())
                    ? null : option.getNativeName();
            ItemOnboardingChipBinding chip = OnboardingUiHelper.inflateChip(
                    inflater, binding.chipGroupAppLanguages, option.getEnglishName(), secondary);
            chip.cardChip.setOnClickListener(v -> viewModel.selectAppLanguage(option.getCode()));
            binding.chipGroupAppLanguages.addView(chip.getRoot());
            chipMap.put(option.getCode(), chip);
        }

        viewModel.getSelectedAppLanguage().observe(getViewLifecycleOwner(), selectedCode -> {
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
