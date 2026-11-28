package com.example.netmirror.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.example.netmirror.R;
import com.example.netmirror.databinding.FragmentOnboardingShowcaseBinding;

/**
 * Reusable showcase fragment for Onboarding Screens 6, 7, and 8.
 */
public class OnboardingShowcaseFragment extends Fragment {
    private static final String ARG_STEP_INDEX = "arg_step_index";

    private FragmentOnboardingShowcaseBinding binding;

    public static OnboardingShowcaseFragment newInstance(int stepIndex) {
        OnboardingShowcaseFragment fragment = new OnboardingShowcaseFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_STEP_INDEX, stepIndex);
        fragment.setArguments(args);
        return fragment;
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
        int stepIndex = getArguments() != null ? getArguments().getInt(ARG_STEP_INDEX, 5) : 5;

        ShowcaseContent content = resolveContent(stepIndex);
        binding.ivIllustration.setImageResource(content.illustrationRes);
        binding.tvTitle.setText(content.titleRes);
        binding.tvDescription.setText(content.descRes);
    }

    private ShowcaseContent resolveContent(int stepIndex) {
        switch (stepIndex) {
            case 5:
                return new ShowcaseContent(
                        R.drawable.ill_onboarding_movies,
                        R.string.onb4_title,
                        R.string.onb4_desc
                );
            case 6:
                return new ShowcaseContent(
                        R.drawable.ill_onboarding_tv,
                        R.string.onb5_title,
                        R.string.onb5_desc
                );
            case 7:
            default:
                return new ShowcaseContent(
                        R.drawable.ill_onboarding_quality,
                        R.string.onb7_title,
                        R.string.onb7_desc
                );
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private static final class ShowcaseContent {
        @DrawableRes final int illustrationRes;
        @StringRes final int titleRes;
        @StringRes final int descRes;

        ShowcaseContent(@DrawableRes int illustrationRes,
                        @StringRes int titleRes, @StringRes int descRes) {
            this.illustrationRes = illustrationRes;
            this.titleRes = titleRes;
            this.descRes = descRes;
        }
    }
}
