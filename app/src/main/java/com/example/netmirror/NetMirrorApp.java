package com.example.netmirror;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.netmirror.data.UserPreferencesManager;
import com.example.netmirror.util.LocaleHelper;

/**
 * Initializes saved theme mode and application UI locale before any Activity starts.
 */
public class NetMirrorApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        UserPreferencesManager prefsManager = new UserPreferencesManager(this);
        AppCompatDelegate.setDefaultNightMode(prefsManager.getThemeMode());
        LocaleHelper.applySavedLanguage(this);
    }
}
