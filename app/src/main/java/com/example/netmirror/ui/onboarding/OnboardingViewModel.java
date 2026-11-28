package com.example.netmirror.ui.onboarding;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.netmirror.data.UserPreferencesManager;

import java.util.HashSet;
import java.util.Set;

/**
 * Shared ViewModel holding selections across the 10-screen onboarding flow
 * as well as the 3-step preference edit mode.
 */
public class OnboardingViewModel extends ViewModel {
    // 10-screen onboarding state
    private final MutableLiveData<String> selectedAppLanguage = new MutableLiveData<>("");
    private final MutableLiveData<String> selectedGender = new MutableLiveData<>("");
    private final MutableLiveData<String> selectedWatchPreference = new MutableLiveData<>("");
    private int currentOnboardingStep = 0;

    // 3-step edit mode state (Profile -> Edit Preferences)
    private final MutableLiveData<Set<String>> selectedLanguages = new MutableLiveData<>(new HashSet<>());
    private final MutableLiveData<String> selectedCountry = new MutableLiveData<>("");
    private final MutableLiveData<Set<Integer>> selectedGenres = new MutableLiveData<>(new HashSet<>());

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
        }
        String watchPref = prefsManager.getWatchPreference();
        if (watchPref != null && !watchPref.isEmpty()) {
            selectedWatchPreference.setValue(watchPref);
        }
        Set<String> watchLangs = prefsManager.getSelectedLanguages();
        if (watchLangs != null && !watchLangs.isEmpty()) {
            selectedLanguages.setValue(watchLangs);
        }
        Set<Integer> genres = prefsManager.getSelectedGenres();
        if (genres != null && !genres.isEmpty()) {
            selectedGenres.setValue(genres);
        }
    }

    public LiveData<String> getSelectedAppLanguage() {
        return selectedAppLanguage;
    }

    public LiveData<String> getSelectedGender() {
        return selectedGender;
    }

    public LiveData<String> getSelectedWatchPreference() {
        return selectedWatchPreference;
    }

    public void selectAppLanguage(String languageCode) {
        selectedAppLanguage.setValue(languageCode);
    }

    public void selectGender(String genderKey) {
        selectedGender.setValue(genderKey);
    }

    public void selectWatchPreference(String preferenceKey) {
        selectedWatchPreference.setValue(preferenceKey);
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
                selectedWatchPreference.getValue(),
                selectedLanguages.getValue(),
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
