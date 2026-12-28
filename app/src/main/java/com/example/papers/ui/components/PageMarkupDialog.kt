package com.example.papers.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Highlight
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.papers.model.MarkupNote
import com.example.papers.model.MarkupStroke
import com.example.papers.model.MarkupTool
import com.example.papers.model.PageAnnotation

/**
 * Lightweight page markup dialog supporting Pen, Highlighter, and Text Notes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageMarkupDialog(
    pageNumber: Int,
    bitmap: Bitmap?,
    initialAnnotation: PageAnnotation,
    onDismiss: () -> Unit,
    onSave: (PageAnnotation) -> Unit
) {
    var activeTool by remember { mutableStateOf(MarkupTool.HIGHLIGHTER) }
    val strokes = remember(initialAnnotation) {
        mutableStateListOf<MarkupStroke>().apply { addAll(initialAnnotation.strokes) }
    }
    val notes = remember(initialAnnotation) {
        mutableStateListOf<MarkupNote>().apply { addAll(initialAnnotation.notes) }
    }
    val activeStrokePoints = remember { mutableStateListOf<Pair<Float, Float>>() }
    var pendingNotePos by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    var noteText by remember { mutableStateOf("") }

    val penColorArgb = 0xFF141F0DL
    val highlighterColorArgb = 0x77B8F229L

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Annotate Page $pageNumber") },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cancel markup")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex)
                                else if (notes.isNotEmpty()) notes.removeAt(notes.lastIndex)
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo")
                        }
                        IconButton(
                            onClick = {
                                strokes.clear()
                                notes.clear()
                            }
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear all")
                        }
                        Button(
                            onClick = { onSave(PageAnnotation(strokes.toList(), notes.toList())) },
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Apply")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilterChip(
                        selected = activeTool == MarkupTool.HIGHLIGHTER,
                        onClick = { activeTool = MarkupTool.HIGHLIGHTER },
                        label = { Text("Highlight") },
                        leadingIcon = { Icon(Icons.Rounded.Highlight, contentDescription = null) }
                    )
                    FilterChip(
                        selected = activeTool == MarkupTool.PEN,
                        onClick = { activeTool = MarkupTool.PEN },
                        label = { Text("Pen") },
                        leadingIcon = { Icon(Icons.Rounded.Brush, contentDescription = null) }
                    )
                    FilterChip(
                        selected = activeTool == MarkupTool.NOTE,
                        onClick = { activeTool = MarkupTool.NOTE },
                        label = { Text("Note") },
                        leadingIcon = { Icon(Icons.Rounded.EditNote, contentDescription = null) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                val ratio = if (bitmap != null && bitmap.height > 0) {
                    bitmap.width.toFloat() / bitmap.height.toFloat()
                } else {
                    0.707f
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(ratio.coerceIn(0.45f, 1.8f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White)
                    ) {
                        if (bitmap != null && !bitmap.isRecycled) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Page $pageNumber preview",
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(activeTool) {
                                    if (activeTool == MarkupTool.NOTE) {
                                        detectTapGestures { offset ->
                                            val nx = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                            val ny = (offset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                            pendingNotePos = nx to ny
                                            noteText = ""
                                        }
                                    } else {
                                        detectDragGestures(
                                            onDragStart = { start ->
                                                activeStrokePoints.clear()
                                                activeStrokePoints.add(
                                                    (start.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f) to
                                                        (start.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                )
                                            },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                val p = change.position
                                                activeStrokePoints.add(
                                                    (p.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f) to
                                                        (p.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                )
                                            },
                                            onDragEnd = {
                                                if (activeStrokePoints.size > 1) {
                                                    val isHi = activeTool == MarkupTool.HIGHLIGHTER
                                                    strokes.add(
                                                        MarkupStroke(
                                                            points = activeStrokePoints.toList(),
                                                            colorArgb = if (isHi) highlighterColorArgb else penColorArgb,
                                                            strokeWidthFraction = if (isHi) 0.04f else 0.008f,
                                                            isHighlighter = isHi
                                                        )
                                                    )
                                                }
                                                activeStrokePoints.clear()
                                            }
                                        )
                                    }
                                }
                        ) {
                            fun drawMarkupStroke(stroke: MarkupStroke) {
                                if (stroke.points.size < 2) return
                                val path = Path()
                                val first = stroke.points.first()
                                path.moveTo(first.first * size.width, first.second * size.height)
                                stroke.points.drop(1).forEach { (nx, ny) ->
                                    path.lineTo(nx * size.width, ny * size.height)
                                }
                                drawPath(
                                    path = path,
                                    color = Color(stroke.colorArgb.toULong()),
                                    style = Stroke(
                                        width = (stroke.strokeWidthFraction * size.width).coerceAtLeast(4f),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }

                            strokes.forEach { drawMarkupStroke(it) }
                            if (activeStrokePoints.size > 1) {
                                val isHi = activeTool == MarkupTool.HIGHLIGHTER
                                drawMarkupStroke(
                                    MarkupStroke(
                                        points = activeStrokePoints.toList(),
                                        colorArgb = if (isHi) highlighterColorArgb else penColorArgb,
                                        strokeWidthFraction = if (isHi) 0.04f else 0.008f,
                                        isHighlighter = isHi
                                    )
                                )
                            }
                            notes.forEach { note ->
                                drawCircle(
                                    color = Color(0xFFB8F229),
                                    radius = 16f,
                                    center = Offset(note.x * size.width, note.y * size.height)
                                )
                                drawCircle(
                                    color = Color(0xFF141F0D),
                                    radius = 16f,
                                    center = Offset(note.x * size.width, note.y * size.height),
                                    style = Stroke(width = 3f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (activeTool == MarkupTool.NOTE) {
                        "Tap anywhere on the page to pin a note."
                    } else {
                        "Draw directly on the page. Changes apply to exported images."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    pendingNotePos?.let { pos ->
        AlertDialog(
            onDismissRequest = { pendingNotePos = null },
            title = { Text("Add Note") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Note text") },
                    singleLine = false
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (noteText.isNotBlank()) {
                            notes.add(MarkupNote(pos.first, pos.second, noteText.trim()))
                        }
                        pendingNotePos = null
                    }
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { pendingNotePos = null }) { Text("Cancel") }
            }
        )
    }
}
