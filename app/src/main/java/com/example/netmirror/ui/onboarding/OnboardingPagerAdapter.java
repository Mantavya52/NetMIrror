package com.example.netmirror.ui.onboarding;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * Supplies all 10 onboarding screen Fragments in the exact requested sequence:
 * 1. App Language Selection
 * 2. Gender Selection (default: Female)
 * 3. Your Birth Date (13+ validation)
 * 4. Select Age Range
 * 5. What Do You Watch Most
 * 6. Select Category
 * 7. Genres Selection
 * 8. Preferred Search
 * 9. Discover Movies
 * 10. Welcome to NetMirror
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
                return new OnboardingLanguageFragment();
            case 1:
                return new OnboardingGenderFragment();
            case 2:
                return new OnboardingBirthDateFragment();
            case 3:
                return new OnboardingAgeRangeFragment();
            case 4:
                return new OnboardingWatchMostFragment();
            case 5:
                return new OnboardingCategoryFragment();
            case 6:
                return new GenreStepFragment();
            case 7:
                return new OnboardingSearchEngineFragment();
            case 8:
                return OnboardingShowcaseFragment.newInstance();
            case 9:
                return new OnboardingWelcomeFragment();
            default:
                throw new IllegalArgumentException("Invalid onboarding step: " + position);
        }
    }

    @Override
    public int getItemCount() {
        return OnboardingActivity.TOTAL_ONBOARDING_STEPS;
    }
}
