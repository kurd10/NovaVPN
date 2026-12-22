package com.novavpn.core.localization

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.novavpn.core.designsystem.theme.NovaVpnTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppLocaleTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun arabic_providesRtlLayoutDirection() {
        var direction: LayoutDirection? = null
        composeRule.setContent {
            NovaVpnTheme {
                ProvideAppLocale(languageTag = "ar") {
                    direction = androidx.compose.ui.platform.LocalLayoutDirection.current
                }
            }
        }
        composeRule.waitForIdle()
        assertEquals(LayoutDirection.Rtl, direction)
    }

    @Test
    fun english_providesLtrLayoutDirection() {
        var direction: LayoutDirection? = null
        composeRule.setContent {
            NovaVpnTheme {
                ProvideAppLocale(languageTag = "en") {
                    direction = androidx.compose.ui.platform.LocalLayoutDirection.current
                }
            }
        }
        composeRule.waitForIdle()
        assertEquals(LayoutDirection.Ltr, direction)
    }

    @Test
    fun arabic_resolvesArabicStringResources() {
        var homeLabel: String? = null
        composeRule.setContent {
            NovaVpnTheme {
                ProvideAppLocale(languageTag = "ar") {
                    homeLabel = androidx.compose.ui.res.stringResource(com.novavpn.R.string.nav_home)
                }
            }
        }
        composeRule.waitForIdle()
        assertEquals("الرئيسية", homeLabel)
    }

    @Test
    fun systemDefault_providesLtrLayoutDirectionInEnglishEnvironment() {
        var direction: LayoutDirection? = null
        composeRule.setContent {
            NovaVpnTheme {
                ProvideAppLocale(languageTag = "") {
                    direction = androidx.compose.ui.platform.LocalLayoutDirection.current
                }
            }
        }
        composeRule.waitForIdle()
        assertEquals(LayoutDirection.Ltr, direction)
    }
}
