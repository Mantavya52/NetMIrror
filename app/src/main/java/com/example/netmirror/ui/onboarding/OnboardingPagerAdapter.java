package com.example.netmirror.ui.onboarding;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * Supplies the 3 onboarding step Fragments to ViewPager2.
 */
public class OnboardingPagerAdapter extends FragmentStateAdapter {

    public OnboardingPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new LanguageStepFragment();
            case 1:
                return new CountryStepFragment();
            case 2:
                return new GenreStepFragment();
            default:
                throw new IllegalArgumentException("Invalid onboarding step: " + position);
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
