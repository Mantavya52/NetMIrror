package com.example.netmirror.ui.onboarding;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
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

/**
 * Hosts the 3-step user preference onboarding flow.
 * Supports both first-time launch and edit mode from Settings/Profile.
 */
public class OnboardingActivity extends AppCompatActivity {
    public static final String EXTRA_EDIT_MODE = "extra_edit_mode";

    private ActivityOnboardingBinding binding;
    private OnboardingViewModel viewModel;
    private UserPreferencesManager prefsManager;
    private boolean isEditMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = DataBindingUtil.setContentView(this, R.layout.activity_onboarding);

        ViewCompat.setOnApplyWindowInsetsListener(binding.onboardingRoot, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        prefsManager = new UserPreferencesManager(this);
        viewModel = new ViewModelProvider(this).get(OnboardingViewModel.class);
        isEditMode = getIntent().getBooleanExtra(EXTRA_EDIT_MODE, false);

        if (savedInstanceState == null && isEditMode) {
            viewModel.loadExistingPreferences(prefsManager);
        }

        setupViewPager();
        setupListeners();
        observeSelections();
        updateStepUi(0);
    }

    private void setupViewPager() {
        OnboardingPagerAdapter pagerAdapter = new OnboardingPagerAdapter(this);
        binding.viewPagerOnboarding.setAdapter(pagerAdapter);
        binding.viewPagerOnboarding.setUserInputEnabled(false);
        binding.viewPagerOnboarding.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateStepUi(position);
            }
        });
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> handleBackNavigation());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleBackNavigation();
            }
        });

        binding.btnContinue.setOnClickListener(v -> {
            int current = binding.viewPagerOnboarding.getCurrentItem();
            if (!viewModel.isStepValid(current)) {
                return;
            }
            if (current < 2) {
                binding.viewPagerOnboarding.setCurrentItem(current + 1, true);
            } else {
                completeOnboarding();
            }
        });
    }

    private void handleBackNavigation() {
        int current = binding.viewPagerOnboarding.getCurrentItem();
        if (current > 0) {
            binding.viewPagerOnboarding.setCurrentItem(current - 1, true);
        } else if (isEditMode) {
            finish();
        }
    }

    private void observeSelections() {
        viewModel.getSelectedLanguages().observe(this,
                langs -> updateButtonState(binding.viewPagerOnboarding.getCurrentItem()));
        viewModel.getSelectedCountry().observe(this,
                country -> updateButtonState(binding.viewPagerOnboarding.getCurrentItem()));
        viewModel.getSelectedGenres().observe(this,
                genres -> updateButtonState(binding.viewPagerOnboarding.getCurrentItem()));
    }

    private void updateStepUi(int step) {
        int red = ContextCompat.getColor(this, R.color.nmirror_red);
        int inactive = OnboardingUiHelper.resolveAttr(
                this, com.google.android.material.R.attr.colorSurfaceVariant);

        binding.progressStep1.setBackgroundColor(red);
        binding.progressStep2.setBackgroundColor(step >= 1 ? red : inactive);
        binding.progressStep3.setBackgroundColor(step >= 2 ? red : inactive);

        if (step == 0) {
            binding.tvStepLabel.setText(R.string.onboarding_step_1);
            binding.btnBack.setVisibility(isEditMode ? View.VISIBLE : View.INVISIBLE);
        } else if (step == 1) {
            binding.tvStepLabel.setText(R.string.onboarding_step_2);
            binding.btnBack.setVisibility(View.VISIBLE);
        } else {
            binding.tvStepLabel.setText(R.string.onboarding_step_3);
            binding.btnBack.setVisibility(View.VISIBLE);
        }

        updateButtonState(step);
    }

    private void updateButtonState(int step) {
        boolean valid = viewModel.isStepValid(step);
        binding.btnContinue.setEnabled(valid);

        int red = ContextCompat.getColor(this, R.color.nmirror_red);
        int white = ContextCompat.getColor(this, R.color.text_primary_dark);
        int disabledBg = OnboardingUiHelper.resolveAttr(
                this, com.google.android.material.R.attr.colorSurfaceVariant);
        int disabledText = OnboardingUiHelper.resolveAttr(
                this, com.google.android.material.R.attr.colorOnSurfaceVariant);

        if (valid) {
            binding.btnContinue.setBackgroundTintList(ColorStateList.valueOf(red));
            binding.btnContinue.setTextColor(white);
            binding.btnContinue.setText(step == 2 ? R.string.onboarding_finish : R.string.onboarding_continue);
        } else {
            binding.btnContinue.setBackgroundTintList(ColorStateList.valueOf(disabledBg));
            binding.btnContinue.setTextColor(disabledText);
            binding.btnContinue.setText(step == 1
                    ? R.string.onboarding_select_country
                    : R.string.onboarding_select_at_least_2);
        }
    }

    private void completeOnboarding() {
        viewModel.saveToPreferences(prefsManager);
        if (isEditMode) {
            setResult(RESULT_OK);
            finish();
        } else {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }
    }
}
