package com.example.netmirror.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.NumberPicker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.netmirror.data.UserPreferencesManager;
import com.example.netmirror.databinding.FragmentOnboardingBirthDateBinding;

import java.util.Calendar;
import java.util.Locale;

/**
 * Onboarding Screen 3: Birth Date wheel picker enforcing minimum age of 13 years.
 */
public class OnboardingBirthDateFragment extends Fragment {
    private static final String[] MONTHS = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };
    private static final int MIN_YEAR = 1925;
    private static final int MIN_AGE_YEARS = 13;

    private FragmentOnboardingBirthDateBinding binding;
    private OnboardingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingBirthDateBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        setupPickers();
        restoreSelectedDate();

        NumberPicker.OnValueChangeListener listener = (picker, oldVal, newVal) -> {
            updateMaxDaysForMonth();
            emitSelectedBirthDate();
        };
        binding.pickerMonth.setOnValueChangedListener(listener);
        binding.pickerDay.setOnValueChangedListener(listener);
        binding.pickerYear.setOnValueChangedListener(listener);

        viewModel.isBirthDateValid().observe(getViewLifecycleOwner(), valid -> {
            if (binding != null) {
                binding.tvAgeWarning.setVisibility(Boolean.TRUE.equals(valid) ? View.GONE : View.VISIBLE);
            }
        });
    }

    private void setupPickers() {
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);

        binding.pickerMonth.setMinValue(1);
        binding.pickerMonth.setMaxValue(12);
        binding.pickerMonth.setDisplayedValues(MONTHS);
        binding.pickerMonth.setWrapSelectorWheel(true);

        binding.pickerYear.setMinValue(MIN_YEAR);
        binding.pickerYear.setMaxValue(currentYear);
        binding.pickerYear.setWrapSelectorWheel(false);

        binding.pickerDay.setMinValue(1);
        binding.pickerDay.setMaxValue(31);
        binding.pickerDay.setFormatter(val -> String.format(Locale.US, "%02d", val));
        binding.pickerDay.setWrapSelectorWheel(true);
    }

    private void restoreSelectedDate() {
        int year = 2006;
        int month = 10;
        int day = 3;

        String saved = viewModel.getSelectedBirthDate().getValue();
        if (saved != null && saved.matches("\\d{4}-\\d{2}-\\d{2}")) {
            String[] parts = saved.split("-");
            try {
                year = Integer.parseInt(parts[0]);
                month = Integer.parseInt(parts[1]);
                day = Integer.parseInt(parts[2]);
            } catch (NumberFormatException ignored) {
            }
        }

        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        year = Math.max(MIN_YEAR, Math.min(currentYear, year));
        month = Math.max(1, Math.min(12, month));

        binding.pickerYear.setValue(year);
        binding.pickerMonth.setValue(month);
        updateMaxDaysForMonth();
        binding.pickerDay.setValue(Math.max(1, Math.min(binding.pickerDay.getMaxValue(), day)));
        emitSelectedBirthDate();
    }

    private void updateMaxDaysForMonth() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, binding.pickerYear.getValue());
        cal.set(Calendar.MONTH, binding.pickerMonth.getValue() - 1);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        int maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        if (binding.pickerDay.getValue() > maxDays) {
            binding.pickerDay.setValue(maxDays);
        }
        binding.pickerDay.setMaxValue(maxDays);
    }

    private void emitSelectedBirthDate() {
        int year = binding.pickerYear.getValue();
        int month = binding.pickerMonth.getValue();
        int day = binding.pickerDay.getValue();

        Calendar dob = Calendar.getInstance();
        dob.set(year, month - 1, day, 0, 0, 0);
        Calendar minDob = Calendar.getInstance();
        minDob.add(Calendar.YEAR, -MIN_AGE_YEARS);

        boolean valid = !dob.after(minDob);
        String iso = String.format(Locale.US, "%04d-%02d-%02d", year, month, day);
        viewModel.setBirthDate(iso, valid);

        if (valid) {
            new UserPreferencesManager(requireContext())
                    .saveOnboardingSelections(null, null, iso, null, null, null, null, null);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
