package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import com.example.ai.ModelCompatibility
import com.example.ai.ModelStatus
import com.example.data.model.AiConversation
import com.example.data.model.AiMessage
import kotlinx.coroutines.launch

@Composable
fun AiChatSheet(
    modelStatus: ModelStatus,
    compatibility: ModelCompatibility,
    aiLoaded: Boolean,
    conversations: List<AiConversation>,
    activeConversationId: String,
    messages: List<AiMessage>,
    generating: Boolean,
    streamText: String,
    error: String?,
    onDownload: () -> Unit,
    onLoad: () -> Unit,
    onDeleteModel: () -> Unit,
    onNewConversation: () -> Unit,
    onSelectConversation: (String) -> Unit,
    onDeleteConversation: (String) -> Unit,
    onSend: (String) -> Unit,
    onStop: () -> Unit,
    onRegenerate: () -> Unit,
    onSummarizePage: () -> Unit,
    onExplainPage: () -> Unit,
    onExplainSelection: () -> Unit,
    onTranslateSelection: (String) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var input by remember { mutableStateOf("") }
    var showPrivacy by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(messages.size, streamText) {
        if (messages.isNotEmpty() || streamText.isNotEmpty()) {
            scope.launch { listState.animateScrollToItem(maxOf(0, messages.size)) }
        }
    }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("AGEN AI", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Running locally on this device", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary)
                }
                TextButton(onClick = { showPrivacy = !showPrivacy }) { Text("Privacy") }
                IconButton(onClick = onDismiss) {
                    Text("×", style = MaterialTheme.typography.headlineSmall)
                }
            }

            if (showPrivacy) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Local-first privacy", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Inference stays on this device. Messages and page text are stored locally for conversations. Browsing history is not added to AI memory.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Model: SmolLM 135M · 167 MB · External AI servers: Never used",
                            style = MaterialTheme.typography.bodySmall
                        )
                        TextButton(onClick = onClearAll) { Text("Clear all AI data") }
                    }
                }
            }

            val modelReady = modelStatus is ModelStatus.Ready
            if (!modelReady) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Local model", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("SmolLM 135M · 167 MB · INT8 task model")
                        Text(compatibility.message, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(10.dp))
                        when (modelStatus) {
                            is ModelStatus.Downloading -> {
                                val progress = if (modelStatus.totalBytes > 0) {
                                    modelStatus.downloadedBytes.toFloat() / modelStatus.totalBytes
                                } else 0f
                                LinearProgressIndicator(progress = progress.coerceIn(0f, 1f),
                                    modifier = Modifier.fillMaxWidth())
                                Text("${modelStatus.downloadedBytes / 1024 / 1024} MB downloaded")
                            }
                            is ModelStatus.Verifying -> Text("Verifying model...")
                            is ModelStatus.Error -> Text(modelStatus.message, color = MaterialTheme.colorScheme.error)
                            is ModelStatus.Ready, is ModelStatus.NotDownloaded -> {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (modelStatus is ModelStatus.NotDownloaded) {
                                        Button(
                                            onClick = onDownload,
                                            enabled = compatibility.isCompatible
                                        ) {
                                            Icon(Icons.Default.Download, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Download model")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (aiLoaded) "Model loaded · local CPU" else "Model downloaded · local CPU",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelMedium)
                    if (!aiLoaded) TextButton(onClick = onLoad) { Text("Load") }
                    TextButton(onClick = onDeleteModel) { Text("Delete") }
                }
            }

            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(onClick = onSummarizePage, enabled = modelReady, label = { Text("Summarize page") })
                AssistChip(onClick = onExplainPage, enabled = modelReady, label = { Text("Explain page") })
                AssistChip(onClick = onExplainSelection, enabled = modelReady, label = { Text("Explain selection") })
                AssistChip(onClick = { onTranslateSelection("Arabic") }, enabled = modelReady, label = { Text("Translate to Arabic") })
            }

            Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
                if (conversations.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier.width(112.dp).fillMaxHeight().padding(start = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        item {
                            IconButton(onClick = onNewConversation) {
                                Icon(Icons.Default.Add, contentDescription = "New conversation")
                            }
                        }
                        items(conversations, key = { it.id }) { conversation ->
                            val selected = conversation.id == activeConversationId
                            Surface(
                                onClick = { onSelectConversation(conversation.id) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        conversation.title,
                                        maxLines = 2,
                                        modifier = Modifier.weight(1f).padding(8.dp),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    IconButton(onClick = { onDeleteConversation(conversation.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete conversation",
                                            modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxHeight().padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages, key = { it.id }) { message ->
                        ChatBubble(
                            role = message.role,
                            text = message.text,
                            onRegenerate = if (message.role == "assistant") onRegenerate else null
                        )
                    }
                    if (streamText.isNotEmpty()) item {
                        ChatBubble(role = "assistant", text = streamText, onRegenerate = null)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    BasicTextField(
                        value = input,
                        onValueChange = { input = it },
                        enabled = modelStatus is ModelStatus.Ready,
                        textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        decorationBox = { inner ->
                            if (input.isBlank()) Text("Ask about this page", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            inner()
                        }
                    )
                }
                if (generating) {
                    FilledTonalIconButton(onClick = onStop) {
                        Icon(Icons.Default.Stop, contentDescription = "Stop generation")
                    }
                } else {
                    Button(
                        onClick = {
                            val text = input
                            input = ""
                            onSend(text)
                        },
                        enabled = input.isNotBlank() && modelStatus is ModelStatus.Ready
                    ) { Text("Send") }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(role: String, text: String, onRegenerate: (() -> Unit)? = null) {
    val clipboard = LocalClipboardManager.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (role == "user") Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 14.dp,
                topEnd = 14.dp,
                bottomStart = if (role == "user") 14.dp else 4.dp,
                bottomEnd = if (role == "user") 4.dp else 14.dp
            ),
            color = if (role == "user") MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            CompositionLocalProvider(
                LocalLayoutDirection provides
                    if (text.any { it in '\u0600'..'\u06ff' }) LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    MarkdownText(text)
                    if (role == "assistant") {
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            IconButton(
                                onClick = { clipboard.setText(AnnotatedString(text)) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy response", modifier = Modifier.size(16.dp))
                            }
                            if (onRegenerate != null) {
                                IconButton(
                                    onClick = onRegenerate,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Regenerate response", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MarkdownText(text: String) {
    val blocks = text.split(Regex("```"))
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        blocks.forEachIndexed { index, block ->
            if (block.isBlank()) return@forEachIndexed
            if (index % 2 == 1) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val code = block.substringAfter('\n').ifBlank { block }
                    Text(
                        code.trimEnd(),
                        modifier = Modifier.padding(10.dp),
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                    )
                }
            } else {
                val boldSegments = Regex("\\*\\*(.+?)\\*\\*").findAll(block)
                val annotated = buildAnnotatedString {
                    append(block)
                    boldSegments.forEach { match ->
                        val start = match.range.first
                        val end = match.range.last + 1
                        if (start >= 0 && end <= length) {
                            addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, end)
                        }
                    }
                }
                Text(annotated, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
