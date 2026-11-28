package com.example.netmirror.ui.onboarding;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.netmirror.data.UserPreferencesManager;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Shared ViewModel holding selections across the 10-screen onboarding flow
 * as well as the 3-step preference edit mode.
 */
public class OnboardingViewModel extends ViewModel {
    private static final int DEFAULT_GENRE_ACTION_ID = 28;
    private static final int DEFAULT_GENRE_THRILLER_ID = 53;

    // 10-screen onboarding state
    private final MutableLiveData<String> selectedAppLanguage = new MutableLiveData<>("");
    private final MutableLiveData<String> selectedGender = new MutableLiveData<>(OnboardingGenderFragment.GENDER_FEMALE);
    private final MutableLiveData<String> selectedBirthDate = new MutableLiveData<>("2006-10-03");
    private final MutableLiveData<Boolean> birthDateValid = new MutableLiveData<>(true);
    private final MutableLiveData<String> selectedAgeRange = new MutableLiveData<>("18-24");
    private final MutableLiveData<String> selectedWatchPreference =
            new MutableLiveData<>(OnboardingWatchMostFragment.WATCH_MOVIES);
    private final MutableLiveData<String> selectedCategory = new MutableLiveData<>("all_videos");
    private final MutableLiveData<String> selectedSearchEngine = new MutableLiveData<>("brave");
    private int currentOnboardingStep = 0;

    // Shared genres & edit mode state
    private final MutableLiveData<Set<String>> selectedLanguages = new MutableLiveData<>(new HashSet<>());
    private final MutableLiveData<String> selectedCountry = new MutableLiveData<>("");
    private final MutableLiveData<Set<Integer>> selectedGenres = new MutableLiveData<>(
            new HashSet<>(Arrays.asList(DEFAULT_GENRE_ACTION_ID, DEFAULT_GENRE_THRILLER_ID)));

    public void loadExistingPreferences(UserPreferencesManager prefsManager) {
        selectedLanguages.setValue(prefsManager.getSelectedLanguages());
        selectedCountry.setValue(prefsManager.getSelectedCountry());
        selectedGenres.setValue(prefsManager.getSelectedGenres());
    }

    public void loadSavedOnboardingSelections(UserPreferencesManager prefsManager) {
        String lang = prefsManager.getAppLanguage();
        if (lang != null && !lang.isEmpty()) {
            selectedAppLanguage.setValue(lang);
        }
        String gender = prefsManager.getSelectedGender();
        if (gender != null && !gender.isEmpty()) {
            selectedGender.setValue(gender);
        } else {
            selectedGender.setValue(OnboardingGenderFragment.GENDER_FEMALE);
        }
        String birthDate = prefsManager.getBirthDate();
        if (birthDate != null && !birthDate.isEmpty()) {
            selectedBirthDate.setValue(birthDate);
        }
        String ageRange = prefsManager.getAgeRange();
        if (ageRange != null && !ageRange.isEmpty()) {
            selectedAgeRange.setValue(ageRange);
        }
        String watchPref = prefsManager.getWatchPreference();
        if (watchPref != null && !watchPref.isEmpty()) {
            selectedWatchPreference.setValue(watchPref);
        } else {
            selectedWatchPreference.setValue(OnboardingWatchMostFragment.WATCH_MOVIES);
        }
        String category = prefsManager.getSelectedCategory();
        if (category != null && !category.isEmpty()) {
            selectedCategory.setValue(category);
        }
        String searchEngine = prefsManager.getPreferredSearchEngine();
        if (searchEngine != null && !searchEngine.isEmpty()) {
            selectedSearchEngine.setValue(searchEngine);
        }
        Set<Integer> genres = prefsManager.getSelectedGenres();
        if (genres != null && !genres.isEmpty()) {
            selectedGenres.setValue(genres);
        } else {
            selectedGenres.setValue(new HashSet<>(
                    Arrays.asList(DEFAULT_GENRE_ACTION_ID, DEFAULT_GENRE_THRILLER_ID)));
        }
    }

