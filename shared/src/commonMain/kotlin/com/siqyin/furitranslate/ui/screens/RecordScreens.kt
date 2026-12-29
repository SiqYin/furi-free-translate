package com.siqyin.furitranslate.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.siqyin.furitranslate.core.Languages
import com.siqyin.furitranslate.core.LocalStrings
import com.siqyin.furitranslate.data.prefs.TranslationRecord
import com.siqyin.furitranslate.platform.formatTimestamp
import com.siqyin.furitranslate.platform.platformNavigationBarsPadding
import com.siqyin.furitranslate.platform.platformStatusBarsPadding
import com.siqyin.furitranslate.ui.components.pressScale

@Composable
fun FavoritesScreen(
    favorites: List<TranslationRecord>,
    onBack: () -> Unit,
    onRestore: (TranslationRecord) -> Unit,
    onRemove: (String) -> Unit,
) {
    val strings = LocalStrings.current
    RecordListScaffold(
        title = strings.favorites,
        onBack = onBack,
        emptyIcon = Icons.Outlined.BookmarkBorder,
        emptyTitle = strings.favoritesEmptyTitle,
        emptySubtitle = strings.favoritesEmptySubtitle,
        isEmpty = favorites.isEmpty(),
    ) {
        items(favorites, key = { it.id }) { record ->
            RecordCard(
                record = record,
                deleteIcon = Icons.Rounded.BookmarkRemove,
                deleteDescription = strings.unfavorite,
                onOpen = { onRestore(record) },
                onDelete = { onRemove(record.id) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@Composable
fun HistoryScreen(
    history: List<TranslationRecord>,
    onBack: () -> Unit,
    onRestore: (TranslationRecord) -> Unit,
    onRemove: (String) -> Unit,
    onClear: () -> Unit,
) {
    val strings = LocalStrings.current
    var confirmClear by remember { mutableStateOf(false) }

    RecordListScaffold(
        title = strings.history,
        onBack = onBack,
        emptyIcon = Icons.Outlined.History,
        emptyTitle = strings.historyEmptyTitle,
        emptySubtitle = strings.historyEmptySubtitle,
        isEmpty = history.isEmpty(),
        action = {
            if (history.isNotEmpty()) {
                TextButton(onClick = { confirmClear = true }) {
                    Text(strings.clearAll)
                }
            }
        },
    ) {
        items(history, key = { it.id }) { record ->
            RecordCard(
                record = record,
                deleteIcon = Icons.Outlined.DeleteOutline,
                deleteDescription = strings.delete,
                onOpen = { onRestore(record) },
                onDelete = { onRemove(record.id) },
                modifier = Modifier.animateItem(),
            )
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(strings.clearHistoryTitle) },
            text = { Text(strings.clearHistoryMessage) },
            confirmButton = {
                FilledTonalButton(onClick = {
                    confirmClear = false
                    onClear()
                }) { Text(strings.clearAll) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text(strings.cancel) }
            },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        )
    }
}

@Composable
private fun RecordListScaffold(
    title: String,
    onBack: () -> Unit,
    emptyIcon: ImageVector,
    emptyTitle: String,
    emptySubtitle: String,
    isEmpty: Boolean,
    action: @Composable (() -> Unit)? = null,
    content: LazyListScope.() -> Unit,
) {
    val strings = LocalStrings.current
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .platformStatusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val backInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .pressScale(backInteraction)
                        .clip(CircleShape)
                        .clickable(interactionSource = backInteraction, indication = LocalIndication.current, onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.back,
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                if (action != null) action()
            }

            if (isEmpty) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = emptyIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(40.dp),
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = emptyTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = emptySubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(80.dp))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    content()
                    item { Spacer(Modifier.platformNavigationBarsPadding()) }
                }
            }
        }
    }
}

@Composable
private fun RecordCard(
    record: TranslationRecord,
    deleteIcon: ImageVector,
    deleteDescription: String,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val timeText = remember(record.timestamp) { formatTimestamp(record.timestamp) }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interaction, pressedScale = 0.985f),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(interactionSource = interaction, indication = LocalIndication.current, onClick = onOpen)
                .padding(start = 18.dp, end = 10.dp, top = 14.dp, bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LanguageChip(record.sourceLang)
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .size(14.dp),
                )
                LanguageChip(record.targetLang)
                Spacer(Modifier.weight(1f))
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = record.sourceText,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 8.dp),
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 2.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
            )
            Text(
                text = record.translatedText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 8.dp),
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = record.model,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                val deleteInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .pressScale(deleteInteraction, pressedScale = 0.84f)
                        .clip(CircleShape)
                        .clickable(interactionSource = deleteInteraction, indication = LocalIndication.current, onClick = onDelete),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = deleteIcon,
                        contentDescription = deleteDescription,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguageChip(code: String) {
    val strings = LocalStrings.current
    val label = if (code == Languages.AUTO) {
        strings.autoDetect
    } else {
        Languages.byCode(code)?.nativeName ?: code
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
        )
    }
}
