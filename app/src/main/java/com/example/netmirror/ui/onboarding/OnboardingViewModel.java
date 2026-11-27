package com.example.netmirror.ui.onboarding;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.netmirror.data.UserPreferencesManager;

import java.util.HashSet;
import java.util.Set;

/**
 * Shared ViewModel holding selections across the 3 onboarding steps.
 */
public class OnboardingViewModel extends ViewModel {
    private final MutableLiveData<Set<String>> selectedLanguages = new MutableLiveData<>(new HashSet<>());
    private final MutableLiveData<String> selectedCountry = new MutableLiveData<>("");
    private final MutableLiveData<Set<Integer>> selectedGenres = new MutableLiveData<>(new HashSet<>());

    public void loadExistingPreferences(UserPreferencesManager prefsManager) {
        selectedLanguages.setValue(prefsManager.getSelectedLanguages());
        selectedCountry.setValue(prefsManager.getSelectedCountry());
        selectedGenres.setValue(prefsManager.getSelectedGenres());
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
