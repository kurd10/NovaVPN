package com.novavpn.core.designsystem.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextDirection

/**
 * Forces LTR direction for IP addresses, IDs and other technical values so they
 * stay readable in RTL layouts (Phase 11 requirement).
 */
@Composable
fun TechnicalValue(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
        fontFamily = FontFamily.Monospace,
    )
}
