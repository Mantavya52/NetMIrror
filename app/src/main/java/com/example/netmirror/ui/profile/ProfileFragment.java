package com.example.netmirror.ui.profile;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.bumptech.glide.Glide;
import com.example.netmirror.BuildConfig;
import com.example.netmirror.MainActivity;
import com.example.netmirror.R;
import com.example.netmirror.adapter.GenreGridAdapter;
import com.example.netmirror.data.UserPreferencesManager;
import com.example.netmirror.database.AppDatabase;
import com.example.netmirror.databinding.BottomSheetGenresBinding;
import com.example.netmirror.databinding.BottomSheetLanguagesRegionsBinding;
import com.example.netmirror.databinding.FragmentProfileBinding;
import com.example.netmirror.databinding.ItemOnboardingChipBinding;
import com.example.netmirror.model.CountryOption;
import com.example.netmirror.model.GenreOption;
import com.example.netmirror.model.LanguageOption;
import com.example.netmirror.ui.onboarding.OnboardingActivity;
import com.example.netmirror.ui.onboarding.OnboardingUiHelper;
import com.example.netmirror.util.LocaleHelper;
import com.example.netmirror.util.PreferenceOptionsProvider;
import com.example.netmirror.util.ThemeHelper;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Displays the user's taste profile, appearance & language settings, notification toggles,
 * storage actions, and app information.
 */
