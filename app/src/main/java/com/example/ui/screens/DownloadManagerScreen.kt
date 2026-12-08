package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.data.model.DownloadRecord
import com.example.data.model.DownloadStatus
import com.example.data.model.ThemePackage
import com.example.data.model.UiState
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ChampagneGold500
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.WarningAmber

@Composable
fun DownloadManagerScreen(
    downloadsState: UiState<List<DownloadRecord>>,
    themes: List<ThemePackage>,
    activeProgress: Map<String, Float>,
    onVerifyIntegrity: (DownloadRecord) -> Unit,
    onRetryThemeDownload: (ThemePackage) -> Unit,
    onShareBundle: (DownloadRecord) -> Unit,
    onDeleteRecord: (DownloadRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isAr = strings.isArabic

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = strings.downloadsTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        if (activeProgress.isNotEmpty()) {
            items(activeProgress.entries.toList(), key = { "prog_${it.key}" }) { (themeId, prog) ->
                val themeTitle = themes.firstOrNull { it.id == themeId }?.let {
                    if (isAr) it.titleAr else it.titleEn
                } ?: themeId
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(themeTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(progress = { prog }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(4.dp))
                        Text("${(prog * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        when (downloadsState) {
            is UiState.Loading -> {
                item {
                    Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Text(downloadsState.message, color = MaterialTheme.colorScheme.error)
                }
            }
            is UiState.Success -> {
                if (downloadsState.data.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Rounded.DownloadDone,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(strings.noDownloadsYet, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                } else {
                    items(downloadsState.data, key = { it.id }) { record ->
                        val status = DownloadStatus.safeParse(record.status)
                        val badgeColor = when (status) {
                            DownloadStatus.VERIFIED -> VerifiedGreen
                            DownloadStatus.COMPLETED -> ChampagneGold500
                            DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> WarningAmber
                            DownloadStatus.FAILED -> ErrorCrimson
                        }
                        val sizeKb = (record.sizeBytes.coerceAtLeast(record.downloadedBytes)) / 1024L

                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = record.themeTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${record.fileName} • v${record.version} • ${sizeKb} KB",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StatusBadge(
                                        text = if (isAr) status.labelAr else status.labelEn,
                                        containerColor = badgeColor.copy(alpha = 0.16f),
                                        contentColor = badgeColor
                                    )
                                }

                                if (record.sha256Actual.isNotBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            null,
                                            tint = if (record.verified) VerifiedGreen else WarningAmber,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "SHA-256: ${record.sha256Actual.take(24)}...",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (record.errorMessage.isNotBlank()) {
                                    Text(
                                        text = record.errorMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ErrorCrimson
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { onVerifyIntegrity(record) },
                                        modifier = Modifier.weight(1f).testTag("verify_dl_${record.id}")
                                    ) {
                                        Icon(Icons.Rounded.VerifiedUser, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.verifyIntegrityBtn, maxLines = 1)
                                    }
                                    if (status == DownloadStatus.FAILED) {
                                        val matchingTheme = themes.firstOrNull { it.id == record.themeId }
                                        if (matchingTheme != null) {
                                            OutlinedButton(
                                                onClick = { onRetryThemeDownload(matchingTheme) },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(strings.retryBtn, maxLines = 1)
                                            }
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { onShareBundle(record) },
                                            modifier = Modifier.weight(1f).testTag("share_dl_${record.id}")
                                        ) {
                                            Icon(Icons.Rounded.Share, null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.shareBundleBtn, maxLines = 1)
                                        }
                                    }
                                    IconButton(onClick = { onDeleteRecord(record) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = strings.deleteBtn, tint = ErrorCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
