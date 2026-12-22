package com.novavpn.core.designsystem.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.novavpn.core.designsystem.theme.LocalStatusColors

enum class StatusTone { CONNECTED, CONNECTING, DISCONNECTED, ERROR, DEMO }

@Composable
fun StatusPill(
    label: String,
    tone: StatusTone,
    modifier: Modifier = Modifier,
) {
    val status = LocalStatusColors.current
    val colors = when (tone) {
        StatusTone.CONNECTED -> status.connected
        StatusTone.CONNECTING -> status.connecting
        StatusTone.DISCONNECTED -> status.disconnected
        StatusTone.ERROR -> status.error
        StatusTone.DEMO -> status.demo
    }

    Surface(
        modifier = modifier,
        color = colors.container,
        contentColor = colors.content,
        shape = CircleShape,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
