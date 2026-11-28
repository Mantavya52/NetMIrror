package com.example.netmirror.ui.onboarding;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * Supplies all 10 onboarding screen Fragments in the exact requested sequence:
 * 1. App Language Selection
 * 2. Gender Selection
 * 3. Watch Languages (LanguageStepFragment)
 * 4. What Do You Watch Most (Reference Image 3)
 * 5. Genres Selection (GenreStepFragment)
 * 6. Discover Movies
 * 7. Explore TV Shows
 * 8. Entertainment Like Never Before
 * 9. That's Everything (Reference Image 5)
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
                return new LanguageStepFragment();
            case 3:
                return new OnboardingWatchMostFragment();
            case 4:
                return new GenreStepFragment();
            case 5:
            case 6:
            case 7:
                return OnboardingShowcaseFragment.newInstance(position);
            case 8:
                return new OnboardingReadyFragment();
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
