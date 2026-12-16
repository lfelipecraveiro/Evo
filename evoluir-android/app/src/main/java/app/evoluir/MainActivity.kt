package app.evoluir

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.LocalTime

private val Deep = Color(0xFF142D26)
private val Green = Color(0xFFA3D977)
private val Gold = Color(0xFFF2B85B)
private val Blue = Color(0xFF5279B8)
private val Paper = Color(0xFFF4F2EA)
private val Graphite = Color(0xFF202923)
private val DarkCard = Color(0xFF2B362F)

private val Light = lightColorScheme(
    primary = Deep, onPrimary = Paper, primaryContainer = Green, onPrimaryContainer = Deep,
    secondaryContainer = Green, onSecondaryContainer = Deep, background = Paper, onBackground = Graphite,
    surface = Paper, onSurface = Graphite, onSurfaceVariant = Graphite, surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White, surfaceContainerHighest = Color.White, error = Color(0xFFA63D32))

private val Dark = darkColorScheme(
    primary = Green, onPrimary = Deep, primaryContainer = Green, onPrimaryContainer = Deep,
    secondaryContainer = Green, onSecondaryContainer = Deep, background = Graphite, onBackground = Paper,
    surface = Graphite, onSurface = Paper, onSurfaceVariant = Paper, surfaceContainer = DarkCard,
    surfaceContainerHigh = DarkCard, surfaceContainerHighest = DarkCard, error = Color(0xFFFFB4A8))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = Store(this)
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light) { App(store) }
        }
    }
}

@Composable
private fun App(store: Store) {
    var habits by remember { mutableStateOf(store.load()) }
    var tab by rememberSaveable { mutableStateOf(0) }
    var low by rememberSaveable { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Habit?>(null) }
    val today = LocalDate.now()
    val day = today.toString()
    val counts = perDay(habits)

    fun update(h: Habit) {
        habits = if (habits.any { it.id == h.id }) habits.map { if (it.id == h.id) h else it } else habits + h
        store.save(habits)
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                listOf("☀️" to "Hoje", "📈" to "Evolução").forEachIndexed { i, (icon, label) ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i },
                        icon = { Text(icon) }, label = { Text(label) })
                }
            }
        },
        floatingActionButton = {
            if (tab == 0) ExtendedFloatingActionButton(
                onClick = { editing = Habit(System.currentTimeMillis(), "", 0, "") }
            ) { Text("Novo hábito") }
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Hero(xp(habits), streak(counts.keys, today)) }
            if (tab == 0) {
                val (paused, active) = habits.partition { it.paused }
                item {
                    val done = counts[day] ?: 0
                    Text(if (done >= 3) "Missão do dia concluída: +30 XP" else "Missão do dia: conclua 3 hábitos ($done/3)",
                        fontWeight = FontWeight.SemiBold)
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Modo baixa energia (versões mínimas)", Modifier.weight(1f))
                        Switch(checked = low, onCheckedChange = { low = it })
                    }
                }
                if (active.isEmpty()) item { Text("Crie um hábito para começar sua jornada.") }
                items(active, key = { it.id }) { h ->
                    Card(Modifier.fillMaxWidth().clickable { editing = h }) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(h.name, fontWeight = FontWeight.SemiBold)
                                Text(if (low && h.minimum.isNotBlank()) "Mínimo: ${h.minimum}" else AREAS[h.area],
                                    style = MaterialTheme.typography.bodySmall)
                            }
                            if (day in h.log) Button(onClick = { update(toggle(h, day, low)) },
                                colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Deep)
                            ) { Text("✓ Feito") }
                            else OutlinedButton(onClick = { update(toggle(h, day, low)) }) { Text("Concluir") }
                        }
                    }
                }
                if (paused.isNotEmpty()) item { Text("Pausados") }
                items(paused, key = { it.id }) { h -> TextButton(onClick = { editing = h }) { Text(h.name) } }
            } else {
                item { Week(counts, today) }
                item { Text("Conclusões por área (30 dias)", fontWeight = FontWeight.SemiBold) }
                val since = today.minusDays(29).toString()
                items(AREAS.indices.toList()) { area ->
                    val n = habits.filter { it.area == area }.sumOf { h -> h.log.keys.count { it >= since } }
                    if (n > 0) Text("${AREAS[area]}: $n")
                }
                item { Text("Conquistas", fontWeight = FontWeight.SemiBold) }
                val total = counts.values.sum()
                val areas = habits.filter { it.log.isNotEmpty() }.map { it.area }.distinct().size
                val gentle = habits.any { true in it.log.values }
                items(listOf(
                    Triple("Primeiro passo", "Conclua 1 hábito", total >= 1),
                    Triple("Sete dias", "7 dias ativos", counts.size >= 7),
                    Triple("Explorador", "Atue em 3 áreas", areas >= 3),
                    Triple("Cem ações", "100 conclusões", total >= 100),
                    Triple("Longa jornada", "100 dias ativos", counts.size >= 100),
                    Triple(if (gentle) "Gentileza consigo" else "Conquista oculta",
                        if (gentle) "Fez o mínimo em um dia difícil" else "???", gentle)
                )) { (title, goal, unlocked) ->
                    Text("${if (unlocked) "🏅" else "🔒"} $title: $goal")
                }
            }
        }
    }

    editing?.let { h ->
        Editor(h, isNew = habits.none { it.id == h.id },
            onSave = { update(it); editing = null }, onClose = { editing = null })
    }
}

