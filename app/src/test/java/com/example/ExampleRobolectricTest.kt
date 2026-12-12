package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.browser.AppThemeMode
import com.example.browser.SearchEngine
import com.example.data.BrowserPreferences
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("AGEN Browser", appName)
  }

  @Test
  fun `first launch uses dark theme and Brave Search`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.getSharedPreferences("feather_browser_preferences", Context.MODE_PRIVATE)
      .edit()
      .clear()
      .commit()

    val preferences = BrowserPreferences(context)

    assertEquals(AppThemeMode.DARK, preferences.getThemeMode())
    assertEquals(SearchEngine.BRAVE, preferences.getSearchEngine())
  }

  @Test
  fun `goHome navigates to blank page`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = com.example.browser.BrowserViewModel(application)

    viewModel.navigateTo("https://example.com")
    assertEquals("https://example.com", viewModel.activeTabState.value?.url)

    viewModel.goHome()
    assertEquals("", viewModel.activeTabState.value?.url)
  }
}
