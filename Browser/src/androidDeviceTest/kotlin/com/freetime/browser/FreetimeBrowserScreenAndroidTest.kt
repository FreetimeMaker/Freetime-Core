package com.freetime.browser

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FreetimeBrowserScreenAndroidTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun invalidUrlShowsHeaderErrorAndRetryWithoutNavigation() {
        compose.setContent {
            MaterialTheme {
                FreetimeBrowserScreen(
                    initialUrl = "not a valid URL",
                    title = HEADER,
                )
            }
        }

        assertBlockedScreen()
        compose.onNodeWithText("Retry").performClick()
        assertBlockedScreen()
    }

    @Test
    fun hostBlockedUrlRemainsBlockedAfterRetry() {
        // This syntactically valid URL must never reach loadUrl: its host is
        // not allowed.
        compose.setContent {
            MaterialTheme {
                FreetimeBrowserScreen(
                    initialUrl = "https://blocked.invalid/",
                    options =
                        BrowserOptions(
                            mode = BrowserMode.IN_APP,
                            allowedHosts = setOf("allowed.invalid"),
                        ),
                    title = HEADER,
                )
            }
        }

        assertBlockedScreen()
        compose.onNodeWithText("Retry").performClick()
        assertBlockedScreen()
    }

    @Test
    fun closeRemovesScreenAndHostCanReopenItRepeatedly() {
        compose.setContent {
            MaterialTheme {
                var open by remember { mutableStateOf(true) }
                var closeCount by remember { mutableStateOf(0) }
                if (open) {
                    FreetimeBrowserScreen(
                        initialUrl = "https://blocked.invalid/",
                        options =
                            BrowserOptions(
                                mode = BrowserMode.IN_APP,
                                allowedHosts = setOf("allowed.invalid"),
                            ),
                        title = HEADER,
                        onClose = {
                            closeCount++
                            open = false
                        },
                    )
                } else {
                    TextButton(onClick = { open = true }) {
                        Text("Reopen browser ($closeCount)")
                    }
                }
            }
        }

        repeat(2) { attempt ->
            assertBlockedScreen()
            compose.onNodeWithText("Retry").performClick()
            assertBlockedScreen()
            compose.onNodeWithText("Close").performClick()
            compose.onNodeWithText(HEADER).assertDoesNotExist()
            compose.onNodeWithText(BLOCKED_ERROR).assertDoesNotExist()
            compose.onNodeWithText("Retry").assertDoesNotExist()
            compose
                .onNodeWithText("Reopen browser (${attempt + 1})")
                .assertIsDisplayed()
                .performClick()
        }
        assertBlockedScreen()
    }

    private fun assertBlockedScreen() {
        compose.onNodeWithText(HEADER).assertIsDisplayed()
        compose.onNodeWithText(BLOCKED_ERROR).assertIsDisplayed()
        compose.onNodeWithText("Retry").assertIsDisplayed().assertIsEnabled()
        compose.onNodeWithText("Close").assertIsDisplayed().assertIsEnabled()
        compose.onNodeWithText("Back").assertDoesNotExist()
        compose.onNodeWithText("Open in browser").assertIsNotEnabled()
    }

    private companion object {
        const val HEADER = "Browser test header"
        const val BLOCKED_ERROR = "This URL is not allowed by BrowserOptions."
    }
}
