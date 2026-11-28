package com.example.netmirror.ui.onboarding;

import android.app.ActivityOptions;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.example.netmirror.MainActivity;
import com.example.netmirror.R;
import com.example.netmirror.data.UserPreferencesManager;
import com.example.netmirror.databinding.ActivityOnboardingBinding;
import com.example.netmirror.util.LocaleHelper;
import com.example.netmirror.util.ThemeHelper;

import java.util.Set;

/**
 * Hosts the 10-screen first-launch onboarding experience with unified step header and footer.
 * Also preserves the 3-step preference editor when launched from Profile (EXTRA_EDIT_MODE).
 */
public class OnboardingActivity extends AppCompatActivity {
    public static final String EXTRA_EDIT_MODE = "extra_edit_mode";
    public static final int TOTAL_ONBOARDING_STEPS = 10;
    private static final int TOTAL_EDIT_STEPS = 3;
    private static final long NAV_DEBOUNCE_MS = 320L;

    private ActivityOnboardingBinding binding;
    private OnboardingViewModel viewModel;
    private UserPreferencesManager prefsManager;
    private boolean isEditMode;
    private long lastNavigationTimeMs = 0L;
    private boolean hasNavigatedHome = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyActivityTheme(this);
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = DataBindingUtil.setContentView(this, R.layout.activity_onboarding);

        ViewCompat.setOnApplyWindowInsetsListener(binding.onboardingRoot, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        prefsManager = new UserPreferencesManager(this);
        viewModel = new ViewModelProvider(this).get(OnboardingViewModel.class);
        isEditMode = getIntent().getBooleanExtra(EXTRA_EDIT_MODE, false);

        if (isEditMode) {
            setupEditMode(savedInstanceState);
        } else {
            setupOnboardingMode(savedInstanceState);
        }
    }

