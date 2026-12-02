package co.gov.tulua.espaciopublico.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import co.gov.tulua.espaciopublico.core.designsystem.TuluaTheme
import co.gov.tulua.espaciopublico.core.designsystem.components.StatusBadge
import co.gov.tulua.espaciopublico.core.designsystem.components.StatusType
import org.junit.Rule
import org.junit.Test

class RequestDetailScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun statusBadge_displaysCorrectLabel() {
        composeTestRule.setContent {
            TuluaTheme {
                StatusBadge(
                    status = StatusType.WARNING,
                    label = "Pendiente",
                )
            }
        }

        composeTestRule.onNodeWithText("Pendiente").assertIsDisplayed()
    }

    @Test
    fun statusBadge_allTypes() {
        composeTestRule.setContent {
            TuluaTheme {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    StatusBadge(status = StatusType.ACTIVE, label = "Aprobada")
                    StatusBadge(status = StatusType.WARNING, label = "Pendiente")
                    StatusBadge(status = StatusType.INACTIVE, label = "Rechazada")
                    StatusBadge(status = StatusType.DANGER, label = "Vencida")
                }
            }
        }

        composeTestRule.onNodeWithText("Aprobada").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pendiente").assertIsDisplayed()
        composeTestRule.onNodeWithText("Rechazada").assertIsDisplayed()
        composeTestRule.onNodeWithText("Vencida").assertIsDisplayed()
    }
}
