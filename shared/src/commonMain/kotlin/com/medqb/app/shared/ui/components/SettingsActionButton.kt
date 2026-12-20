package com.medqb.app.shared.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.medqb.app.shared.ui.icons.AppIcons

@Composable
fun SettingsActionButton(
    onClick: () -> Unit,
    icon: ImageVector = AppIcons.Outlined.Settings,
    contentDescription: String = "Open settings",
) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
        )
    }
}