    public LiveData<String> getSelectedAppLanguage() {
        return selectedAppLanguage;
    }

    public LiveData<String> getSelectedGender() {
        return selectedGender;
    }

    public LiveData<String> getSelectedBirthDate() {
        return selectedBirthDate;
    }

    public LiveData<Boolean> isBirthDateValid() {
        return birthDateValid;
    }

    public LiveData<String> getSelectedAgeRange() {
        return selectedAgeRange;
    }

    public LiveData<String> getSelectedWatchPreference() {
        return selectedWatchPreference;
    }

    public LiveData<String> getSelectedCategory() {
        return selectedCategory;
    }

    public LiveData<String> getSelectedSearchEngine() {
        return selectedSearchEngine;
    }

    public void selectAppLanguage(String languageCode) {
        selectedAppLanguage.setValue(languageCode);
    }

    public void selectGender(String genderKey) {
        selectedGender.setValue(genderKey);
    }

    public void setBirthDate(String isoDate, boolean validAge) {
        selectedBirthDate.setValue(isoDate);
        birthDateValid.setValue(validAge);
    }

    public void selectAgeRange(String ageRange) {
        selectedAgeRange.setValue(ageRange);
    }

    public void selectWatchPreference(String preferenceKey) {
        selectedWatchPreference.setValue(preferenceKey);
    }

    public void selectCategory(String categoryKey) {
        selectedCategory.setValue(categoryKey);
    }

    public void selectSearchEngine(String engineKey) {
        selectedSearchEngine.setValue(engineKey);
    }

    public int getCurrentOnboardingStep() {
        return currentOnboardingStep;
    }

    public void setCurrentOnboardingStep(int step) {
        this.currentOnboardingStep = step;
    }

    public void saveNewOnboarding(UserPreferencesManager prefsManager) {
        prefsManager.saveOnboardingSelections(
                selectedAppLanguage.getValue(),
                selectedGender.getValue(),
                selectedBirthDate.getValue(),
                selectedAgeRange.getValue(),
                selectedWatchPreference.getValue(),
                selectedCategory.getValue(),
                selectedSearchEngine.getValue(),
                selectedGenres.getValue()
        );
    }

    public LiveData<Set<String>> getSelectedLanguages() {
        return selectedLanguages;
    }

    public LiveData<String> getSelectedCountry() {
        return selectedCountry;
    }

    public LiveData<Set<Integer>> getSelectedGenres() {
        return selectedGenres;
    }

    public void toggleLanguage(String code) {
        Set<String> current = new HashSet<>(selectedLanguages.getValue() != null
                ? selectedLanguages.getValue() : new HashSet<>());
        if (current.contains(code)) {
            current.remove(code);
        } else {
            current.add(code);
        }
        selectedLanguages.setValue(current);
    }

    public void selectCountry(String isoCode) {
        selectedCountry.setValue(isoCode);
    }

    public void toggleGenre(int movieGenreId) {
        Set<Integer> current = new HashSet<>(selectedGenres.getValue() != null
                ? selectedGenres.getValue() : new HashSet<>());
        if (current.contains(movieGenreId)) {
            current.remove(movieGenreId);
        } else {
            current.add(movieGenreId);
        }
        selectedGenres.setValue(current);
    }

    public boolean isStepValid(int stepIndex) {
        switch (stepIndex) {
            case 0:
                Set<String> langs = selectedLanguages.getValue();
                return langs != null && langs.size() >= 2;
            case 1:
                String country = selectedCountry.getValue();
                return country != null && !country.isEmpty();
            case 2:
                Set<Integer> genres = selectedGenres.getValue();
                return genres != null && genres.size() >= 2;
            default:
                return false;
        }
    }

    public void saveToPreferences(UserPreferencesManager prefsManager) {
        prefsManager.savePreferences(
                selectedLanguages.getValue(),
                selectedCountry.getValue(),
                selectedGenres.getValue()
        );
    }
}