public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private UserPreferencesManager prefsManager;
    private final ExecutorService cacheExecutor = Executors.newSingleThreadExecutor();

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

        AppDatabase.getInstance(requireContext())
                .watchlistDao()
                .getCount()
                .observe(getViewLifecycleOwner(), count -> {
                    if (binding != null) {
                        binding.tvStatSaved.setText(String.valueOf(count != null ? count : 0));
                    }
                });

        setupClickListeners();
        setupNotificationSwitches();
        refreshProfileSummary();
        refreshCacheSize();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null && prefsManager != null) {
            refreshProfileSummary();
            refreshCacheSize();
        }
    }

    public void refreshProfileSummary() {
        if (binding == null || !isAdded()) {
            return;
        }
        Context ctx = requireContext();
        Set<Integer> selectedGenres = prefsManager.getSelectedGenres();
        Set<String> selectedLanguages = prefsManager.getSelectedLanguages();
        String selectedCountry = prefsManager.getSelectedCountry();

        binding.tvStatGenres.setText(String.valueOf(selectedGenres.size()));
        binding.tvStatLanguages.setText(String.valueOf(selectedLanguages.size()));

        boolean hasTasteProfile = !selectedGenres.isEmpty() || !selectedLanguages.isEmpty();
        binding.tvTasteSubtitle.setText(hasTasteProfile
                ? R.string.profile_taste_subtitle_active
                : R.string.profile_taste_subtitle_empty);

        binding.tvFavGenresValue.setText(formatSelectedGenres(ctx, selectedGenres));
        binding.tvLanguagesRegionsValue.setText(formatLanguagesAndRegion(ctx, selectedLanguages, selectedCountry));
        binding.tvAppThemeValue.setText(ThemeHelper.getThemeDisplayName(ctx, prefsManager.getAppTheme()));
        binding.tvAppLanguageValue.setText(resolveAppLanguageDisplay(prefsManager.getAppLanguage()));
    }

    private void setupClickListeners() {
        binding.btnEditProfile.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openEditPreferences();
            }
        });

        binding.rowFavGenres.setOnClickListener(v -> showGenresBottomSheet());
        binding.rowLanguagesRegions.setOnClickListener(v -> showLanguagesRegionsBottomSheet());
        binding.rowAppTheme.setOnClickListener(v -> showThemePickerDialog());
        binding.rowAppLanguage.setOnClickListener(v -> showAppLanguagePickerDialog());

        binding.rowClearCache.setOnClickListener(v -> clearAppCache());
        binding.rowResetRecommendations.setOnClickListener(v -> confirmResetRecommendations());
        binding.rowResetSetup.setOnClickListener(v -> confirmResetSetup());
        binding.rowRestartApp.setOnClickListener(v -> restartApp());
        binding.rowAbout.setOnClickListener(v -> showAboutDialog());
    }

    private void setupNotificationSwitches() {
        binding.switchNewReleases.setOnCheckedChangeListener(null);
        binding.switchTrending.setOnCheckedChangeListener(null);

        binding.switchNewReleases.setChecked(prefsManager.isNewReleasesNotifEnabled());
        binding.switchTrending.setChecked(prefsManager.isTrendingNotifEnabled());

        binding.switchNewReleases.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefsManager.setNewReleasesNotifEnabled(isChecked));
        binding.switchTrending.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefsManager.setTrendingNotifEnabled(isChecked));

        binding.rowNotifNewReleases.setOnClickListener(v ->
                binding.switchNewReleases.toggle());
        binding.rowNotifTrending.setOnClickListener(v ->
                binding.switchTrending.toggle());
    }

    private void showGenresBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        BottomSheetGenresBinding sheetBinding = BottomSheetGenresBinding.inflate(getLayoutInflater());
        dialog.setContentView(sheetBinding.getRoot());

        Set<Integer> draftGenres = new HashSet<>(prefsManager.getSelectedGenres());
        final GenreGridAdapter[] adapterRef = new GenreGridAdapter[1];
        adapterRef[0] = new GenreGridAdapter(
                PreferenceOptionsProvider.getGenres(),
                genre -> {
                    int id = genre.getMovieGenreId();
                    if (draftGenres.contains(id)) {
                        draftGenres.remove(id);
                    } else {
                        draftGenres.add(id);
                    }
                    adapterRef[0].setSelectedIds(draftGenres);
                }
        );
        adapterRef[0].setSelectedIds(draftGenres);

        sheetBinding.rvSheetGenres.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        sheetBinding.rvSheetGenres.setAdapter(adapterRef[0]);

        sheetBinding.btnSheetCancel.setOnClickListener(v -> dialog.dismiss());
        sheetBinding.btnSheetSave.setOnClickListener(v -> {
            if (draftGenres.size() < 2) {
                Toast.makeText(requireContext(), R.string.profile_select_at_least_2_genres, Toast.LENGTH_SHORT).show();
                return;
            }
            prefsManager.savePreferences(
                    prefsManager.getSelectedLanguages(),
                    prefsManager.getSelectedCountry(),
                    draftGenres
            );
            refreshProfileSummary();
            dialog.dismiss();
            Toast.makeText(requireContext(), R.string.profile_preferences_saved, Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    private void showLanguagesRegionsBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        BottomSheetLanguagesRegionsBinding sheetBinding =
                BottomSheetLanguagesRegionsBinding.inflate(getLayoutInflater());
        dialog.setContentView(sheetBinding.getRoot());

        final String[] draftCountry = {prefsManager.getSelectedCountry()};
        final Set<String> draftLanguages = new HashSet<>(prefsManager.getSelectedLanguages());

        Map<String, ItemOnboardingChipBinding> countryChips = new LinkedHashMap<>();
        Map<String, ItemOnboardingChipBinding> languageChips = new LinkedHashMap<>();
        LayoutInflater inflater = getLayoutInflater();

        for (CountryOption country : PreferenceOptionsProvider.getCountries()) {
            ItemOnboardingChipBinding chip = OnboardingUiHelper.inflateChip(
                    inflater, sheetBinding.chipGroupSheetCountries, country.getDisplayName(), null);
            OnboardingUiHelper.applyChipSelectionStyle(chip, country.getIsoCode().equals(draftCountry[0]));
            chip.cardChip.setOnClickListener(v -> {
                draftCountry[0] = country.getIsoCode();
                for (Map.Entry<String, ItemOnboardingChipBinding> entry : countryChips.entrySet()) {
                    OnboardingUiHelper.applyChipSelectionStyle(
                            entry.getValue(), entry.getKey().equals(draftCountry[0]));
                }
            });
            sheetBinding.chipGroupSheetCountries.addView(chip.getRoot());
            countryChips.put(country.getIsoCode(), chip);
        }

        for (LanguageOption lang : PreferenceOptionsProvider.getLanguages()) {
            ItemOnboardingChipBinding chip = OnboardingUiHelper.inflateChip(
                    inflater, sheetBinding.chipGroupSheetLanguages,
                    lang.getEnglishName(), lang.getNativeName());
            OnboardingUiHelper.applyChipSelectionStyle(chip, draftLanguages.contains(lang.getCode()));
            chip.cardChip.setOnClickListener(v -> {
                if (draftLanguages.contains(lang.getCode())) {
                    draftLanguages.remove(lang.getCode());
                } else {
                    draftLanguages.add(lang.getCode());
                }
                OnboardingUiHelper.applyChipSelectionStyle(chip, draftLanguages.contains(lang.getCode()));
            });
            sheetBinding.chipGroupSheetLanguages.addView(chip.getRoot());
            languageChips.put(lang.getCode(), chip);
        }

        sheetBinding.btnSheetCancel.setOnClickListener(v -> dialog.dismiss());
        sheetBinding.btnSheetSave.setOnClickListener(v -> {
            if (draftLanguages.size() < 2) {
                Toast.makeText(requireContext(), R.string.profile_select_at_least_2_languages, Toast.LENGTH_SHORT).show();
                return;
            }
            prefsManager.savePreferences(
                    draftLanguages,
                    draftCountry[0],
                    prefsManager.getSelectedGenres()
            );
            refreshProfileSummary();
            dialog.dismiss();
            Toast.makeText(requireContext(), R.string.profile_preferences_saved, Toast.LENGTH_SHORT).show();
        });

        dialog.show();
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

    private void refreshCacheSize() {
        Context appContext = requireContext().getApplicationContext();
        cacheExecutor.execute(() -> {
            long totalBytes = getDirectorySize(appContext.getCacheDir())
                    + getDirectorySize(appContext.getExternalCacheDir());
            String formattedSize = formatMegabytes(totalBytes);
            if (isAdded() && binding != null) {
                binding.getRoot().post(() -> {
                    if (isAdded() && binding != null) {
                        binding.tvCacheSize.setText(getString(R.string.profile_cache_size_format, formattedSize));
                    }
                });
            }
        });
    }

    private void clearAppCache() {
        Context appContext = requireContext().getApplicationContext();
        Glide.get(appContext).clearMemory();
        cacheExecutor.execute(() -> {
            Glide.get(appContext).clearDiskCache();
            deleteDirectoryContents(appContext.getCacheDir());
            deleteDirectoryContents(appContext.getExternalCacheDir());

            long remainingBytes = getDirectorySize(appContext.getCacheDir())
                    + getDirectorySize(appContext.getExternalCacheDir());
            String formattedSize = formatMegabytes(remainingBytes);

            if (isAdded() && binding != null) {
                binding.getRoot().post(() -> {
                    if (isAdded() && binding != null) {
                        binding.tvCacheSize.setText(getString(R.string.profile_cache_size_format, formattedSize));
                        Toast.makeText(requireContext(), R.string.profile_cache_cleared, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void confirmResetRecommendations() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.profile_reset_recommendations_confirm_title)
                .setMessage(R.string.profile_reset_recommendations_confirm_msg)
                .setNegativeButton(R.string.profile_cancel, null)
                .setPositiveButton(R.string.profile_reset_action, (dialog, which) -> {
                    prefsManager.clearTasteProfile();
                    refreshProfileSummary();
                    Toast.makeText(requireContext(), R.string.profile_reset_recommendations_done, Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void confirmResetSetup() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.profile_reset_setup_confirm_title)
                .setMessage(R.string.profile_reset_setup_confirm_msg)
                .setNegativeButton(R.string.profile_cancel, null)
                .setPositiveButton(R.string.profile_reset_action, (dialog, which) -> {
                    prefsManager.resetSetup();
                    Intent intent = new Intent(requireContext(), OnboardingActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    if (getActivity() != null) {
                        getActivity().finish();
                    }
                })
                .show();
    }

    private void restartApp() {
        Intent intent = new Intent(requireContext(), MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        if (getActivity() != null) {
            getActivity().finish();
        }
    }

    private void showAboutDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.profile_about_title)
                .setMessage(getString(R.string.profile_about_message, BuildConfig.VERSION_NAME))
                .setPositiveButton(R.string.profile_ok, null)
                .show();
    }

    private String formatSelectedGenres(Context ctx, Set<Integer> genreIds) {
        if (genreIds == null || genreIds.isEmpty()) {
            return ctx.getString(R.string.profile_not_set);
        }
        List<String> names = new ArrayList<>();
        for (GenreOption option : PreferenceOptionsProvider.getGenres()) {
            if (genreIds.contains(option.getMovieGenreId())) {
                names.add(PreferenceOptionsProvider.getLocalizedGenreName(
                        ctx, option.getMovieGenreId(), option.getName()));
            }
        }
        if (names.isEmpty()) {
            return ctx.getString(R.string.profile_not_set);
        }
        return String.join(", ", names);
    }

    private String formatLanguagesAndRegion(Context ctx, Set<String> languageCodes, String countryCode) {
        String countryName = "";
        if (countryCode != null && !countryCode.isEmpty()) {
            for (CountryOption country : PreferenceOptionsProvider.getCountries()) {
                if (country.getIsoCode().equals(countryCode)) {
                    countryName = country.getDisplayName();
                    break;
                }
            }
        }

        List<String> langNames = new ArrayList<>();
        if (languageCodes != null && !languageCodes.isEmpty()) {
            for (LanguageOption lang : PreferenceOptionsProvider.getLanguages()) {
                if (languageCodes.contains(lang.getCode())) {
                    langNames.add(lang.getEnglishName());
                }
            }
        }

        String langsText = String.join(", ", langNames);
        if (!countryName.isEmpty() && !langsText.isEmpty()) {
            return countryName + " • " + langsText;
        }
        if (!countryName.isEmpty()) {
            return countryName;
        }
        if (!langsText.isEmpty()) {
            return langsText;
        }
        return ctx.getString(R.string.profile_not_set);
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

    private long getDirectorySize(@Nullable File dir) {
        if (dir == null || !dir.exists()) {
            return 0L;
        }
        long size = 0L;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    size += getDirectorySize(file);
                } else {
                    size += file.length();
                }
            }
        }
        return size;
    }

    private void deleteDirectoryContents(@Nullable File dir) {
        if (dir == null || !dir.exists()) {
            return;
        }
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    deleteDirectoryContents(file);
                }
                file.delete();
            }
        }
    }

    private String formatMegabytes(long bytes) {
        double mb = bytes / (1024.0 * 1024.0);
        return String.format(Locale.US, "%.1f MB", mb);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        cacheExecutor.shutdownNow();
    }
}
