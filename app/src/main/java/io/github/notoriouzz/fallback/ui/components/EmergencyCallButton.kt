package io.github.notoriouzz.fallback.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.notoriouzz.fallback.R
import io.github.notoriouzz.fallback.ui.theme.EmergencyRed

/**
 * The only red element in the app. Opens the dialer with 112 filled in
 * (Intent.ACTION_DIAL) — never ACTION_CALL, no CALL_PHONE permission.
 */
@Composable
fun EmergencyCallButton(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Button(
        onClick = {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112")))
        },
        modifier = modifier.height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = EmergencyRed,
            contentColor = Color.White
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Icon(Icons.Filled.Phone, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.call_112), style = MaterialTheme.typography.labelLarge)
    }
}
