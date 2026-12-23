package com.minimo.launcher.ui.settings.customisation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.minimo.launcher.R
import com.minimo.launcher.ui.components.RenameDialog

/** Asks for the Naminori API token (nmn_…); the token is saved only on this device. */
@Composable
fun NaminoriTokenDialog(
    currentToken: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var value by remember {
        mutableStateOf(TextFieldValue(currentToken, selection = TextRange(currentToken.length)))
    }
    RenameDialog(
        title = stringResource(R.string.naminori_token),
        label = stringResource(R.string.naminori_token_label),
        value = value,
        onValueChange = { value = it },
        confirmText = stringResource(R.string.save),
        onConfirm = { onSave(value.text.trim()) },
        onDismiss = onDismiss,
        placeholder = stringResource(R.string.naminori_token_placeholder)
    )
}
