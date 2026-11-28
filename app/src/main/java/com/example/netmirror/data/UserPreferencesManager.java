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
    private static final String KEY_BIRTH_DATE = "user_birth_date";
    private static final String KEY_AGE_RANGE = "user_age_range";
    private static final String KEY_CATEGORY = "selected_category";
    private static final String KEY_SEARCH_ENGINE = "preferred_search_engine";
    private static final String KEY_APP_THEME = "app_theme";
    private static final String KEY_NOTIF_NEW_RELEASES = "notif_new_releases";
    private static final String KEY_NOTIF_TRENDING = "notif_trending_titles";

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

    public String getBirthDate() {
        return prefs.getString(KEY_BIRTH_DATE, "");
    }

    public String getAgeRange() {
        return prefs.getString(KEY_AGE_RANGE, "");
    }

    public String getSelectedCategory() {
        return prefs.getString(KEY_CATEGORY, "");
    }

    public String getPreferredSearchEngine() {
        return prefs.getString(KEY_SEARCH_ENGINE, "");
    }

    public void saveOnboardingSelections(String appLanguage, String gender, String birthDate,
                                         String ageRange, String watchPreference, String category,
                                         String searchEngine, Set<Integer> movieGenreIds) {
        SharedPreferences.Editor editor = prefs.edit();
        if (appLanguage != null && !appLanguage.isEmpty()) {
            editor.putString(KEY_APP_LANGUAGE, appLanguage);
        }
        if (gender != null && !gender.isEmpty()) {
            editor.putString(KEY_GENDER, gender);
        }
        if (birthDate != null && !birthDate.isEmpty()) {
            editor.putString(KEY_BIRTH_DATE, birthDate);
        }
        if (ageRange != null && !ageRange.isEmpty()) {
            editor.putString(KEY_AGE_RANGE, ageRange);
        }
        if (watchPreference != null && !watchPreference.isEmpty()) {
            editor.putString(KEY_WATCH_PREFERENCE, watchPreference);
        }
        if (category != null && !category.isEmpty()) {
            editor.putString(KEY_CATEGORY, category);
        }
        if (searchEngine != null && !searchEngine.isEmpty()) {
            editor.putString(KEY_SEARCH_ENGINE, searchEngine);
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

    public void setAppTheme(String themeKey) {
        String resolved = themeKey != null ? themeKey : "system";
        int nightMode;
        switch (resolved) {
            case "light":
                nightMode = AppCompatDelegate.MODE_NIGHT_NO;
                break;
            case "dark":
            case "neon_green":
            case "neon_blue":
                nightMode = AppCompatDelegate.MODE_NIGHT_YES;
                break;
            default:
                nightMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
                break;
        }
        prefs.edit()
                .putString(KEY_APP_THEME, resolved)
                .putInt(KEY_THEME_MODE, nightMode)
                .apply();
    }

    public String getAppTheme() {
        String stored = prefs.getString(KEY_APP_THEME, null);
        if (stored != null && !stored.isEmpty()) {
            return stored;
        }
        int legacyMode = getThemeMode();
        if (legacyMode == AppCompatDelegate.MODE_NIGHT_NO) {
            return "light";
        }
        if (legacyMode == AppCompatDelegate.MODE_NIGHT_YES) {
            return "dark";
        }
        return "system";
    }

    public void setNewReleasesNotifEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_NOTIF_NEW_RELEASES, enabled).apply();
    }

    public boolean isNewReleasesNotifEnabled() {
        return prefs.getBoolean(KEY_NOTIF_NEW_RELEASES, false);
    }

    public void setTrendingNotifEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_NOTIF_TRENDING, enabled).apply();
    }

    public boolean isTrendingNotifEnabled() {
        return prefs.getBoolean(KEY_NOTIF_TRENDING, false);
    }

    public void clearTasteProfile() {
        prefs.edit()
                .remove(KEY_GENRES)
                .remove(KEY_LANGUAGES)
                .remove(KEY_COUNTRY)
                .apply();
    }

    public void resetSetup() {
        prefs.edit()
                .putBoolean(KEY_ONBOARDING_COMPLETED, false)
                .remove(KEY_GENRES)
                .remove(KEY_LANGUAGES)
                .remove(KEY_COUNTRY)
                .remove(KEY_GENDER)
                .remove(KEY_WATCH_PREFERENCE)
                .apply();
    }
}
