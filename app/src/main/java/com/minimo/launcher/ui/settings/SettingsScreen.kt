package com.minimo.launcher.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minimo.launcher.R
import com.minimo.launcher.ui.settings.customisation.components.SettingsItem
import com.minimo.launcher.utils.openHomeSettings
import com.minimo.launcher.utils.setAppLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onFavouriteAppsClick: () -> Unit,
    onHiddenAppsClick: () -> Unit,
    // Only while a locked private space is hidden from the drawer, the one time it has no other way in.
    showPrivateSpace: Boolean,
    onPrivateSpaceClick: () -> Unit,
    onCustomisationClick: () -> Unit,
    onNaminoriClick: () -> Unit,
    onSupporterClick: () -> Unit,
    onAboutAppClick: () -> Unit
) {
    val context = LocalContext.current
    var showLanguageDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        stringResource(R.string.settings)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = "Back"
                        )
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            SettingsItem(
                name = stringResource(R.string.favourite_apps),
                onClick = onFavouriteAppsClick
            )
            SettingsItem(name = stringResource(R.string.hidden_apps), onClick = onHiddenAppsClick)
            if (showPrivateSpace) {
                SettingsItem(
                    name = stringResource(R.string.private_space),
                    onClick = onPrivateSpaceClick
                )
            }
            SettingsItem(
                name = stringResource(R.string.customisation),
                onClick = onCustomisationClick
            )
            SettingsItem(
                name = stringResource(R.string.naminori_name),
                onClick = onNaminoriClick
            )
            SettingsItem(
                name = stringResource(R.string.language),
                onClick = { showLanguageDialog = true }
            )
            SettingsItem(
                name = stringResource(R.string.set_default_launcher),
                onClick = context::openHomeSettings
            )
            SettingsItem(
                name = stringResource(R.string.about_app),
                onClick = onAboutAppClick
            )
            SettingsItem(
                name = stringResource(R.string.become_a_supporter),
                onClick = onSupporterClick
            )

        }
    }

    if (showLanguageDialog) {
        LanguageDialog(
            currentLanguage = LocalConfiguration.current.locales[0].language,
            onLanguageSelected = { languageTag ->
                showLanguageDialog = false
                context.setAppLanguage(languageTag)
            },
            onDismiss = { showLanguageDialog = false }
        )
    }
}

/** The app's own language: Russian, Japanese or English, regardless of the system language. */
@Composable
private fun LanguageDialog(
    currentLanguage: String,
    onLanguageSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val options = listOf(
        "ru" to "Русский",
        "ja" to "日本語",
        "en" to "English"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.language)) },
        text = {
            Column {
                options.forEach { (languageTag, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLanguageSelected(languageTag) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = currentLanguage == languageTag,
                            onClick = { onLanguageSelected(languageTag) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = label, fontSize = 18.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.cancel))
            }
        }
    )
}
