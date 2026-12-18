package fr.chavignon.ateliers

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.random.Random

data class SavedActivity(
    val id: Long,
    val type: String,
    val title: String,
    val body: String,
    val date: String,
    val answer: String = ""
)

object ColoringGenerator {
    private val quotes = listOf(
        "Chaque petit effort te rapproche de ta réussite.",
        "Tu es capable de grandes choses, un pas après l'autre !",
        "Apprendre, c'est essayer encore et encore.",
        "La curiosité est le début de toutes les découvertes.",
        "Fais de ton mieux : c'est déjà beaucoup !"
    )

    fun create(seed: Int = 0): SavedActivity {
        val today = LocalDate.now()
        val month = today.monthValue
        val theme = when (month) {
            12 -> listOf("La magie de l'hiver", "Le village du Père Noël", "Les animaux sous la neige")
            1, 2 -> listOf("Les animaux de la forêt en hiver", "Les flocons rigolos", "Les sports d'hiver")
            3, 4, 5 -> listOf("Le jardin du printemps", "Les petites coccinelles", "Les fleurs et les papillons")
            6, 7, 8 -> listOf("Les vacances à la mer", "Les animaux du soleil", "Le pique-nique d'été")
            9 -> listOf("La rentrée des classes", "Mon école extraordinaire", "Les copains de la cour")
            10 -> listOf("Les citrouilles rigolotes", "Les monstres gentils", "La forêt d'automne")
            else -> listOf("Les feuilles d'automne", "Les animaux de la forêt", "Les couleurs de novembre")
        }
        val formatter = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH)
        val title = theme[Random(seed + today.dayOfYear).nextInt(theme.size)]
        val quote = quotes[Random(seed + today.dayOfMonth).nextInt(quotes.size)]
        return SavedActivity(
            id = System.currentTimeMillis(),
            type = "Coloriage",
            title = title,
            body = quote,
            date = today.format(formatter).replaceFirstChar { it.uppercase() }
        )
    }
}

enum class GameKind(val label: String) {
    WORD_CODE("Mots codés"), WORD_SEARCH("Mots mêlés"), SUDOKU("Sudoku")
}

object GameGenerator {
    private val words = listOf("SOLEIL", "ECOLE", "LAPIN", "FLEUR", "MAISON", "ETOILE", "POMME", "LIVRE")
    fun create(kind: GameKind, difficulty: String): SavedActivity {
        val date = LocalDate.now().toString()
        return when (kind) {
            GameKind.WORD_CODE -> {
                val word = words.random()
                val shift = when (difficulty) { "Facile" -> 1; "Moyen" -> 3; else -> 5 }
                val encoded = word.map { (((it - 'A' + shift) % 26) + 'A'.code).toChar() }.joinToString(" ")
                SavedActivity(System.currentTimeMillis(), kind.label, "Décode le mot secret", "Code César (+$shift) :\n$encoded\n\nRetrouve le mot d'origine.", date, word)
            }
            GameKind.WORD_SEARCH -> {
                val target = words.shuffled().take(if (difficulty == "Facile") 3 else if (difficulty == "Moyen") 5 else 7)
                val size = if (difficulty == "Facile") 8 else 10
                val grid = Array(size) { CharArray(size) { ('A'.code + Random.nextInt(26)).toChar() } }
                target.forEachIndexed { index, word ->
                    if (word.length <= size) {
                        val row = index % size
                        word.forEachIndexed { col, ch -> grid[row][col] = ch }
                    }
                }
                val body = grid.joinToString("\n") { it.joinToString(" ") } + "\n\nMots à trouver : " + target.joinToString(", ")
                SavedActivity(System.currentTimeMillis(), kind.label, "La chasse aux mots", body, date, target.joinToString(", "))
            }
            GameKind.SUDOKU -> {
                val base = arrayOf(
                    intArrayOf(1,2,3,4), intArrayOf(3,4,1,2),
                    intArrayOf(2,1,4,3), intArrayOf(4,3,2,1)
                )
                val blanks = if (difficulty == "Facile") 4 else if (difficulty == "Moyen") 7 else 10
                val puzzle = Array(4) { r -> base[r].copyOf() }
                repeat(blanks) {
                    val r = Random.nextInt(4); val c = Random.nextInt(4)
                    puzzle[r][c] = 0
                }
                val body = puzzle.joinToString("\n") { row -> row.joinToString("  ") { if (it == 0) "□" else it.toString() } } +
                    "\n\nComplète avec les chiffres 1 à 4 sans répétition par ligne ni colonne."
                val answer = base.joinToString("\n") { it.joinToString("  ") }
                SavedActivity(System.currentTimeMillis(), kind.label, "Mini sudoku 4 × 4", body, date, answer)
            }
        }
    }
}
