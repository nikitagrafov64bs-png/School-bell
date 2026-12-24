package com.school.bells

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen()
                }
            }
        }
    }
}

@Composable
fun MainScreen() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var vacations by remember { mutableStateOf(VacationStore.load(ctx)) }
    var tab by remember { mutableStateOf(0) }
    val state = remember { BellCalculator.compute(LocalDateTime.now(), vacations) }

    Column(Modifier.padding(16.dp)) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Сегодня") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Каникулы") })
        }
        Spacer(Modifier.height(12.dp))

        if (tab == 0) {
            Text(state.label, style = MaterialTheme.typography.headlineSmall)
            Text(state.info)
            Spacer(Modifier.height(8.dp))
            val dow = LocalDate.now().dayOfWeek.value
            val lessons = ScheduleData.lessonsFor(dow)
            LazyColumn {
                items(lessons) { l ->
                    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(Modifier.padding(10.dp)) {
                            Text("${l.number}. ${l.subject}", style = MaterialTheme.typography.titleMedium)
                            Text("${l.start}–${l.end} · ${l.cabinet}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        } else {
            VacationScreen(vacations) { vacations = it }
        }
    }
}

@Composable
fun VacationScreen(list: List<Pair<LocalDate, LocalDate>>, onChange: (List<Pair<LocalDate, LocalDate>>) -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var start by remember { mutableStateOf("") }
    var end by remember { mutableStateOf("") }

    Column {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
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
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text("${v.first} — ${v.second}", Modifier.weight(1f))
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
