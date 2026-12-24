package com.school.bells

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.time.LocalDate
import java.time.LocalDateTime

class MainActivity : ComponentActivity() {
    private val notifPerm = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        ContextCompat.startForegroundService(this, android.content.Intent(this, BellForegroundService::class.java))
        setContent { AppRoot() }
    }
}

@Composable
fun AppRoot() {
    val ctx = LocalContext.current
    var themeIndex by remember { mutableIntStateOf(0) }
    val theme = Themes.list[themeIndex]

    MaterialTheme(colorScheme = darkColorScheme(background = theme.bgTop, primary = theme.accent)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom)))) {
            if (theme.name == "Космос") StarsBackground()
            if (theme.name == "Кот") CatBackground()
            MainScreen(theme, themeIndex) { themeIndex = it }
        }
    }
}

@Composable
fun StarsBackground() {
    val t = rememberInfiniteTransition(label = "stars")
    val y by t.animateFloat(0f, 1f, infiniteRepeatable(tween(12000), RepeatMode.Restart), label = "y")
    Canvas(Modifier.fillMaxSize()) {
        repeat(60) { i ->
            val x = ((i * 37) % 100) / 100f * size.width
            val yy = ((y + i * 0.13f) % 1f) * size.height
            drawCircle(Color(0x66FFFFFF), radius = 1.5f, center = Offset(x, yy))
        }
    }
}

@Composable
fun CatBackground() {
    val t = rememberInfiniteTransition(label = "cat")
    val x by t.animateFloat(0.2f, 0.8f, infiniteRepeatable(tween(8000), RepeatMode.Reverse), label = "x")
    Canvas(Modifier.fillMaxSize()) {
        val cx = size.width * x
        val cy = size.height * 0.85f
        drawCircle(Color(0x55FFB74D), radius = 60f, center = Offset(cx, cy))
    }
}

@Composable
fun MainScreen(theme: AppTheme, themeIndex: Int, onTheme: (Int) -> Unit) {
    val ctx = LocalContext.current
    var vacations by remember { mutableStateOf(VacationStore.load(ctx)) }
    var tab by remember { mutableIntStateOf(0) }
    val state = remember { BellCalculator.compute(LocalDateTime.now(), vacations) }
    val tabs = listOf("Сегодня", "Неделя", "Настройки", "Каникулы")

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Импульс", color = theme.text, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(state.label, color = theme.accent, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Text(state.info, color = theme.subText, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))

        ScrollableTabRow(selectedTabIndex = tab, containerColor = Color.Transparent, contentColor = theme.accent, edgePadding = 0.dp) {
            tabs.forEachIndexed { i, name ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(name, color = if (tab == i) theme.accent else theme.subText) })
            }
        }
        Spacer(Modifier.height(12.dp))

        when (tab) {
            0 -> TodayTab(theme, state)
            1 -> WeekTab(theme)
            2 -> SettingsTab(theme, themeIndex, onTheme)
            3 -> VacationScreen(theme, vacations) { vacations = it }
        }
    }
}

@Composable
fun TodayTab(theme: AppTheme, state: BellState) {
    val dow = LocalDate.now().dayOfWeek.value
    val lessons = ScheduleData.lessonsFor(dow)
    LazyColumn {
        items(lessons) { l ->
            val isNow = state.current?.number == l.number
            GlassCard(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Column {
                    Text("${l.number}. ${l.subject}", color = if (isNow) theme.accent else theme.text, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(2.dp))
                    Text("${l.start}–${l.end} · ${l.cabinet}", color = theme.subText, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun WeekTab(theme: AppTheme) {
    val days = listOf(1 to "Пн", 2 to "Вт", 3 to "Ср", 4 to "Чт", 5 to "Пт")
    LazyColumn {
        days.forEach { (dow, name) ->
            item {
                Text(name, color = theme.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
            }
            val lessons = ScheduleData.lessonsFor(dow)
            items(lessons) { l ->
                GlassCard(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column {
                        Text("${l.number}. ${l.subject}", color = theme.text, fontSize = 15.sp)
                        Text("${l.start}–${l.end}", color = theme.subText, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsTab(theme: AppTheme, themeIndex: Int, onTheme: (Int) -> Unit) {
    Column {
        Text("Тема оформления", color = theme.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Themes.list.forEachIndexed { i, t ->
            val selected = i == themeIndex
            GlassCard(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(t.name, color = if (selected) theme.accent else theme.text, modifier = Modifier.weight(1f))
                    if (selected) Text("✓", color = theme.accent)
                    TextButton(onClick = { onTheme(i) }) { Text("Выбрать") }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Акцентный цвет", color = theme.subText, fontSize = 13.sp)
    }
}

@Composable
fun VacationScreen(theme: AppTheme, list: List<Pair<LocalDate, LocalDate>>, onChange: (List<Pair<LocalDate, LocalDate>>) -> Unit) {
    val ctx = LocalContext.current
    var start by remember { mutableStateOf("") }
    var end by remember { mutableStateOf("") }

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(start, { start = it }, label = { Text("С (ГГГГ-ММ-ДД)") }, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            OutlinedTextField(end, { end = it }, label = { Text("По") }, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            try {
                val s = LocalDate.parse(start)
                val e = LocalDate.parse(end)
                if (!e.isBefore(s)) {
                    val updated = list + (s to e)
                    VacationStore.save(ctx, updated)
                    onChange(updated)
                    start = ""; end = ""
                }
            } catch (_: Exception) {}
        }) { Text("Добавить") }

        Spacer(Modifier.height(12.dp))
        LazyColumn {
            items(list) { v ->
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${v.first} — ${v.second}", color = theme.text, modifier = Modifier.weight(1f))
                    TextButton(onClick = {
                        val updated = list - v
                        VacationStore.save(ctx, updated)
                        onChange(updated)
                    }) { Text("Удалить") }
                }
            }
        }
    }
}
