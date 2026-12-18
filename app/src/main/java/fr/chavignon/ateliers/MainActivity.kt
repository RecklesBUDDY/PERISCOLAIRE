package fr.chavignon.ateliers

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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Cream = Color(0xFFFFF8EE)
private val Ink = Color(0xFF3F3A36)
private val Coral = Color(0xFFE99B78)
private val Sage = Color(0xFF8DAE9A)
private val Blue = Color(0xFF91A9C9)
private val Lilac = Color(0xFFB5A0C9)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val historyStore = HistoryStore(this)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF567B69),
                    secondary = Coral,
                    background = Cream,
                    surface = Color.White
                )
            ) {
                AtelierApp(
                    historyStore = historyStore,
                    onShare = { item -> PdfSharing.share(this, item) }
                )
            }
        }
    }
}

private enum class Page(val label: String) {
    HOME("Accueil"), COLORING("Coloriage"), GAMES("Jeux"), HISTORY("Historique"), DIPLOMA("Diplômes")
}

@Composable
private fun AtelierApp(historyStore: HistoryStore, onShare: (SavedActivity) -> Unit) {
    var page by remember { mutableStateOf(Page.HOME) }
    var selectedGame by remember { mutableStateOf(GameKind.WORD_CODE) }
    var difficulty by remember { mutableStateOf("Facile") }
    var refresh by remember { mutableIntStateOf(0) }
    var history by remember { mutableStateOf(historyStore.load()) }
    var studentName by remember { mutableStateOf("") }
    var diplomaTitle by remember { mutableStateOf("Diplôme de la persévérance") }

    fun save(item: SavedActivity) {
        historyStore.add(item)
        history = historyStore.load()
    }

    Scaffold(
        containerColor = Cream,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val entries = listOf(
                    Page.HOME to Icons.Default.Home,
                    Page.COLORING to Icons.Default.Palette,
                    Page.GAMES to Icons.Default.Extension,
                    Page.HISTORY to Icons.Default.History,
                    Page.DIPLOMA to Icons.Default.EmojiEvents
                )
                entries.forEach { (entry, icon) ->
                    NavigationBarItem(
                        selected = page == entry,
                        onClick = { page = entry },
                        icon = { Icon(icon, contentDescription = entry.label) },
                        label = { Text(entry.label, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)
        ) {
            Spacer(Modifier.height(18.dp))
            Text("LES ATELIERS", color = Sage, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("de Chavignon", color = Ink, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(14.dp))

            when (page) {
                Page.HOME -> HomeScreen(
                    onColoring = { page = Page.COLORING },
                    onGames = { page = Page.GAMES },
                    onHistory = { page = Page.HISTORY },
                    onDiploma = { page = Page.DIPLOMA }
                )
                Page.COLORING -> ColoringScreen(
                    refresh = refresh,
                    onNew = {
                        refresh++
                        val item = ColoringGenerator.create(refresh)
                        save(item)
                    },
                    onShare = {
                        val item = ColoringGenerator.create(refresh)
                        onShare(item)
                    }
                )
                Page.GAMES -> GamesScreen(
                    selectedGame = selectedGame,
                    onGame = { selectedGame = it },
                    difficulty = difficulty,
                    onDifficulty = { difficulty = it },
                    onGenerate = { item -> save(item) },
                    onShare = { item -> onShare(item) }
                )
                Page.HISTORY -> HistoryScreen(history = history, onShare = onShare)
                Page.DIPLOMA -> DiplomaScreen(
                    name = studentName,
                    onName = { studentName = it },
                    title = diplomaTitle,
                    onTitle = { diplomaTitle = it },
                    onCreate = {
                        onShare(SavedActivity(
                            id = System.currentTimeMillis(),
                            type = "Diplôme",
                            title = diplomaTitle,
                            body = "Félicitations à $studentName pour ses efforts et sa réussite !",
                            date = LocalDate.now().toString()
                        ))
                    }
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(onColoring: () -> Unit, onGames: () -> Unit, onHistory: () -> Unit, onDiploma: () -> Unit) {
    val today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH))
    Text(today.replaceFirstChar { it.uppercase() }, color = Ink.copy(alpha = .65f))
    Spacer(Modifier.height(12.dp))
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE9D8)), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(20.dp)) {
            Text("Bonjour les artistes ! ☀️", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(6.dp))
            Text("Aujourd'hui, on apprend en s'amusant.", color = Ink.copy(alpha = .8f))
            Spacer(Modifier.height(12.dp))
            Text("« Chaque petit effort te rapproche de ta réussite. »", color = Ink, fontWeight = FontWeight.Medium)
        }
    }
    Spacer(Modifier.height(16.dp))
    Text("Que souhaites-tu faire ?", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
    Spacer(Modifier.height(10.dp))
    FeatureCard("🎨", "Le coloriage du jour", "Une nouvelle création à découvrir", Coral, onColoring)
    FeatureCard("🧩", "Les jeux éducatifs", "Mots codés, mots mêlés et sudokus", Sage, onGames)
    FeatureCard("🏆", "Les diplômes", "Féliciter les réussites", Lilac, onDiploma)
    FeatureCard("📚", "L'historique", "Retrouver les activités précédentes", Blue, onHistory)
}

@Composable
private fun FeatureCard(emoji: String, title: String, subtitle: String, tint: Color, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).background(tint.copy(alpha = .18f), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                Text(emoji, fontSize = 25.sp)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = Ink)
                Text(subtitle, fontSize = 12.sp, color = Ink.copy(alpha = .6f))
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Ink.copy(alpha = .5f))
        }
    }
}

