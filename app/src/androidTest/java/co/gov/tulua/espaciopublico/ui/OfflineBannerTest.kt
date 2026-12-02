package co.gov.tulua.espaciopublico.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import co.gov.tulua.espaciopublico.core.designsystem.TuluaTheme
import co.gov.tulua.espaciopublico.core.designsystem.components.OfflineBannerContent
import org.junit.Rule
import org.junit.Test

class OfflineBannerTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun offlineBanner_showsWhenOffline() {
        composeTestRule.setContent {
            TuluaTheme {
                OfflineBannerContent(isOffline = true)
            }
        }

        composeTestRule.onNodeWithText("Sin conexion", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun offlineBanner_hiddenWhenOnline() {
        composeTestRule.setContent {
            TuluaTheme {
                OfflineBannerContent(isOffline = false)
            }
        }

        composeTestRule.onNodeWithText("Sin conexion", substring = true)
            .assertDoesNotExist()
    }
}
