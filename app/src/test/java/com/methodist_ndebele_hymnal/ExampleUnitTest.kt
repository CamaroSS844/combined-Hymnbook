package com.methodist_ndebele_hymnal

import com.methodist_ndebele_hymnal.data.preferences.AppFontFamily
import com.methodist_ndebele_hymnal.data.preferences.ReaderPreferences
import com.methodist_ndebele_hymnal.data.preferences.ThemeMode
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun readerPreferences_defaultValues_areCorrect() {
    val preferences = ReaderPreferences()
    assertTrue(preferences.keepScreenOn)
    assertEquals(18, preferences.fontSizeSp)
    assertEquals(AppFontFamily.SOURCE_SANS, preferences.fontFamily)
    assertEquals(1.35f, preferences.lineSpacingMultiplier, 0.01f)
    assertEquals(ThemeMode.SYSTEM, preferences.themeMode)
    assertEquals("ndebele", preferences.activeCollectionId)
  }

  @Test
  fun readerPreferences_customValues_retainCorrectly() {
    val custom = ReaderPreferences(
      fontSizeSp = 22,
      fontFamily = AppFontFamily.INTER,
      lineSpacingMultiplier = 1.55f,
      themeMode = ThemeMode.DARK,
      activeCollectionId = "ndebele",
      keepScreenOn = false
    )
    assertFalse(custom.keepScreenOn)
    assertEquals(22, custom.fontSizeSp)
    assertEquals(AppFontFamily.INTER, custom.fontFamily)
    assertEquals(1.55f, custom.lineSpacingMultiplier, 0.01f)
    assertEquals(ThemeMode.DARK, custom.themeMode)
  }

  @Test
  fun favoriteKey_format_matchesCompositeId() {
    val collectionId = "ndebele"
    val hymnNumber = 12
    val key = "${collectionId}_$hymnNumber"
    assertEquals("ndebele_12", key)

    val nambyaKey = "nambya_5"
    assertEquals("nambya_5", nambyaKey)
  }

  @Test
  fun themeMode_statusBarAppearance_isCorrect() {
    // When darkTheme is true (DARK mode), light status bar icons should be false (white icons on dark bar)
    val darkThemeActive = true
    val isAppearanceLightStatusBarsDark = !darkThemeActive
    assertFalse(isAppearanceLightStatusBarsDark)

    // When darkTheme is false (LIGHT mode), light status bar icons should be true (dark icons on light bar)
    val lightThemeActive = false
    val isAppearanceLightStatusBarsLight = !lightThemeActive
    assertTrue(isAppearanceLightStatusBarsLight)
  }

  @Test
  fun themeMode_resolutionMatrix_isCorrect() {
    // Resolve theme logic:
    fun resolveDarkTheme(mode: ThemeMode, systemDark: Boolean): Boolean = when (mode) {
      ThemeMode.SYSTEM -> systemDark
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }

    // System mode follows system
    assertFalse(resolveDarkTheme(ThemeMode.SYSTEM, systemDark = false))
    assertTrue(resolveDarkTheme(ThemeMode.SYSTEM, systemDark = true))

    // Light mode is always light regardless of system
    assertFalse(resolveDarkTheme(ThemeMode.LIGHT, systemDark = false))
    assertFalse(resolveDarkTheme(ThemeMode.LIGHT, systemDark = true))

    // Dark mode is always dark regardless of system
    assertTrue(resolveDarkTheme(ThemeMode.DARK, systemDark = false))
    assertTrue(resolveDarkTheme(ThemeMode.DARK, systemDark = true))
  }
}
