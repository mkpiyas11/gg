package com.puai.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

data class ChatMessage(val fromUser: Boolean, val text: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PUAIApp() }
    }
}

private val Bg = Color(0xFF090B16)
private val Panel = Color(0xFF151A2B)
private val Accent = Color(0xFF8B7CFF)
private val Cyan = Color(0xFF54D8F5)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PUAIApp() {
    val context = LocalContext.current
    var prompt by remember { mutableStateOf("") }
    var modelUri by remember { mutableStateOf<Uri?>(null) }
    var modelName by remember { mutableStateOf("কোনো মডেল যোগ করা হয়নি") }
    var modelLoaded by remember { mutableStateOf(false) }
    var showModelPanel by remember { mutableStateOf(false) }
    var messages by remember { mutableStateOf(listOf(
        ChatMessage(false, "হ্যালো! আমি PU AI। Python, Java, Kotlin, C++, JavaScript এবং অন্যান্য কোডিং বিষয়ে সাহায্যের জন্য তৈরি। শুরু করতে Model Manager থেকে একটি GGUF মডেল নির্বাচন করুন।")
    )) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            modelUri = uri
            modelName = uri.lastPathSegment?.substringAfterLast('/') ?: "GGUF মডেল"
            modelLoaded = false
            showModelPanel = true
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg, surface = Panel, primary = Accent,
            secondary = Cyan, onBackground = Color.White,
            onSurface = Color.White, onPrimary = Color.White
        )
    ) {
        Scaffold(
            containerColor = Bg,
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.pu_ai_logo),
                                contentDescription = "PU AI logo",
                                modifier = Modifier.size(42.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("PU AI", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                Text("YOUR AI CODING ASSISTANT", fontSize = 9.sp, color = Cyan, letterSpacing = 1.sp)
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { showModelPanel = !showModelPanel }) {
                            Text("▣", color = Cyan, fontSize = 22.sp)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Bg)
                )
            },
            bottomBar = {
                Column(
                    Modifier.fillMaxWidth().background(Bg).padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = Panel, shape = RoundedCornerShape(20.dp)) {
                            Text(
                                if (modelLoaded) "● মডেল লোডেড" else "○ মডেল নির্বাচন করুন",
                                Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                color = if (modelLoaded) Color(0xFF72E6B1) else Color.LightGray,
                                fontSize = 11.sp
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Text("PU AI • BETA", color = Color.Gray, fontSize = 10.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(24.dp)).padding(6.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        OutlinedTextField(
                            value = prompt, onValueChange = { prompt = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("কোড বা প্রশ্ন লিখুন...", color = Color.Gray) },
                            maxLines = 5,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        Spacer(Modifier.width(5.dp))
                        Button(
                            onClick = {
                                val q = prompt.trim()
                                if (q.isNotEmpty()) {
                                    messages = messages + ChatMessage(true, q) +
                                        ChatMessage(false, if (!modelLoaded) {
                                            "প্রথমে Model Manager থেকে GGUF মডেল নির্বাচন করুন। নোট: এই প্রজেক্টের বর্তমান সংস্করণে llama.cpp inference engine এখনো সংযুক্ত হয়নি; তাই মডেল লোড/রান বোতাম UI হিসেবে আছে, বাস্তব AI উত্তর চালু করতে native runtime integration প্রয়োজন।"
                                        } else {
                                            "মডেল ফাইল নির্বাচন করা হয়েছে, কিন্তু এই build-এ এখনো inference runtime যুক্ত হয়নি। llama.cpp সংযুক্ত হলে এখানে মডেলের আসল উত্তর দেখা যাবে।"
                                        })
                                    prompt = ""
                                }
                            },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 17.dp, vertical = 14.dp)
                        ) { Text("↑", fontSize = 20.sp) }
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    if (showModelPanel) {
                        ModelManagerCard(
                            modelName = modelName,
                            modelSelected = modelUri != null,
                            modelLoaded = modelLoaded,
                            onPick = { picker.launch(arrayOf("*/*")) },
                            onLoad = {
                                // UI placeholder only. Native GGUF inference is not wired yet.
                                modelLoaded = false
                            },
                            onUnload = { modelLoaded = false }
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                }
                item {
                    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                        Text("কী নিয়ে কাজ করতে চান?", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Text("কোড লিখুন, সমস্যা বুঝুন, নতুন কিছু তৈরি করুন।", color = Color.LightGray, fontSize = 13.sp)
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SuggestionChip("Python Debug")
                            SuggestionChip("Java Help")
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SuggestionChip("Code Explain")
                            SuggestionChip("Build App")
                        }
                    }
                }
                items(messages) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (msg.fromUser) Color(0xFF30305A) else Panel,
                            shape = RoundedCornerShape(
                                topStart = 18.dp, topEnd = 18.dp,
                                bottomStart = if (msg.fromUser) 18.dp else 5.dp,
                                bottomEnd = if (msg.fromUser) 5.dp else 18.dp
                            ),
                            modifier = Modifier.fillMaxWidth(if (msg.fromUser) 0.88f else 1f)
                        ) {
                            Text(msg.text, Modifier.padding(14.dp), color = Color.White, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionChip(label: String) {
    Surface(color = Color(0xFF171D32), shape = RoundedCornerShape(20.dp)) {
        Text(label, Modifier.padding(horizontal = 13.dp, vertical = 8.dp), color = Cyan, fontSize = 11.sp)
    }
}

@Composable
private fun ModelManagerCard(
    modelName: String,
    modelSelected: Boolean,
    modelLoaded: Boolean,
    onPick: () -> Unit,
    onLoad: () -> Unit,
    onUnload: () -> Unit
) {
    Surface(
        color = Panel,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Model Manager", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                Spacer(Modifier.weight(1f))
                Text("GGUF", color = Cyan, fontSize = 11.sp)
            }
            Text("নিজের AI মডেল নির্বাচন করুন", color = Color.LightGray, fontSize = 12.sp)
            Surface(color = Color(0xFF0D1222), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("▤", color = Accent, fontSize = 24.sp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (modelSelected) modelName else "No model selected", color = Color.White, fontSize = 12.sp, maxLines = 2)
                        Text(if (modelSelected) "ফাইল নির্বাচন করা হয়েছে" else ".gguf ফাইল যোগ করুন", color = Color.Gray, fontSize = 10.sp)
                    }
                }
            }
            OutlinedButton(onClick = onPick, modifier = Modifier.fillMaxWidth()) {
                Text("＋  GGUF মডেল নির্বাচন")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onLoad, enabled = modelSelected, modifier = Modifier.weight(1f)) {
                    Text("মডেল লোড")
                }
                OutlinedButton(onClick = onUnload, enabled = modelSelected, modifier = Modifier.weight(1f)) {
                    Text("আনলোড")
                }
            }
            Text(
                "সতর্কতা: এই সংস্করণে মডেল নির্বাচন UI আছে; বাস্তবে GGUF চালাতে llama.cpp Android runtime যুক্ত করা বাকি।",
                color = Color(0xFFFFC66D), fontSize = 10.sp
            )
        }
    }
}
