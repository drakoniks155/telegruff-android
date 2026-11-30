package ru.telegruff.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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

private val Ink = Color(0xFF090A0C)
private val Panel = Color(0xFF15171B)
private val Orange = Color(0xFFFF7A1A)
private val Muted = Color(0xFF92969F)

data class Chat(val name: String, val message: String, val time: String, val initials: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TelegruffApp() }
    }
}

@Composable
fun TelegruffApp() {
    var selectedTab by remember { mutableStateOf(0) }
    var openedChat by remember { mutableStateOf<Chat?>(null) }
    val chats = remember {
        listOf(
            Chat("Данил", "да, давай вечером созвонимся", "12:41", "Д"),
            Chat("Софа", "отправила фотографию", "11:58", "С"),
            Chat("Таня", "хорошо, договорились", "Вчера", "Т"),
            Chat("Избранное", "Заметки и сохранённые сообщения", "Пн", "★")
        )
    }
    MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Panel, primary = Orange, onBackground = Color.White, onSurface = Color.White)) {
        Surface(Modifier.fillMaxSize(), color = Ink) {
            if (openedChat != null) ChatScreen(openedChat!!, onBack = { openedChat = null })
            else Column(Modifier.fillMaxSize()) {
                Header()
                when (selectedTab) {
                    0 -> ChatsScreen(chats) { openedChat = it }
                    1 -> EmptyScreen("Группы", "Общайся сразу с несколькими людьми")
                    2 -> EmptyScreen("Звонки", "Здесь будут твои звонки")
                    else -> ProfileScreen()
                }
                NavigationBar(containerColor = Panel, contentColor = Orange) {
                    val tabs = listOf(Triple("Чаты", Icons.Default.Chat, 0), Triple("Группы", Icons.Default.Groups, 1), Triple("Звонки", Icons.Default.Call, 2), Triple("Профиль", Icons.Default.Person, 3))
                    tabs.forEach { (label, icon, index) ->
                        NavigationBarItem(selected = selectedTab == index, onClick = { selectedTab = index },
                            icon = { Icon(icon, contentDescription = label) }, label = { Text(label, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Orange, selectedTextColor = Orange, indicatorColor = Orange.copy(alpha = .14f), unselectedIconColor = Muted, unselectedTextColor = Muted))
                    }
                }
            }
        }
    }
}

@Composable
fun Header() {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).background(Orange, CircleShape), contentAlignment = Alignment.Center) { Text("T", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Black) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Telegruff", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Связь без границ", color = Muted, fontSize = 12.sp)
        }
        IconButton(onClick = {}) { Icon(Icons.Default.Edit, "Новое сообщение", tint = Orange) }
    }
}

@Composable
fun ChatsScreen(chats: List<Chat>, onChatClick: (Chat) -> Unit) {
    var search by remember { mutableStateOf("") }
    OutlinedTextField(value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text("Поиск по чатам", color = Muted) }, leadingIcon = { Icon(Icons.Default.Search, null, tint = Muted) }, singleLine = true,
        shape = RoundedCornerShape(18.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Orange, unfocusedBorderColor = Panel, focusedContainerColor = Panel, unfocusedContainerColor = Panel))
    LazyColumn(Modifier.weight(1f)) {
        items(chats.filter { it.name.contains(search, ignoreCase = true) }) { chat ->
            Row(Modifier.fillMaxWidth().clickable { onChatClick(chat) }.padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(52.dp).background(Orange.copy(alpha = .18f), CircleShape), contentAlignment = Alignment.Center) {
                    Text(chat.initials, color = Orange, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text(chat.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text(chat.message, color = Muted, fontSize = 13.sp, maxLines = 1)
                }
                Text(chat.time, color = Muted, fontSize = 11.sp)
            }
            HorizontalDivider(color = Panel, thickness = 1.dp)
        }
    }
}

@Composable
fun ChatScreen(chat: Chat, onBack: () -> Unit) {
    var message by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(listOf<String>()) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(Panel).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Назад", tint = Orange) }
            Column { Text(chat.name, fontWeight = FontWeight.Bold); Text("профиль собеседника", color = Muted, fontSize = 11.sp) }
        }
        Column(Modifier.weight(1f).fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.Bottom) {
            Text("Это начало вашей переписки", color = Muted, modifier = Modifier.align(Alignment.CenterHorizontally))
            sent.forEach { Text(it, modifier = Modifier.align(Alignment.End).padding(top = 8.dp).background(Orange, RoundedCornerShape(16.dp)).padding(12.dp), color = Ink) }
        }
        Row(Modifier.fillMaxWidth().background(Panel).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = message, onValueChange = { message = it }, modifier = Modifier.weight(1f), placeholder = { Text("Сообщение…", color = Muted) }, singleLine = true,
                shape = RoundedCornerShape(22.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Orange, unfocusedBorderColor = Color.Transparent, focusedContainerColor = Ink, unfocusedContainerColor = Ink))
            IconButton(onClick = { if (message.isNotBlank()) { sent = sent + message.trim(); message = "" } }) { Icon(Icons.Default.Send, "Отправить", tint = Orange) }
        }
    }
}

@Composable
fun EmptyScreen(title: String, subtitle: String) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.Forum, null, tint = Orange, modifier = Modifier.size(54.dp))
        Spacer(Modifier.height(14.dp)); Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold); Text(subtitle, color = Muted)
    }
}

@Composable
fun ProfileScreen() {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(28.dp))
        Box(Modifier.size(88.dp).background(Orange.copy(alpha = .18f), CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, null, tint = Orange, modifier = Modifier.size(48.dp)) }
        Spacer(Modifier.height(16.dp)); Text("Твой профиль", fontSize = 22.sp, fontWeight = FontWeight.Bold); Text("@username", color = Muted)
        Spacer(Modifier.height(24.dp)); Text("Настройки профиля появятся в следующей версии.", color = Muted)
    }
}
