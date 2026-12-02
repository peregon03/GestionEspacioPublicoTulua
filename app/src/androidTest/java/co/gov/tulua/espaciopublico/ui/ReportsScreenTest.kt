package co.gov.tulua.espaciopublico.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import co.gov.tulua.espaciopublico.core.designsystem.TuluaTheme
import co.gov.tulua.espaciopublico.ui.reports.charts.BarChart
import co.gov.tulua.espaciopublico.ui.reports.charts.BarEntry
import co.gov.tulua.espaciopublico.ui.reports.charts.DonutChart
import co.gov.tulua.espaciopublico.ui.reports.charts.DonutSlice
import co.gov.tulua.espaciopublico.ui.reports.charts.LineChart
import co.gov.tulua.espaciopublico.ui.reports.charts.LineSeries
import org.junit.Rule
import org.junit.Test

class ReportsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun barChart_displaysTitle() {
        composeTestRule.setContent {
            TuluaTheme {
                BarChart(
                    title = "Modulos por sector",
                    entries = listOf(
                        BarEntry("S1", 45f, Color(0xFF2E7D32)),
                        BarEntry("S2", 32f, Color(0xFF1565C0)),
                    ),
                )
            }
        }

        composeTestRule.onNodeWithText("Modulos por sector").assertIsDisplayed()
    }

    @Test
    fun lineChart_displaysLegend() {
        composeTestRule.setContent {
            TuluaTheme {
                LineChart(
                    title = "Tendencia",
                    series = listOf(
                        LineSeries("Formales", listOf(10f, 20f, 30f), Color(0xFF2E7D32)),
                        LineSeries("Informales", listOf(5f, 15f, 10f), Color(0xFFE65100)),
                    ),
                    xLabels = listOf("A", "B", "C"),
                )
            }
        }

        composeTestRule.onNodeWithText("Formales").assertIsDisplayed()
        composeTestRule.onNodeWithText("Informales").assertIsDisplayed()
    }

    @Test
    fun donutChart_displaysCenterText() {
        composeTestRule.setContent {
            TuluaTheme {
                DonutChart(
                    title = "Ocupacion",
                    centerText = "78%",
                    slices = listOf(
                        DonutSlice("Ocupados", 78f, Color(0xFF2E7D32)),
                        DonutSlice("Libres", 22f, Color(0xFFBDBDBD)),
                    ),
                )
            }
        }

        composeTestRule.onNodeWithText("Ocupacion").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ocupados: 78", substring = true).assertIsDisplayed()
    }
}
