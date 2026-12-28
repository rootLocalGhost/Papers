package com.example.papers.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class ChangelogRelease(
    val version: String,
    val date: String,
    val highlights: List<String>
)

private val bundledReleases = listOf(
    ChangelogRelease(
        version = "v1.1.0",
        date = "2026-12-28",
        highlights = listOf(
            "Signature Lime theme with Light, Dark, and pure Black (AMOLED) modes.",
            "Bundled offline fonts: Google Sans Flex Rounded (default), Plus Jakarta Sans, Inter, JetBrains Mono, and System font option.",
            "Added XLSX spreadsheet and PPTX presentation offline renderers.",
            "Added sandboxed offline HTML WebView viewer (JavaScript and network disabled).",
            "Added Quick Text Editor (Save Copy) and Page Markup (Highlight, Pen, Notes).",
            "Added page reorder and remove controls before image export.",
            "Fixed DOCX single-pass ZIP loading and added ZIP bomb and XXE protection.",
            "Fixed export subfolder path traversal risk and removed expensive 35-color theme animation."
        )
    ),
    ChangelogRelease(
        version = "v1.0.0",
        date = "2026-03-01",
        highlights = listOf(
            "Initial offline release with PDF, DOCX, TXT, Markdown, HTML, and image support.",
            "High-DPI image exporter (150, 200, and 300 DPI) to PNG, JPEG, and WEBP.",
            "Adaptive navigation bar and rail with Material 3 Expressive design."
        )
    )
)

@Composable
fun ChangelogDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "What's New",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(bundledReleases, key = { it.version }) { release ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = release.version,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = release.date,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        release.highlights.forEach { item ->
                            Text(
                                text = "• $item",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
