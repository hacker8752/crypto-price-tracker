package com.cryptopulse.app.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cryptopulse.app.domain.model.NetworkError
import com.cryptopulse.app.presentation.theme.CryptoPulseTheme

/**
 * User-friendly error state with icon, message, and retry button.
 */
@Composable
fun ErrorStateView(
    error: NetworkError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val icon = when (error) {
        is NetworkError.NoInternet -> Icons.Outlined.CloudOff
        else -> Icons.Outlined.ErrorOutline
    }

    StateView(
        icon = icon,
        title = "Something went wrong",
        message = error.message,
        modifier = modifier,
    ) {
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

/**
 * Empty state for lists (watchlist, search results).
 */
@Composable
fun EmptyStateView(
    icon: ImageVector = Icons.Outlined.SearchOff,
    title: String,
    message: String? = null,
    modifier: Modifier = Modifier,
    action: @Composable (() -> Unit)? = null,
) {
    StateView(
        icon = icon,
        title = title,
        message = message,
        modifier = modifier,
        action = action,
    )
}

/**
 * Base state view used by error and empty states.
 */
@Composable
private fun StateView(
    icon: ImageVector,
    title: String,
    message: String? = null,
    modifier: Modifier = Modifier,
    action: @Composable (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground,
        )

        if (message != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (action != null) {
            Spacer(modifier = Modifier.height(24.dp))
            action()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorStatePreview() {
    CryptoPulseTheme {
        ErrorStateView(
            error = NetworkError.NoInternet,
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyStatePreview() {
    CryptoPulseTheme {
        EmptyStateView(
            icon = Icons.Outlined.StarOutline,
            title = "Your watchlist is empty",
            message = "Search for coins and add them to your watchlist"
        )
    }
}
