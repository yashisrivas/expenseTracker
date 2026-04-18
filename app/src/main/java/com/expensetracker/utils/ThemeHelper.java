package com.expensetracker.utils;

import android.content.Context;
import androidx.appcompat.app.AppCompatDelegate;
import com.expensetracker.auth.SessionManager;

public class ThemeHelper {
    public static void applyTheme(Context context) {
        SessionManager session = new SessionManager(context);
        if (session.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
}
