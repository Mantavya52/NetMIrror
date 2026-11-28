package com.example.netmirror.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.netmirror.databinding.FragmentOnboardingCategoryBinding;

/**
 * Onboarding Screen 6: 2x3 Select Category grid matching reference design.
 */
public class OnboardingCategoryFragment extends Fragment {
    public static final String CAT_ALL_VIDEOS = "all_videos";
    public static final String CAT_INSTAGRAM = "instagram";
    public static final String CAT_FACEBOOK = "facebook";
    public static final String CAT_TIKTOK = "tiktok";
    public static final String CAT_TWITTER = "twitter";
    public static final String CAT_YOUTUBE = "youtube";

    private FragmentOnboardingCategoryBinding binding;
    private OnboardingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingCategoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        binding.cardAllVideos.setOnClickListener(v -> viewModel.selectCategory(CAT_ALL_VIDEOS));
        binding.cardInstagram.setOnClickListener(v -> viewModel.selectCategory(CAT_INSTAGRAM));
        binding.cardFacebook.setOnClickListener(v -> viewModel.selectCategory(CAT_FACEBOOK));
        binding.cardTiktok.setOnClickListener(v -> viewModel.selectCategory(CAT_TIKTOK));
        binding.cardTwitter.setOnClickListener(v -> viewModel.selectCategory(CAT_TWITTER));
        binding.cardYoutube.setOnClickListener(v -> viewModel.selectCategory(CAT_YOUTUBE));

        viewModel.getSelectedCategory().observe(getViewLifecycleOwner(), selected -> {
            OnboardingUiHelper.styleGridOptionCard(
                    binding.cardAllVideos, binding.tvAllVideos, binding.ivRadioAllVideos,
                    CAT_ALL_VIDEOS.equals(selected));
            OnboardingUiHelper.styleGridOptionCard(
                    binding.cardInstagram, binding.tvInstagram, binding.ivRadioInstagram,
                    CAT_INSTAGRAM.equals(selected));
            OnboardingUiHelper.styleGridOptionCard(
                    binding.cardFacebook, binding.tvFacebook, binding.ivRadioFacebook,
                    CAT_FACEBOOK.equals(selected));
            OnboardingUiHelper.styleGridOptionCard(
                    binding.cardTiktok, binding.tvTiktok, binding.ivRadioTiktok,
                    CAT_TIKTOK.equals(selected));
            OnboardingUiHelper.styleGridOptionCard(
                    binding.cardTwitter, binding.tvTwitter, binding.ivRadioTwitter,
                    CAT_TWITTER.equals(selected));
            OnboardingUiHelper.styleGridOptionCard(
                    binding.cardYoutube, binding.tvYoutube, binding.ivRadioYoutube,
                    CAT_YOUTUBE.equals(selected));
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
