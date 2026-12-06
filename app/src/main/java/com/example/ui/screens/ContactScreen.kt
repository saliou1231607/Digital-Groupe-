package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.SectionPillBadge
import com.example.ui.components.WhatsAppPrimaryButton
import com.example.ui.model.ContactUiState
import com.example.ui.model.ProjectCategory
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContactScreen(
    uiState: ContactUiState,
    snackbarHostState: SnackbarHostState,
    onSelectCategory: (ProjectCategory) -> Unit,
    onNameChange: (String) -> Unit,
    onDetailsChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val selectedCategoryLabel = stringResource(uiState.selectedCategory.labelRes)
    val formattedMessage = uiState.buildFormattedMessage(selectedCategoryLabel)
    val copiedMessageText = stringResource(R.string.contact_copied_feedback)
    val fallbackMessageText = stringResource(R.string.contact_whatsapp_fallback)
    val shareTitle = stringResource(R.string.contact_share_action)
    val whatsAppDigits = stringResource(R.string.contact_whatsapp_number_digits)

    fun copyMessageToClipboard(showSnackbar: Boolean) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Digitale Groupe", formattedMessage))
        if (showSnackbar) {
            scope.launch {
                snackbarHostState.showSnackbar(copiedMessageText)
            }
        }
    }

    fun shareViaChooser() {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Projet Digitale Groupe — $selectedCategoryLabel")
            putExtra(Intent.EXTRA_TEXT, formattedMessage)
        }
        try {
            context.startActivity(Intent.createChooser(sendIntent, shareTitle))
        } catch (_: ActivityNotFoundException) {
            copyMessageToClipboard(showSnackbar = true)
        }
    }

    fun openWhatsApp() {
        val encodedText = Uri.encode(formattedMessage)
        val whatsAppUri = Uri.parse("https://wa.me/$whatsAppDigits?text=$encodedText")
        val viewIntent = Intent(Intent.ACTION_VIEW, whatsAppUri)
        try {
            context.startActivity(viewIntent)
        } catch (_: ActivityNotFoundException) {
            copyMessageToClipboard(showSnackbar = false)
            scope.launch {
                snackbarHostState.showSnackbar(fallbackMessageText)
            }
            shareViaChooser()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionPillBadge(
                text = stringResource(R.string.contact_badge),
                icon = Icons.Rounded.ChatBubble
            )

            Text(
                text = stringResource(R.string.contact_h1),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = stringResource(R.string.contact_intro),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.contact_form_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = stringResource(R.string.contact_category_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProjectCategory.entries.forEach { category ->
                            val selected = uiState.selectedCategory == category
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(category) },
                                label = {
                                    Text(
                                        text = stringResource(category.labelRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("contact_category_${category.name.lowercase()}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = uiState.fullName,
                        onValueChange = onNameChange,
                        label = { Text(stringResource(R.string.contact_name_label)) },
                        placeholder = { Text(stringResource(R.string.contact_name_hint)) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_name_input")
                    )

                    OutlinedTextField(
                        value = uiState.projectDetails,
                        onValueChange = onDetailsChange,
                        label = { Text(stringResource(R.string.contact_details_label)) },
                        placeholder = { Text(stringResource(R.string.contact_details_hint)) },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_details_input")
                    )
                }
            }

            // Live Message Preview Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.contact_preview_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = formattedMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Primary WhatsApp CTA
            WhatsAppPrimaryButton(
                text = stringResource(R.string.cta_whatsapp),
                onClick = ::openWhatsApp,
                testTag = "contact_whatsapp_button"
            )

            Text(
                text = stringResource(R.string.contact_whatsapp_number_display),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            // Secondary Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { copyMessageToClipboard(showSnackbar = true) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("contact_copy_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.contact_copy_action),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = ::shareViaChooser,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("contact_share_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.contact_share_action),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
