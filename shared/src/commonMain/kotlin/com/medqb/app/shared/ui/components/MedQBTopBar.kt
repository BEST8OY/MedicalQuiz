package com.medqb.app.shared.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MedQBTopBar(
    headline: String = "MedQB",
    supportingText: String? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    colors: TopAppBarColors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.surface,
        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        subtitleContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ),
    actions: @Composable RowScope.() -> Unit = {},
) {
    val titleContent: @Composable () -> Unit = {
        Text(
            text = headline,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
        )
    }

    if (supportingText != null) {
        TopAppBar(
            title = titleContent,
            subtitle = {
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
            },
            titleHorizontalAlignment = Alignment.CenterHorizontally,
            colors = colors,
            scrollBehavior = scrollBehavior,
            actions = actions,
        )
    } else {
        CenterAlignedTopAppBar(
            title = titleContent,
            colors = colors,
            scrollBehavior = scrollBehavior,
            actions = actions,
        )
    }
}
