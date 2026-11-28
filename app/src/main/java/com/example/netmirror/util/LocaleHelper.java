package com.example.netmirror.util;

import android.content.Context;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.example.netmirror.data.UserPreferencesManager;

/**
 * Applies and resolves the user's selected application UI language using AppCompat locales.
 */
public final class LocaleHelper {

    private LocaleHelper() {
    }

    public static void applySavedLanguage(Context context) {
        UserPreferencesManager prefs = new UserPreferencesManager(context);
        String savedCode = prefs.getAppLanguage();
        if (savedCode != null && !savedCode.isEmpty()) {
            applyLanguage(savedCode);
        }
    }

    public static void applyLanguage(String languageCode) {
        if (languageCode == null || languageCode.trim().isEmpty()) {
            return;
        }
        LocaleListCompat targetLocales = LocaleListCompat.forLanguageTags(languageCode.trim());
        LocaleListCompat currentLocales = AppCompatDelegate.getApplicationLocales();
        if (!targetLocales.toLanguageTags().equals(currentLocales.toLanguageTags())) {
            AppCompatDelegate.setApplicationLocales(targetLocales);
        }
    }
}
