package com.blumen.app

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

/**
 * The app's languages. Each entry is shown in its own language, so anyone can find theirs.
 * BCMS is one shared text offered under all four names; it is served for each tag.
 */
enum class AppLanguage(val tag: String?, val nativeName: String) {
    System(null, ""),
    English("en", "English"),
    Albanian("sq", "Shqip"),
    Macedonian("mk", "Македонски"),
    Bosnian("bs", "Bosanski"),
    Croatian("hr", "Hrvatski"),
    Montenegrin("cnr", "Crnogorski"),
    Serbian("sr-Latn", "Srpski"),
}

object Language {
    private const val FILE = "blumen"
    private const val KEY = "language"

    /** The language she picked in the app, or System when she follows the phone. */
    fun current(ctx: Context): AppLanguage {
        val tag = if (Build.VERSION.SDK_INT >= 33) {
            ctx.getSystemService(LocaleManager::class.java)?.applicationLocales?.takeIf { !it.isEmpty }?.get(0)?.toLanguageTag()
        } else {
            ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null)
        }
        return AppLanguage.entries.firstOrNull { it.tag != null && it.tag.equals(tag, ignoreCase = true) } ?: AppLanguage.System
    }

    /** Switches the app language and redraws the screen in it. */
    fun set(activity: Activity, language: AppLanguage) {
        if (Build.VERSION.SDK_INT >= 33) {
            // Android 13+: the system stores it, shows it in Settings › Apps › Language, and recreates the activity.
            activity.getSystemService(LocaleManager::class.java)?.applicationLocales =
                language.tag?.let { LocaleList.forLanguageTags(it) } ?: LocaleList.getEmptyLocaleList()
        } else {
            activity.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(KEY, language.tag).apply()
            activity.recreate()
        }
    }

    /** Below Android 13, wraps an activity's context in the picked language (call from attachBaseContext). */
    fun wrap(base: Context): Context {
        if (Build.VERSION.SDK_INT >= 33) return base
        val tag = base.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null) ?: return base
        val config = Configuration(base.resources.configuration)
        config.setLocales(LocaleList(Locale.forLanguageTag(tag)))
        return base.createConfigurationContext(config)
    }
}
