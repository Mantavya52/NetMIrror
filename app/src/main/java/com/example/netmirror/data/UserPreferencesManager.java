package com.example.netmirror.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Persists user onboarding preferences locally using SharedPreferences.
 */
public class UserPreferencesManager {
    private static final String PREFS_NAME = "nmirror_user_prefs";
    private static final String KEY_ONBOARDING_COMPLETED = "onboarding_completed";
    private static final String KEY_LANGUAGES = "selected_languages";
    private static final String KEY_COUNTRY = "selected_country";
    private static final String KEY_GENRES = "selected_genres";
    private static final String KEY_THEME_MODE = "theme_mode";
    private static final String KEY_APP_LANGUAGE = "app_language";
    private static final String KEY_GENDER = "user_gender";
    private static final String KEY_WATCH_PREFERENCE = "watch_preference";

    private final SharedPreferences prefs;

    public UserPreferencesManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void savePreferences(Set<String> languages, String countryCode, Set<Integer> movieGenreIds) {
        Set<String> genreStrings = new HashSet<>();
        if (movieGenreIds != null) {
            for (Integer id : movieGenreIds) {
                genreStrings.add(String.valueOf(id));
            }
        }
        prefs.edit()
                .putStringSet(KEY_LANGUAGES, languages != null ? new HashSet<>(languages) : new HashSet<>())
                .putString(KEY_COUNTRY, countryCode != null ? countryCode : "")
                .putStringSet(KEY_GENRES, genreStrings)
                .putBoolean(KEY_ONBOARDING_COMPLETED, true)
                .apply();
    }

    public boolean isOnboardingCompleted() {
        return prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false);
    }

    public Set<String> getSelectedLanguages() {
        Set<String> stored = prefs.getStringSet(KEY_LANGUAGES, Collections.emptySet());
        return stored != null ? new HashSet<>(stored) : new HashSet<>();
    }

    public String getSelectedCountry() {
        return prefs.getString(KEY_COUNTRY, "");
    }

    public Set<Integer> getSelectedGenres() {
        Set<String> stored = prefs.getStringSet(KEY_GENRES, Collections.emptySet());
        Set<Integer> result = new HashSet<>();
        if (stored != null) {
            for (String s : stored) {
                try {
                    result.add(Integer.parseInt(s));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return result;
    }
    public void setThemeMode(int nightMode) {
        prefs.edit().putInt(KEY_THEME_MODE, nightMode).apply();
    }

    public int getThemeMode() {
        return prefs.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    public void setAppLanguage(String languageCode) {
        prefs.edit().putString(KEY_APP_LANGUAGE, languageCode != null ? languageCode : "").apply();
    }

    public String getAppLanguage() {
        return prefs.getString(KEY_APP_LANGUAGE, "");
    }

    public void setSelectedGender(String gender) {
        prefs.edit().putString(KEY_GENDER, gender != null ? gender : "").apply();
    }

    public String getSelectedGender() {
        return prefs.getString(KEY_GENDER, "");
    }

    public void setWatchPreference(String watchPreference) {
        prefs.edit().putString(KEY_WATCH_PREFERENCE, watchPreference != null ? watchPreference : "").apply();
    }

    public String getWatchPreference() {
        return prefs.getString(KEY_WATCH_PREFERENCE, "");
    }

    public void saveOnboardingSelections(String appLanguage, String gender, String watchPreference,
                                         Set<String> watchLanguages, Set<Integer> movieGenreIds) {
        SharedPreferences.Editor editor = prefs.edit();
        if (appLanguage != null && !appLanguage.isEmpty()) {
            editor.putString(KEY_APP_LANGUAGE, appLanguage);
        }
        if (gender != null && !gender.isEmpty()) {
            editor.putString(KEY_GENDER, gender);
        }
        if (watchPreference != null && !watchPreference.isEmpty()) {
            editor.putString(KEY_WATCH_PREFERENCE, watchPreference);
        }
        if (watchLanguages != null && !watchLanguages.isEmpty()) {
            editor.putStringSet(KEY_LANGUAGES, new HashSet<>(watchLanguages));
        }
        if (movieGenreIds != null && !movieGenreIds.isEmpty()) {
            Set<String> genreStrings = new HashSet<>();
            for (Integer id : movieGenreIds) {
                genreStrings.add(String.valueOf(id));
            }
            editor.putStringSet(KEY_GENRES, genreStrings);
        }
        editor.putBoolean(KEY_ONBOARDING_COMPLETED, true);
        editor.apply();
    }
}
