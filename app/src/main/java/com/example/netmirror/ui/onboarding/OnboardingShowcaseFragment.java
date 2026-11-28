package com.example.netmirror.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.netmirror.R;
import com.example.netmirror.databinding.FragmentOnboardingShowcaseBinding;

/**
 * Onboarding Screen 9: Discover Movies showcase screen.
 */
public class OnboardingShowcaseFragment extends Fragment {
    private FragmentOnboardingShowcaseBinding binding;

    public static OnboardingShowcaseFragment newInstance() {
        return new OnboardingShowcaseFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingShowcaseBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.ivIllustration.setImageResource(R.drawable.ill_onboarding_movies);
        binding.tvTitle.setText(R.string.onb4_title);
        binding.tvDescription.setText(R.string.onb4_desc);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
