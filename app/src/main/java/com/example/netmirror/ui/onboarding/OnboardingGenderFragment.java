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
import com.example.netmirror.databinding.FragmentOnboardingGenderBinding;

/**
 * Onboarding Screen 2: Single-select gender preference.
 */
public class OnboardingGenderFragment extends Fragment {
    public static final String GENDER_FEMALE = "female";
    public static final String GENDER_MALE = "male";
    public static final String GENDER_NON_BINARY = "non_binary";
    public static final String GENDER_PREFER_NOT = "prefer_not_to_say";

    private FragmentOnboardingGenderBinding binding;
    private OnboardingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingGenderBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        binding.cardFemale.setOnClickListener(v -> selectGender(GENDER_FEMALE));
        binding.cardMale.setOnClickListener(v -> selectGender(GENDER_MALE));
        binding.cardNonBinary.setOnClickListener(v -> selectGender(GENDER_NON_BINARY));
        binding.cardPreferNot.setOnClickListener(v -> selectGender(GENDER_PREFER_NOT));

        viewModel.getSelectedGender().observe(getViewLifecycleOwner(), selected -> {
            OnboardingUiHelper.styleSelectableCard(
                    binding.cardFemale, binding.tvFemale, null, binding.ivCheckFemale,
                    GENDER_FEMALE.equals(selected), true);
            OnboardingUiHelper.styleSelectableCard(
                    binding.cardMale, binding.tvMale, null, binding.ivCheckMale,
                    GENDER_MALE.equals(selected), true);
            OnboardingUiHelper.styleSelectableCard(
                    binding.cardNonBinary, binding.tvNonBinary, null, binding.ivCheckNonBinary,
                    GENDER_NON_BINARY.equals(selected), true);
            OnboardingUiHelper.styleSelectableCard(
                    binding.cardPreferNot, binding.tvPreferNot, null, binding.ivCheckPreferNot,
                    GENDER_PREFER_NOT.equals(selected), true);
        });
    }

    private void selectGender(String gender) {
        viewModel.selectGender(gender);
        new UserPreferencesManager(requireContext()).setSelectedGender(gender);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