    private void setupOnboardingMode(Bundle savedInstanceState) {
        binding.layoutDots.setVisibility(View.VISIBLE);

        if (savedInstanceState == null) {
            viewModel.loadSavedOnboardingSelections(prefsManager);
        }

        OnboardingPagerAdapter pagerAdapter = new OnboardingPagerAdapter(this);
        binding.viewPagerOnboarding.setAdapter(pagerAdapter);
        binding.viewPagerOnboarding.setUserInputEnabled(false);
        binding.viewPagerOnboarding.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                viewModel.setCurrentOnboardingStep(position);
                updateOnboardingStepUi(position);
            }
        });

        binding.btnBack.setOnClickListener(v -> goBack());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goBack();
            }
        });

        binding.btnContinue.setOnClickListener(v -> handleOnboardingContinue());

        viewModel.getSelectedAppLanguage().observe(this,
                lang -> updateOnboardingButtonState(binding.viewPagerOnboarding.getCurrentItem()));
        viewModel.getSelectedGender().observe(this,
                gender -> updateOnboardingButtonState(binding.viewPagerOnboarding.getCurrentItem()));
        viewModel.getSelectedLanguages().observe(this,
                langs -> updateOnboardingButtonState(binding.viewPagerOnboarding.getCurrentItem()));
        viewModel.getSelectedGenres().observe(this,
                genres -> updateOnboardingButtonState(binding.viewPagerOnboarding.getCurrentItem()));

        int restoredStep = viewModel.getCurrentOnboardingStep();
        if (restoredStep > 0 && restoredStep < TOTAL_ONBOARDING_STEPS) {
            binding.viewPagerOnboarding.setCurrentItem(restoredStep, false);
            updateOnboardingStepUi(restoredStep);
        } else {
            updateOnboardingStepUi(0);
        }
    }

    private void handleOnboardingContinue() {
        if (hasNavigatedHome || isNavigationDebounced()) {
            return;
        }
        int current = binding.viewPagerOnboarding.getCurrentItem();
        if (!canAdvanceFrom(current)) {
            return;
        }

        if (current == 0) {
            String code = viewModel.getSelectedAppLanguage().getValue();
            if (code == null || code.isEmpty()) {
                return;
            }
            prefsManager.setAppLanguage(code);
            goNext(false);
            LocaleHelper.applyLanguage(code);
        } else if (current < TOTAL_ONBOARDING_STEPS - 1) {
            goNext(true);
        } else {
            finishOnboardingAndOpenHome();
        }
    }

    private void updateOnboardingStepUi(int step) {
        OnboardingUiHelper.renderSegments(
                binding.layoutSegments, step + 1, TOTAL_ONBOARDING_STEPS);
        OnboardingUiHelper.renderDots(
                binding.layoutDots, step, TOTAL_ONBOARDING_STEPS);
        binding.tvStepLabel.setText(
                getString(R.string.onb_step_format, step + 1, TOTAL_ONBOARDING_STEPS));
        binding.btnBack.setVisibility(step == 0 ? View.INVISIBLE : View.VISIBLE);
        updateOnboardingButtonState(step);
    }

    private void updateOnboardingButtonState(int step) {
        boolean valid = canAdvanceFrom(step);
        String label;
        if (step == 0) {
            label = getString(valid ? R.string.onboarding_continue : R.string.onb1_select_prompt);
        } else if (step == 1) {
            label = getString(valid ? R.string.onboarding_continue : R.string.onb2_select_prompt);
        } else if (step == 2 || step == 4) {
            label = getString(valid ? R.string.onboarding_continue : R.string.onboarding_select_at_least_2);
        } else if (step == 8) {
            label = getString(R.string.onb9_button);
        } else if (step == 9) {
            label = getString(R.string.onb10_button);
        } else {
            label = getString(R.string.onboarding_next);
        }

        OnboardingUiHelper.styleActionButton(binding.btnContinue, valid, label);

        if (step == 8) {
            binding.btnContinue.setIconResource(R.drawable.ic_sparkle);
            binding.btnContinue.setIconTint(ColorStateList.valueOf(
                    ThemeHelper.resolveColor(this, com.google.android.material.R.attr.colorOnPrimary)));
        } else {
            binding.btnContinue.setIcon(null);
        }
    }

    public void goNext() {
        goNext(true);
    }

    public void goNextImmediate() {
        goNext(false);
    }

    private void goNext(boolean smoothScroll) {
        if (isEditMode || hasNavigatedHome || isNavigationDebounced()) {
            return;
        }
        int current = binding.viewPagerOnboarding.getCurrentItem();
        if (!canAdvanceFrom(current)) {
            return;
        }
        if (current < TOTAL_ONBOARDING_STEPS - 1) {
            lastNavigationTimeMs = SystemClock.elapsedRealtime();
            int nextStep = current + 1;
            viewModel.setCurrentOnboardingStep(nextStep);
            binding.viewPagerOnboarding.setCurrentItem(nextStep, smoothScroll);
        }
    }

    public void goBack() {
        if (isEditMode || hasNavigatedHome || isNavigationDebounced()) {
            return;
        }
        int current = binding.viewPagerOnboarding.getCurrentItem();
        if (current > 0) {
            lastNavigationTimeMs = SystemClock.elapsedRealtime();
            int prevStep = current - 1;
            viewModel.setCurrentOnboardingStep(prevStep);
            binding.viewPagerOnboarding.setCurrentItem(prevStep, true);
        }
    }

    public void finishOnboardingAndOpenHome() {
        if (hasNavigatedHome || isNavigationDebounced()) {
            return;
        }
        hasNavigatedHome = true;
        lastNavigationTimeMs = SystemClock.elapsedRealtime();

        viewModel.saveNewOnboarding(prefsManager);
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        Bundle options = ActivityOptions.makeCustomAnimation(
                this, android.R.anim.fade_in, android.R.anim.fade_out).toBundle();
        startActivity(intent, options);
        finish();
    }

    private boolean canAdvanceFrom(int stepIndex) {
        switch (stepIndex) {
            case 0:
                String lang = viewModel.getSelectedAppLanguage().getValue();
                return lang != null && !lang.isEmpty();
            case 1:
                String gender = viewModel.getSelectedGender().getValue();
                return gender != null && !gender.isEmpty();
            case 2:
                Set<String> watchLangs = viewModel.getSelectedLanguages().getValue();
                return watchLangs != null && watchLangs.size() >= 2;
            case 4:
                Set<Integer> genres = viewModel.getSelectedGenres().getValue();
                return genres != null && genres.size() >= 2;
            default:
                return true;
        }
    }

    private boolean isNavigationDebounced() {
        long now = SystemClock.elapsedRealtime();
        return (now - lastNavigationTimeMs) < NAV_DEBOUNCE_MS;
    }

    // ---- Existing 3-step Profile Preference Edit Mode ----

    private void setupEditMode(Bundle savedInstanceState) {
        binding.layoutDots.setVisibility(View.GONE);

        if (savedInstanceState == null) {
            viewModel.loadExistingPreferences(prefsManager);
        }

        EditPreferencesPagerAdapter pagerAdapter = new EditPreferencesPagerAdapter(this);
        binding.viewPagerOnboarding.setAdapter(pagerAdapter);
        binding.viewPagerOnboarding.setUserInputEnabled(false);
        binding.viewPagerOnboarding.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateEditStepUi(position);
            }
        });

        binding.btnBack.setOnClickListener(v -> handleEditBackNavigation());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleEditBackNavigation();
            }
        });

        binding.btnContinue.setOnClickListener(v -> {
            int current = binding.viewPagerOnboarding.getCurrentItem();
            if (!viewModel.isStepValid(current)) {
                return;
            }
            if (current < TOTAL_EDIT_STEPS - 1) {
                binding.viewPagerOnboarding.setCurrentItem(current + 1, true);
            } else {
                viewModel.saveToPreferences(prefsManager);
                setResult(RESULT_OK);
                finish();
            }
        });

        viewModel.getSelectedLanguages().observe(this,
                langs -> updateEditButtonState(binding.viewPagerOnboarding.getCurrentItem()));
        viewModel.getSelectedCountry().observe(this,
                country -> updateEditButtonState(binding.viewPagerOnboarding.getCurrentItem()));
        viewModel.getSelectedGenres().observe(this,
                genres -> updateEditButtonState(binding.viewPagerOnboarding.getCurrentItem()));

        updateEditStepUi(0);
    }

    private void handleEditBackNavigation() {
        int current = binding.viewPagerOnboarding.getCurrentItem();
        if (current > 0) {
            binding.viewPagerOnboarding.setCurrentItem(current - 1, true);
        } else {
            finish();
        }
    }

    private void updateEditStepUi(int step) {
        OnboardingUiHelper.renderSegments(
                binding.layoutSegments, step + 1, TOTAL_EDIT_STEPS);

        if (step == 0) {
            binding.tvStepLabel.setText(R.string.onboarding_step_1);
        } else if (step == 1) {
            binding.tvStepLabel.setText(R.string.onboarding_step_2);
        } else {
            binding.tvStepLabel.setText(R.string.onboarding_step_3);
        }
        binding.btnBack.setVisibility(View.VISIBLE);
        updateEditButtonState(step);
    }

    private void updateEditButtonState(int step) {
        boolean valid = viewModel.isStepValid(step);
        String label;
        if (valid) {
            label = getString(step == 2 ? R.string.onboarding_finish : R.string.onboarding_continue);
        } else {
            label = getString(step == 1
                    ? R.string.onboarding_select_country
                    : R.string.onboarding_select_at_least_2);
        }
        OnboardingUiHelper.styleActionButton(binding.btnContinue, valid, label);
    }
}
