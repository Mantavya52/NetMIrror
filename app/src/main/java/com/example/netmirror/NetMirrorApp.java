package com.example.netmirror;

import android.app.Application;

import com.example.netmirror.util.LocaleHelper;
import com.example.netmirror.util.ThemeHelper;

/**
 * Initializes saved theme mode and application UI locale before any Activity starts.
 */
public class NetMirrorApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        ThemeHelper.applyNightMode(this);
        LocaleHelper.applySavedLanguage(this);
    }
}
