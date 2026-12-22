package com.novavpn.core.localization

import android.content.res.Configuration
import android.view.ContextThemeWrapper
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale

/**
 * Applies an in-app language without recreating the activity.
 *
 * The context is a [ContextThemeWrapper] around the original Activity context
 * with an overridden configuration. This keeps the Activity reachable for
 * `hiltViewModel()` while switching Compose string resources and RTL layout.
 *
 * An empty [languageTag] keeps the system language.
 */
@Composable
fun ProvideAppLocale(
    languageTag: String,
    content: @Composable () -> Unit,
) {
    if (languageTag.isBlank()) {
        content()
        return
    }

    val context = LocalContext.current
    val baseConfiguration = LocalConfiguration.current
    val locale = remember(languageTag) { Locale.forLanguageTag(languageTag) }

    val configuration = remember(languageTag, baseConfiguration) {
        Configuration(baseConfiguration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    }

    val localizedContext = remember(configuration, context) {
        ContextThemeWrapper(context, 0).apply {
            applyOverrideConfiguration(configuration)
        }
    }

    val layoutDirection = remember(configuration) {
        if (configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL) {
            LayoutDirection.Rtl
        } else {
            LayoutDirection.Ltr
        }
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalLayoutDirection provides layoutDirection,
        content = content,
    )
}
