package com.novavpn.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.novavpn.core.designsystem.theme.LocalStatusColors
import com.novavpn.core.designsystem.theme.NovaSpacing

enum class BannerTone { INFO, WARNING, ERROR, DEMO }

/** Inline banner for explanations, warnings and status disclosures. */
@Composable
fun InfoBanner(
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    tone: BannerTone = BannerTone.INFO,
    action: (@Composable () -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val status = LocalStatusColors.current

    val container: Color
    val content: Color
    val icon: ImageVector
    when (tone) {
        BannerTone.INFO -> {
            container = scheme.secondaryContainer
            content = scheme.onSecondaryContainer
            icon = Icons.Filled.Info
        }
        BannerTone.WARNING -> {
            container = status.connecting.container
            content = status.connecting.content
            icon = Icons.Filled.Warning
        }
        BannerTone.ERROR -> {
            container = status.error.container
            content = status.error.content
            icon = Icons.Filled.Warning
        }
        BannerTone.DEMO -> {
            container = status.demo.container
            content = status.demo.content
            icon = Icons.Filled.Info
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = container,
        contentColor = content,
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier.padding(NovaSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(NovaSpacing.sm),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(NovaSpacing.xxs),
            ) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                if (message != null) {
                    Text(text = message, style = MaterialTheme.typography.bodySmall)
                }
            }
            action?.invoke()
        }
    }
}
