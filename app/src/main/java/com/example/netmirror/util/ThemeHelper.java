package com.example.netmirror.util;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.util.TypedValue;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.netmirror.R;
import com.example.netmirror.data.UserPreferencesManager;

/**
 * Resolves and applies NetMirror's supported themes (System, Light, Dark, Neon Green, Neon Blue).
 */
public final class ThemeHelper {

    public static final String THEME_SYSTEM = "system";
    public static final String THEME_LIGHT = "light";
    public static final String THEME_DARK = "dark";
    public static final String THEME_NEON_GREEN = "neon_green";
    public static final String THEME_NEON_BLUE = "neon_blue";

    private ThemeHelper() {
    }

    public static String[] getThemeKeys() {
        return new String[]{
                THEME_SYSTEM,
                THEME_LIGHT,
                THEME_DARK,
                THEME_NEON_GREEN,
                THEME_NEON_BLUE
        };
    }

    public static void applyNightMode(Context context) {
        UserPreferencesManager prefs = new UserPreferencesManager(context);
        AppCompatDelegate.setDefaultNightMode(toNightMode(prefs.getAppTheme()));
    }

    public static void applyActivityTheme(Activity activity) {
        UserPreferencesManager prefs = new UserPreferencesManager(activity);
        String themeKey = prefs.getAppTheme();
        AppCompatDelegate.setDefaultNightMode(toNightMode(themeKey));
        if (THEME_NEON_GREEN.equals(themeKey)) {
            activity.setTheme(R.style.Theme_NetMirror_NeonGreen);
        } else if (THEME_NEON_BLUE.equals(themeKey)) {
            activity.setTheme(R.style.Theme_NetMirror_NeonBlue);
        } else {
            activity.setTheme(R.style.Theme_NetMirror);
        }
    }

    public static void selectTheme(Activity activity, String themeKey) {
        UserPreferencesManager prefs = new UserPreferencesManager(activity);
        prefs.setAppTheme(themeKey);
        int targetNightMode = toNightMode(themeKey);
        int currentNightMode = AppCompatDelegate.getDefaultNightMode();
        if (currentNightMode != targetNightMode) {
            AppCompatDelegate.setDefaultNightMode(targetNightMode);
        }
        activity.recreate();
    }

    public static boolean isDarkActive(Context context) {
        String themeKey = new UserPreferencesManager(context).getAppTheme();
        if (THEME_LIGHT.equals(themeKey)) {
            return false;
        }
        if (THEME_DARK.equals(themeKey) || THEME_NEON_GREEN.equals(themeKey) || THEME_NEON_BLUE.equals(themeKey)) {
            return true;
        }
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    public static String getThemeDisplayName(Context context, String themeKey) {
        if (themeKey == null) {
            return context.getString(R.string.theme_system);
        }
        switch (themeKey) {
            case THEME_LIGHT:
                return context.getString(R.string.theme_light);
            case THEME_DARK:
                return context.getString(R.string.theme_dark);
            case THEME_NEON_GREEN:
                return context.getString(R.string.theme_neon_green);
            case THEME_NEON_BLUE:
                return context.getString(R.string.theme_neon_blue);
            case THEME_SYSTEM:
            default:
                return context.getString(R.string.theme_system);
        }
    }

    public static int resolveColor(Context context, int attrResId) {
        TypedValue tv = new TypedValue();
        context.getTheme().resolveAttribute(attrResId, tv, true);
        return tv.data;
    }

    private static int toNightMode(String themeKey) {
        if (themeKey == null) {
            return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        }
        switch (themeKey) {
            case THEME_LIGHT:
                return AppCompatDelegate.MODE_NIGHT_NO;
            case THEME_DARK:
            case THEME_NEON_GREEN:
            case THEME_NEON_BLUE:
                return AppCompatDelegate.MODE_NIGHT_YES;
            case THEME_SYSTEM:
            default:
                return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        }
    }
}
