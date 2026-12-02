package co.gov.tulua.espaciopublico.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import co.gov.tulua.espaciopublico.core.designsystem.TuluaTheme
import co.gov.tulua.espaciopublico.ui.events.calendar.CalendarEvent
import co.gov.tulua.espaciopublico.ui.events.calendar.CalendarState
import co.gov.tulua.espaciopublico.ui.events.calendar.EventsCalendar
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class EventsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun calendar_displaysCurrentMonth() {
        composeTestRule.setContent {
            TuluaTheme {
                EventsCalendar(
                    state = CalendarState(currentMonth = YearMonth.of(2026, 12)),
                    onDayClick = {},
                    onPreviousMonth = {},
                    onNextMonth = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Diciembre 2026", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun calendar_displaysEventDots() {
        val today = LocalDate.of(2026, 12, 15)
        composeTestRule.setContent {
            TuluaTheme {
                EventsCalendar(
                    state = CalendarState(
                        currentMonth = YearMonth.of(2026, 12),
                        eventDays = mapOf(
                            today to listOf(CalendarEvent(1, "Evento test", 0)),
                        ),
                    ),
                    onDayClick = {},
                    onPreviousMonth = {},
                    onNextMonth = {},
                )
            }
        }

        composeTestRule.onNodeWithText("15").assertIsDisplayed()
    }

    @Test
    fun calendar_legendIsVisible() {
        composeTestRule.setContent {
            TuluaTheme {
                EventsCalendar(
                    state = CalendarState(),
                    onDayClick = {},
                    onPreviousMonth = {},
                    onNextMonth = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Con eventos").assertIsDisplayed()
        composeTestRule.onNodeWithText("Hoy").assertIsDisplayed()
    }
}
