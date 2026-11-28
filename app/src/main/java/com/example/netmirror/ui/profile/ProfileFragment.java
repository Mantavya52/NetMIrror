package com.example.netmirror.ui.profile;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.netmirror.BuildConfig;
import com.example.netmirror.R;
import com.example.netmirror.data.UserPreferencesManager;
import com.example.netmirror.databinding.FragmentProfileBinding;
import com.example.netmirror.model.LanguageOption;
import com.example.netmirror.util.LocaleHelper;
import com.example.netmirror.util.PreferenceOptionsProvider;
import com.example.netmirror.util.ThemeHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/**
 * Displays appearance & language settings, support/legal actions (share, rate, privacy policy),
 * and app information.
 */
public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private UserPreferencesManager prefsManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefsManager = new UserPreferencesManager(requireContext());

        binding.tvVersion.setText(getString(R.string.profile_version_format, BuildConfig.VERSION_NAME));

        setupClickListeners();
        refreshProfileSummary();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null && prefsManager != null) {
            refreshProfileSummary();
        }
    }

    public void refreshProfileSummary() {
        if (binding == null || !isAdded()) {
            return;
        }
        Context ctx = requireContext();
        binding.tvAppThemeValue.setText(ThemeHelper.getThemeDisplayName(ctx, prefsManager.getAppTheme()));
        binding.tvAppLanguageValue.setText(resolveAppLanguageDisplay(prefsManager.getAppLanguage()));
    }

    private void setupClickListeners() {
        binding.rowAppTheme.setOnClickListener(v -> showThemePickerDialog());
        binding.rowAppLanguage.setOnClickListener(v -> showAppLanguagePickerDialog());
        binding.rowShareApp.setOnClickListener(v -> shareApp());
        binding.rowRateUs.setOnClickListener(v -> rateApp());
        binding.rowPrivacyPolicy.setOnClickListener(v -> showPrivacyPolicyDialog());
        binding.rowAbout.setOnClickListener(v -> showAboutDialog());
    }

    private void showThemePickerDialog() {
        String[] keys = ThemeHelper.getThemeKeys();
        String[] labels = new String[keys.length];
        String currentTheme = prefsManager.getAppTheme();
        int checkedIndex = 0;

        for (int i = 0; i < keys.length; i++) {
            labels[i] = ThemeHelper.getThemeDisplayName(requireContext(), keys[i]);
            if (keys[i].equals(currentTheme)) {
                checkedIndex = i;
            }
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.profile_choose_theme)
                .setSingleChoiceItems(labels, checkedIndex, (dialog, which) -> {
                    String selectedKey = keys[which];
                    dialog.dismiss();
                    if (!selectedKey.equals(currentTheme) && getActivity() != null) {
                        ThemeHelper.selectTheme(requireActivity(), selectedKey);
                    }
                })
                .setNegativeButton(R.string.profile_cancel, null)
                .show();
    }

    private void showAppLanguagePickerDialog() {
        List<LanguageOption> options = PreferenceOptionsProvider.getAppLanguages();
        String[] labels = new String[options.size()];
        String currentCode = prefsManager.getAppLanguage();
        if (currentCode == null || currentCode.isEmpty()) {
            currentCode = "en";
        }

        int checkedIndex = 0;
        for (int i = 0; i < options.size(); i++) {
            LanguageOption option = options.get(i);
            String nativeName = option.getNativeName();
            if (nativeName != null && !nativeName.isEmpty() && !nativeName.equalsIgnoreCase(option.getEnglishName())) {
                labels[i] = option.getEnglishName() + " (" + nativeName + ")";
            } else {
                labels[i] = option.getEnglishName();
            }
            if (option.getCode().equals(currentCode)) {
                checkedIndex = i;
            }
        }

        final String activeCode = currentCode;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.profile_choose_language)
                .setSingleChoiceItems(labels, checkedIndex, (dialog, which) -> {
                    String selectedCode = options.get(which).getCode();
                    dialog.dismiss();
                    if (!selectedCode.equals(activeCode)) {
                        prefsManager.setAppLanguage(selectedCode);
                        LocaleHelper.applyLanguage(selectedCode);
                        refreshProfileSummary();
                    }
                })
                .setNegativeButton(R.string.profile_cancel, null)
                .show();
    }

    private void shareApp() {
        String packageName = requireContext().getPackageName();
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name));
        shareIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.profile_share_message, packageName));
        startActivity(Intent.createChooser(shareIntent, getString(R.string.profile_share_chooser_title)));
    }

    private void rateApp() {
        String packageName = requireContext().getPackageName();
        Intent marketIntent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("market://details?id=" + packageName));
        try {
            startActivity(marketIntent);
        } catch (ActivityNotFoundException e) {
            Intent webIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + packageName));
            try {
                startActivity(webIntent);
            } catch (ActivityNotFoundException ex) {
                Toast.makeText(requireContext(), R.string.profile_rate_fallback, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showPrivacyPolicyDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.profile_privacy_policy)
                .setMessage(R.string.profile_privacy_policy_message)
                .setPositiveButton(R.string.profile_ok, null)
                .show();
    }

    private void showAboutDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.profile_about_title)
                .setMessage(getString(R.string.profile_about_message, BuildConfig.VERSION_NAME))
                .setPositiveButton(R.string.profile_ok, null)
                .show();
    }

    private String resolveAppLanguageDisplay(String code) {
        String target = (code == null || code.isEmpty()) ? "en" : code;
        for (LanguageOption option : PreferenceOptionsProvider.getAppLanguages()) {
            if (option.getCode().equals(target)) {
                return option.getEnglishName();
            }
        }
        return "English";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