@Composable
private fun ColoringScreen(refresh: Int, onNew: () -> Unit, onShare: () -> Unit) {
    val item = remember(refresh) { ColoringGenerator.create(refresh) }
    SectionTitle("Le coloriage du jour", "Une activité à imprimer et à partager.")
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(item.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text(item.date, color = Ink.copy(alpha = .6f), fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            ColoringPreview(theme = item.title)
            Spacer(Modifier.height(12.dp))
            Text(item.body, color = Ink, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            Text("Périscolaire de CHAVIGNON", color = Sage, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
    }
    Spacer(Modifier.height(12.dp))
    Button(onClick = onNew, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Default.Refresh, contentDescription = null)
        Spacer(Modifier.width(8.dp)); Text("Changer le coloriage")
    }
    OutlinedButton(onClick = onShare, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Default.Share, contentDescription = null)
        Spacer(Modifier.width(8.dp)); Text("Partager / envoyer par mail")
    }
}

@Composable
private fun ColoringPreview(theme: String) {
    // Prototype visuel : l'export PDF reprend le thème et le texte.
    Box(
        Modifier.fillMaxWidth().height(245.dp)
            .background(Color(0xFFFFFEFC), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("✿     ☆     ✿", fontSize = 35.sp, color = Ink)
            Text("COLORIAGE", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Ink)
            Text(theme.uppercase(), fontSize = 13.sp, color = Ink)
            Text("☼   ♡   ❀   ♡   ☼", fontSize = 38.sp, color = Ink)
            Text("À toi de mettre de la couleur !", color = Ink, fontSize = 12.sp)
        }
    }
}

@Composable
private fun GamesScreen(
    selectedGame: GameKind,
    onGame: (GameKind) -> Unit,
    difficulty: String,
    onDifficulty: (String) -> Unit,
    onGenerate: (SavedActivity) -> Unit,
    onShare: (SavedActivity) -> Unit
) {
    SectionTitle("Les jeux éducatifs", "Choisis une activité et son niveau.")
    var generated by remember { mutableStateOf<SavedActivity?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GameKind.entries.forEach { game ->
            FilterChip(
                selected = selectedGame == game,
                onClick = { onGame(game); generated = null },
                label = { Text(game.label) }
            )
        }
    }
    Spacer(Modifier.height(8.dp))
    Text("Difficulté", fontWeight = FontWeight.Bold, color = Ink)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Facile", "Moyen", "Difficile").forEach {
            FilterChip(selected = difficulty == it, onClick = { onDifficulty(it); generated = null }, label = { Text(it) })
        }
    }
    Spacer(Modifier.height(10.dp))
    Button(onClick = {
        val item = GameGenerator.create(selectedGame, difficulty)
        generated = item
        onGenerate(item)
    }, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Default.AutoAwesome, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Générer une activité")
    }
    generated?.let { result ->
        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp)) {
                Text(result.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(8.dp))
                Text(result.body)
                Spacer(Modifier.height(8.dp))
                Text("Correction : ${result.answer}", color = Sage, fontWeight = FontWeight.Bold)
                TextButton(onClick = { onShare(result) }) { Text("Partager cette fiche") }
            }
        }
    } ?: Text("La fiche générée apparaîtra ici.", color = Ink.copy(alpha = .6f))
}

@Composable
private fun HistoryScreen(history: List<SavedActivity>, onShare: (SavedActivity) -> Unit) {
    SectionTitle("L'historique", "Les activités déjà créées restent disponibles sur cet appareil.")
    if (history.isEmpty()) {
        Text("Aucune activité pour le moment. Génère un coloriage ou un jeu pour commencer !", color = Ink.copy(alpha = .65f))
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(history.reversed()) { item ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(item.title, fontWeight = FontWeight.Bold, color = Ink)
                            Text("${item.type} • ${item.date}", fontSize = 12.sp, color = Ink.copy(alpha = .6f))
                        }
                        IconButton(onClick = { onShare(item) }) { Icon(Icons.Default.Share, contentDescription = "Partager") }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiplomaScreen(name: String, onName: (String) -> Unit, title: String, onTitle: (String) -> Unit, onCreate: () -> Unit) {
    SectionTitle("Les diplômes", "Un petit mot qui fait plaisir et encourage les efforts.")
    OutlinedTextField(value = name, onValueChange = onName, label = { Text("Prénom de l'enfant") }, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(10.dp))
    OutlinedTextField(value = title, onValueChange = onTitle, label = { Text("Titre du diplôme") }, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(14.dp))
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE9D8)), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🏆", fontSize = 42.sp)
            Text("DIPLÔME", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Ink)
            Text(title, fontWeight = FontWeight.Bold, color = Ink)
            Text(name.ifBlank { "Prénom de l'enfant" }, fontSize = 22.sp, color = Ink)
            Text("Périscolaire de CHAVIGNON", color = Sage, fontWeight = FontWeight.Bold)
        }
    }
    Spacer(Modifier.height(12.dp))
    Button(onClick = onCreate, enabled = name.isNotBlank() && title.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Default.PictureAsPdf, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Créer et partager le diplôme")
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Text(title, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
    Text(subtitle, color = Ink.copy(alpha = .62f), fontSize = 13.sp)
    Spacer(Modifier.height(14.dp))
}
