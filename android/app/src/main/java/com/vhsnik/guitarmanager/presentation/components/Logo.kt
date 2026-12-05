package com.vhsnik.guitarmanager.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.vhsnik.guitarmanager.R

@Composable
fun AuthorizationPageLogo() {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Icon(
            painterResource(R.drawable.logo),
            null,
            tint = MaterialTheme.colorScheme.primaryContainer
        )
        Spacer(Modifier.width(16.dp))
        Text(
            "GuitarManager",
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge
        )
    }
}

@Composable
fun AppName() {
    Text(buildAnnotatedString {
        withStyle(SpanStyle(MaterialTheme.colorScheme.onSurface)) {
            append("Guitar")
        }
        withStyle(SpanStyle(MaterialTheme.colorScheme.primaryContainer)) {
            append("Manager")
        }
    }, style = MaterialTheme.typography.titleLarge)
}