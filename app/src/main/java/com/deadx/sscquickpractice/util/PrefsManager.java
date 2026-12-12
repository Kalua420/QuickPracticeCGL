package com.deadx.sscquickpractice.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public final class PrefsManager {

    private static final String PREFS = "ssc_quick_practice_prefs";
    private static final String KEY_SEEDED = "data_seeded_v2";
    private static final String KEY_NIGHT_MODE = "night_mode";
    private static final String KEY_RAPID_FIRE_SECONDS = "rapid_fire_seconds";
    private static final String KEY_ANALOGY_COMPLETED = "analogy_completed_ids";
    private static final String KEY_COMPLETED_MODULES = "completed_modules";
    private static final String KEY_LAST_MODULE = "last_studied_module";
    private static final String KEY_LAST_CATEGORY_ID = "last_studied_category_id";
    private static final String KEY_LAST_TITLE = "last_studied_title";

    private PrefsManager() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean isSeeded(Context context) {
        return prefs(context).getBoolean(KEY_SEEDED, false);
    }

    public static void setSeeded(Context context, boolean seeded) {
        prefs(context).edit().putBoolean(KEY_SEEDED, seeded).apply();
    }

    public static int getNightMode(Context context) {
        return prefs(context).getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    public static void setNightMode(Context context, int mode) {
        prefs(context).edit().putInt(KEY_NIGHT_MODE, mode).apply();
    }

    public static int getRapidFireSeconds(Context context) {
        return prefs(context).getInt(KEY_RAPID_FIRE_SECONDS, 60);
    }

    public static void setRapidFireSeconds(Context context, int seconds) {
        prefs(context).edit().putInt(KEY_RAPID_FIRE_SECONDS, seconds).apply();
    }

    public static java.util.Set<String> getCompletedAnalogyIds(Context context) {
        java.util.Set<String> stored = prefs(context).getStringSet(KEY_ANALOGY_COMPLETED, null);
        return stored == null ? new java.util.HashSet<>() : new java.util.HashSet<>(stored);
    }

    public static boolean isAnalogyCategoryCompleted(Context context, String categoryId) {
        if (categoryId == null) {
            return false;
        }
        return getCompletedAnalogyIds(context).contains(categoryId);
    }

    public static void setAnalogyCategoryCompleted(Context context, String categoryId, boolean completed) {
        if (categoryId == null) {
            return;
        }
        java.util.Set<String> updated = getCompletedAnalogyIds(context);
        if (completed) {
            updated.add(categoryId);
        } else {
            updated.remove(categoryId);
        }
        prefs(context).edit().putStringSet(KEY_ANALOGY_COMPLETED, updated).apply();
    }

    public static int getCompletedAnalogyCount(Context context) {
        return getCompletedAnalogyIds(context).size();
    }

    public static void clearAnalogyProgress(Context context) {
        prefs(context).edit().remove(KEY_ANALOGY_COMPLETED).apply();
    }

    public static java.util.Set<String> getCompletedModules(Context context) {
        java.util.Set<String> stored = prefs(context).getStringSet(KEY_COMPLETED_MODULES, null);
        return stored == null ? new java.util.HashSet<>() : new java.util.HashSet<>(stored);
    }

    public static boolean isModuleCompleted(Context context, String module) {
        if (module == null) {
            return false;
        }
        return getCompletedModules(context).contains(module);
    }

    public static void setModuleCompleted(Context context, String module, boolean completed) {
        if (module == null) {
            return;
        }
        java.util.Set<String> updated = getCompletedModules(context);
        if (completed) {
            updated.add(module);
        } else {
            updated.remove(module);
        }
        prefs(context).edit().putStringSet(KEY_COMPLETED_MODULES, updated).apply();
    }

    public static void saveLastStudied(Context context, String module, String categoryId, String title) {
        prefs(context).edit()
                .putString(KEY_LAST_MODULE, module)
                .putString(KEY_LAST_CATEGORY_ID, categoryId == null ? "" : categoryId)
                .putString(KEY_LAST_TITLE, title == null ? "" : title)
                .apply();
    }

    public static String getLastStudiedModule(Context context) {
        return prefs(context).getString(KEY_LAST_MODULE, "");
    }

    public static String getLastStudiedCategoryId(Context context) {
        return prefs(context).getString(KEY_LAST_CATEGORY_ID, "");
    }

    public static String getLastStudiedTitle(Context context) {
        return prefs(context).getString(KEY_LAST_TITLE, "");
    }

    public static void clearAllStudyProgress(Context context) {
        prefs(context).edit()
                .remove(KEY_ANALOGY_COMPLETED)
                .remove(KEY_COMPLETED_MODULES)
                .remove(KEY_LAST_MODULE)
                .remove(KEY_LAST_CATEGORY_ID)
                .remove(KEY_LAST_TITLE)
                .apply();
    }
}
