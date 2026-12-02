package co.gov.tulua.espaciopublico.core.designsystem

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Minimum touch target size per Material Design guidelines (48dp). */
val MinTouchTarget = 48.dp

/** Applies 48dp minimum size for accessibility touch targets. */
fun Modifier.accessibleTouchTarget(): Modifier =
    this.defaultMinSize(minWidth = MinTouchTarget, minHeight = MinTouchTarget)

/** Marks this composable as a heading for screen readers. */
fun Modifier.accessibleHeading(): Modifier =
    this.semantics { heading() }

/** Adds a content description for screen readers. */
fun Modifier.accessibleDescription(description: String): Modifier =
    this.semantics { contentDescription = description }
