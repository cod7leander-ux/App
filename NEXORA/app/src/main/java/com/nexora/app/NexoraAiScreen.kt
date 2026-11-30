package com.nexora.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexora.app.ai.AiTaskRecord
import com.nexora.app.ai.AiWorkspaceSnapshot
import com.nexora.app.ai.OfflineNexoraAssistant

private data class ChatLine(val text: String, val fromUser: Boolean)

@Composable
fun NexoraAiScreen(tasks: List<AiTaskRecord>) {
    val assistant = remember { OfflineNexoraAssistant() }
    val messages = remember {
        mutableStateListOf(
            ChatLine("سلام! من دستیار آفلاین NEXORA هستم. فعلاً می‌تونم درباره وظایف ذخیره‌شده‌ات جواب بدم.", false)
        )
    }
    var draft by remember { mutableStateOf("") }

    Column(Modifier.fillMaxWidth().heightIn(min = 520.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Color(0xFF35235C), shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = "NEXORA AI", tint = Color(0xFFC6AEFF), modifier = Modifier.padding(12.dp).size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("NEXORA AI", color = Color(0xFFF7F4FF), fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("Offline assistant · Local task data", color = Color(0xFF9690A8), fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("این نسخه بدون اینترنت کار می‌کند و فقط از اطلاعاتی استفاده می‌کند که همین صفحه به آن می‌دهد. فعلاً پاسخ‌ها قانون‌محورند، نه خروجی یک مدل زبانی بزرگ.", color = Color(0xFF9690A8), fontSize = 12.sp, lineHeight = 19.sp)
        Spacer(Modifier.height(16.dp))
        LazyColumn(
            modifier = Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(min = 230.dp, max = 420.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { line ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (line.fromUser) Arrangement.End else Arrangement.Start) {
                    Surface(
                        color = if (line.fromUser) Color(0xFF493276) else Color(0xFF171426),
                        shape = RoundedCornerShape(17.dp),
                        modifier = Modifier.widthIn(max = 300.dp)
                    ) {
                        Text(line.text, color = Color(0xFFF7F4FF), fontSize = 13.sp, lineHeight = 20.sp, modifier = Modifier.padding(13.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("از وظایفت بپرس...") },
                shape = RoundedCornerShape(18.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    val question = draft.trim()
                    if (question.isNotEmpty()) {
                        messages.add(ChatLine(question, true))
                        messages.add(ChatLine(assistant.reply(question, AiWorkspaceSnapshot(tasks)).text, false))
                        draft = ""
                    }
                })
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    val question = draft.trim()
                    if (question.isNotEmpty()) {
                        messages.add(ChatLine(question, true))
                        messages.add(ChatLine(assistant.reply(question, AiWorkspaceSnapshot(tasks)).text, false))
                        draft = ""
                    }
                },
                enabled = draft.isNotBlank(),
                modifier = Modifier.background(Color(0xFF493276), RoundedCornerShape(16.dp))
            ) {
                Icon(Icons.Rounded.Send, contentDescription = "Send", tint = Color(0xFFF7F4FF))
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("پیشنهاد: «چند کار باقی مونده؟» یا «کدوم کارها انجام شدن؟»", color = Color(0xFF9690A8), fontSize = 10.sp)
    }
}