@Composable
private fun Hero(total: Int, streak: Int) {
    val (level, into, need) = level(total)
    val hour = LocalTime.now().hour
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Deep, contentColor = Paper)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (hour < 12) "Bom dia" else if (hour < 18) "Boa tarde" else "Boa noite")
            Text("Nível $level", style = MaterialTheme.typography.headlineLarge, color = Gold)
            LinearProgressIndicator(progress = { into.toFloat() / need },
                modifier = Modifier.fillMaxWidth().height(8.dp), color = Green, trackColor = DarkCard)
            Text("$into de $need XP para o próximo nível. Total: $total XP")
            Text("Sequência: $streak ${if (streak == 1) "dia ativo" else "dias ativos"}")
        }
    }
}

@Composable
private fun Week(counts: Map<String, Int>, today: LocalDate) {
    val days = (6L downTo 0L).map { today.minusDays(it) }
    val max = days.maxOf { counts[it.toString()] ?: 0 }.coerceAtLeast(1)
    Column {
        Text("Últimos 7 dias", fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth().height(130.dp), horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom) {
            days.forEach { d ->
                val n = counts[d.toString()] ?: 0
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$n")
                    Box(Modifier.width(24.dp).height((4 + 72 * n / max).dp).background(Blue))
                    Text("${d.dayOfMonth}")
                }
            }
        }
    }
}

@Composable
private fun Editor(h: Habit, isNew: Boolean, onSave: (Habit) -> Unit, onClose: () -> Unit) {
    var name by remember(h.id) { mutableStateOf(h.name) }
    var minimum by remember(h.id) { mutableStateOf(h.minimum) }
    var area by remember(h.id) { mutableStateOf(h.area) }
    fun result() = h.copy(name = name.trim(), minimum = minimum.trim(), area = area)
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(if (isNew) "Novo hábito" else "Editar hábito") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it.take(60) }, label = { Text("Nome") }, singleLine = true)
                OutlinedTextField(minimum, { minimum = it.take(60) }, label = { Text("Versão mínima (ex.: 5 min)") }, singleLine = true)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AREAS.forEachIndexed { i, label ->
                        FilterChip(selected = area == i, onClick = { area = i }, label = { Text(label) })
                    }
                }
            }
        },
        confirmButton = { TextButton(enabled = name.isNotBlank(), onClick = { onSave(result()) }) { Text("Salvar") } },
        dismissButton = {
            Row {
                if (!isNew) TextButton(enabled = name.isNotBlank(), onClick = { onSave(result().copy(paused = !h.paused)) }) {
                    Text(if (h.paused) "Retomar" else "Pausar")
                }
                TextButton(onClick = onClose) { Text("Cancelar") }
            }
        }
    )
}
