package com.wormai.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val Bg = Color(0xFF090909)
private val Panel = Color(0xFF171717)
private val Red = Color(0xFFEF171F)
private val Muted = Color(0xFF9B9B9B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WormAiApp() }
    }
}

data class ChatLine(val text: String, val fromUser: Boolean)

@Composable
fun WormAiApp() {
    var tab by remember { mutableStateOf("Chat") }
    var prompt by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val lines = remember { mutableStateListOf(ChatLine("Welcome to WormAI Studio. Ask me to explain code, create a project, or debug an issue.", false)) }
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Red, onBackground = Color.White,
        onSurface = Color.White, onPrimary = Color.White
    )) {
        Column(Modifier.fillMaxSize().background(Bg).statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Worm", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("AI", color = Red, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("  STUDIO", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.Terminal, contentDescription = "Terminal", tint = Red)
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Chat", "Agent", "Engine", "Code").forEach { item ->
                    FilterChip(selected = tab == item, onClick = { tab = item }, label = { Text(item) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Red, selectedLabelColor = Color.White))
                }
            }
            Card(Modifier.fillMaxWidth().weight(1f).padding(12.dp), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                when (tab) {
                    "Engine" -> Column(Modifier.padding(18.dp)) {
                        Text("MODEL ENGINE", color = Red, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text("Gemini Flash", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Connected through your private backend endpoint.", color = Muted)
                        Spacer(Modifier.height(18.dp))
                        Text("Model selection is controlled server-side to keep credentials out of the APK.", color = Muted)
                    }
                    "Code" -> Column(Modifier.padding(18.dp)) {
                        Text("PROJECT WORKSPACE", color = Red, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text("Code generation", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Ask Agent to create Android, Kotlin, JavaScript or Python project files. Review generated code before running it.", color = Muted)
                        Spacer(Modifier.height(12.dp))
                        Text("File export and GitHub push are planned integration points; configure a repository token on a secure backend before enabling them.", color = Muted)
                    }
                    else -> LazyColumn(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(lines) { line ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = if (line.fromUser) Arrangement.End else Arrangement.Start) {
                                Surface(color = if (line.fromUser) Color(0xFF3A1114) else Color(0xFF252525), shape = RoundedCornerShape(14.dp)) {
                                    Text(line.text, Modifier.padding(12.dp), color = Color.White)
                                }
                            }
                        }
                        if (busy) item { CircularProgressIndicator(color = Red, modifier = Modifier.size(24.dp)) }
                    }
                }
            }
            if (tab == "Chat" || tab == "Agent") {
                OutlinedTextField(
                    value = prompt, onValueChange = { prompt = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    placeholder = { Text(if (tab == "Agent") "Describe the app or code you want to build..." else "Ask WormAI anything...") },
                    minLines = 2, maxLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Red, unfocusedBorderColor = Color.DarkGray)
                )
                Button(
                    onClick = {
                        val question = prompt.trim()
                        if (question.isNotEmpty() && !busy) {
                            lines.add(ChatLine(question, true)); prompt = ""; busy = true
                            scope.launch {
                                val systemPrompt = if (tab == "Agent")
                                    "You are WormAI Studio's coding agent. Produce practical project plans and code, explain file paths, and never claim files were created on device unless a file tool exists. Only assist with authorized, defensive security work. User request: "
                                else ""
                                val answer = runCatching { GeminiApi.ask(systemPrompt + question) }
                                    .getOrElse { "Connection error: ${it.message ?: "Check backend URL and server configuration."}" }
                                lines.add(ChatLine(answer, false)); busy = false
                            }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Red)
                ) { Icon(Icons.Default.Send, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Send to Gemini") }
            } else {
                Text("WormAI Studio • Android", color = Muted, modifier = Modifier.align(Alignment.CenterHorizontally).padding(10.dp))
            }
        }
    }
}
