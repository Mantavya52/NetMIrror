package com.example.netmirror.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.netmirror.databinding.FragmentOnboardingAgeRangeBinding;

/**
 * Onboarding Screen 4: 2x2 Age Range selection grid.
 */
public class OnboardingAgeRangeFragment extends Fragment {
    public static final String AGE_18_24 = "18-24";
    public static final String AGE_25_31 = "25-31";
    public static final String AGE_32_39 = "32-39";
    public static final String AGE_40_PLUS = "40+";

    private FragmentOnboardingAgeRangeBinding binding;
    private OnboardingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingAgeRangeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        binding.cardAge1824.setOnClickListener(v -> viewModel.selectAgeRange(AGE_18_24));
        binding.cardAge2531.setOnClickListener(v -> viewModel.selectAgeRange(AGE_25_31));
        binding.cardAge3239.setOnClickListener(v -> viewModel.selectAgeRange(AGE_32_39));
        binding.cardAge40Plus.setOnClickListener(v -> viewModel.selectAgeRange(AGE_40_PLUS));

        viewModel.getSelectedAgeRange().observe(getViewLifecycleOwner(), selected -> {
            OnboardingUiHelper.styleGridOptionCard(
                    binding.cardAge1824, binding.tvAge1824, binding.ivRadio1824,
                    AGE_18_24.equals(selected));
            OnboardingUiHelper.styleGridOptionCard(
                    binding.cardAge2531, binding.tvAge2531, binding.ivRadio2531,
                    AGE_25_31.equals(selected));
            OnboardingUiHelper.styleGridOptionCard(
                    binding.cardAge3239, binding.tvAge3239, binding.ivRadio3239,
                    AGE_32_39.equals(selected));
            OnboardingUiHelper.styleGridOptionCard(
                    binding.cardAge40Plus, binding.tvAge40Plus, binding.ivRadio40Plus,
                    AGE_40_PLUS.equals(selected));
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
