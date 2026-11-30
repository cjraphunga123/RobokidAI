package com.robokid.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val gameBlue = Color(0xFF123B72)
private val gameGreen = Color(0xFF16845B)

@Composable
fun GamesCentre() {
    var game by rememberSaveable { mutableStateOf("") }
    var ageBand by rememberSaveable { mutableStateOf("4–6") }
    var stars by rememberSaveable { mutableIntStateOf(0) }
    val games = listOf(
        "🔤  Letters and words", "🔢  Maths challenge", "🧠  Memory match",
        "🧩  Shape finder", "🐠  Fish catch", "🏎️  Little car race", "🎨  Colouring",
        "🧩  Jigsaw puzzle", "🦁  Animal explorer", "🎵  Rhythm and music",
        "🔠  Spelling challenge", "🧮  Maths levels"
    )
    Column(Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(24.dp))
        Text("🎮 RoboKid Games Centre", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = gameBlue)
        Text("Twelve playful activities. Learn, explore and have fun!", color = Color(0xFF52677F), fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        Text("Choose your age group", color = gameBlue, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("4–6", "7–9", "10–12").forEach { band ->
                FilterChip(selected = ageBand == band, onClick = { ageBand = band }, label = { Text(band) })
            }
        }
        Text("⭐ Stars earned: $stars", color = gameGreen, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        if (game.isEmpty()) {
            games.forEachIndexed { index, label ->
                OutlinedButton(onClick = { game = listOf("Letters", "Maths", "Memory", "Shapes", "Fish", "Cars", "Colour", "Puzzle", "Animals", "Rhythm", "Spelling", "AdvancedMaths")[index] }, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                    Text(label, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                }
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(game + " game", fontWeight = FontWeight.Bold, color = gameBlue, fontSize = 19.sp)
                TextButton(onClick = { game = "" }) { Text("All games") }
            }
            when (game) {
                "Letters" -> LetterGame()
                "Maths" -> MathsGame()
                "Memory" -> MemoryGame { stars++ }
                "Shapes" -> ShapeGame()
                "Fish" -> FishGame()
                "Cars" -> CarGame()
                "Colour" -> ColourGame()
                "Puzzle" -> JigsawGame(ageBand) { stars++ }
                "Animals" -> AnimalGame(ageBand) { stars++ }
                "Rhythm" -> RhythmGame { stars++ }
                "Spelling" -> SpellingGame(ageBand) { stars++ }
                "AdvancedMaths" -> AdvancedMathsGame(ageBand) { stars++ }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("No public chat, advertisements or in-game purchases.", fontSize = 11.sp, color = Color(0xFF64748B), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun LetterGame() {
    val prompts = listOf("Which letter starts APPLE?", "Which letter starts SUN?", "Which letter starts DOG?")
    val answers = listOf("A", "S", "D")
    val choices = listOf(listOf("A", "B", "C"), listOf("M", "S", "T"), listOf("D", "G", "O"))
    var round by rememberSaveable { mutableIntStateOf(0) }
    var feedback by rememberSaveable { mutableStateOf("") }
    Text(prompts[round % 3], color = gameBlue, fontSize = 17.sp)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        choices[round % 3].forEach { item -> Button(onClick = { feedback = if (item == answers[round % 3]) "Correct! Great letter spotting! ⭐" else "Good try. Look at the first letter again." }) { Text(item, fontSize = 20.sp) } }
    }
    Text(feedback, color = gameGreen)
    OutlinedButton(onClick = { round++; feedback = "" }) { Text("Next letter") }
}

@Composable
private fun MathsGame() {
    val sums = listOf("2 + 3 = ?", "7 - 4 = ?", "3 + 4 = ?", "10 - 5 = ?")
    val answers = listOf("5", "3", "7", "5")
    val choices = listOf(listOf("4", "5", "6"), listOf("2", "3", "4"), listOf("6", "7", "8"), listOf("3", "5", "6"))
    var round by rememberSaveable { mutableIntStateOf(0) }
    var feedback by rememberSaveable { mutableStateOf("") }
    Text(sums[round % 4], fontSize = 24.sp, color = gameBlue, fontWeight = FontWeight.Bold)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        choices[round % 4].forEach { item -> Button(onClick = { feedback = if (item == answers[round % 4]) "That's right! ⭐" else "Keep trying. You can do it!" }) { Text(item, fontSize = 18.sp) } }
    }
    Text(feedback, color = gameGreen)
    OutlinedButton(onClick = { round++; feedback = "" }) { Text("Next question") }
}

@Composable
private fun MemoryGame(onStar: () -> Unit) {
    val animals = remember { listOf("🐶", "🐱", "🐸", "🦁", "🐱", "🐶", "🦁", "🐸").shuffled() }
    val opened = remember { mutableStateListOf<Int>() }
    val matched = remember { mutableStateListOf<Int>() }
    LaunchedEffect(opened.size) {
        if (opened.size == 2) {
            val isPair = animals[opened[0]] == animals[opened[1]]
            if (!isPair) delay(850)
            if (isPair) onStar()
            opened.clear()
        }
    }
    Text("Tap two cards to find matching animals.", color = gameBlue)
    LazyVerticalGrid(columns = GridCells.Fixed(4), modifier = Modifier.fillMaxWidth().height(180.dp), userScrollEnabled = false) {
        itemsIndexed(animals) { index, animal ->
            val visible = index in opened || index in matched
            Button(onClick = {
                if (!visible && opened.size < 2) {
                    opened.add(index)
                    if (opened.size == 2 && animals[opened[0]] == animals[opened[1]]) {
                        matched.addAll(opened)
                    }
                }
            }, enabled = !visible, modifier = Modifier.padding(3.dp).size(62.dp)) {
                Text(if (visible) animal else "❔", fontSize = 21.sp)
            }
        }
    }
    if (matched.size == animals.size) Text("Amazing! You found every pair! ⭐", color = gameGreen, fontWeight = FontWeight.Bold)
    OutlinedButton(onClick = { opened.clear(); matched.clear() }) { Text("Play again") }
}

@Composable
private fun ShapeGame() {
    val prompts = listOf("Find the circle", "Find the star", "Find the triangle")
    val answers = listOf("⚪", "⭐", "🔺")
    val choices = listOf(listOf("⚪", "🔺", "🟦"), listOf("❤️", "⭐", "🔶"), listOf("🟢", "🔺", "🟪"))
    var round by rememberSaveable { mutableIntStateOf(0) }
    var feedback by rememberSaveable { mutableStateOf("") }
    Text(prompts[round % 3], fontSize = 18.sp, color = gameBlue)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        choices[round % 3].forEach { item -> Button(onClick = { feedback = if (item == answers[round % 3]) "You found it! ⭐" else "Try another shape." }) { Text(item, fontSize = 24.sp) } }
    }
    Text(feedback, color = gameGreen)
    OutlinedButton(onClick = { round++; feedback = "" }) { Text("Next shape") }
}

@Composable
private fun FishGame() {
    var caught by rememberSaveable { mutableIntStateOf(0) }
    Text("Tap the friendly fish. Catch five to win!", color = gameBlue)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("🐠", "🐟", "🐡").forEach { fish -> Button(onClick = { if (caught < 5) caught++ }) { Text(fish, fontSize = 25.sp) } }
    }
    Text("Fish caught: " + caught + " / 5", fontWeight = FontWeight.Bold, color = gameBlue)
    Text(if (caught == 5) "You did it! Five fish caught! ⭐" else "Keep fishing!", color = gameGreen)
    OutlinedButton(onClick = { caught = 0 }) { Text("Start again") }
}

@Composable
private fun CarGame() {
    var lane by rememberSaveable { mutableIntStateOf(1) }
    var obstacle by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    Text("Choose a lane, then drive forward. Avoid the road cone!", color = gameBlue)
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
        (0..2).forEach { index ->
            Button(onClick = { lane = index }, modifier = Modifier.weight(1f)) { Text(if (lane == index) "🚗" else "Lane " + (index + 1)) }
        }
    }
    Text("Road: " + listOf("🚧     ·       ·", "·      🚧      ·", "·       ·      🚧")[obstacle], fontSize = 19.sp)
    Button(onClick = { obstacle = (obstacle + 1) % 3; if (lane != obstacle) score++ else score = 0 }, modifier = Modifier.fillMaxWidth()) { Text("Drive forward!") }
    Text("Safe moves: " + score, color = gameGreen, fontWeight = FontWeight.Bold)
    OutlinedButton(onClick = { lane = 1; obstacle = 0; score = 0 }) { Text("Restart race") }
}

@Composable
private fun ColourGame() {
    val palette = listOf(Color(0xFFE53935), Color(0xFFFFB300), Color(0xFF43A047), Color(0xFF1E88E5), Color(0xFF8E24AA), Color(0xFFFF80AB))
    var selected by remember { mutableStateOf(palette[0]) }
    val cells = remember { mutableStateListOf<Color>().also { list -> repeat(12) { list.add(Color(0xFFF1F5F9)) } } }
    Text("Choose a colour, then tap a square to paint it.", color = gameBlue)
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        palette.forEach { colour ->
            Spacer(Modifier.size(30.dp).background(colour, RoundedCornerShape(8.dp)).clickable { selected = colour })
        }
    }
    LazyVerticalGrid(columns = GridCells.Fixed(4), modifier = Modifier.fillMaxWidth().height(165.dp), userScrollEnabled = false) {
        itemsIndexed(cells) { index, colour ->
            Spacer(Modifier.padding(4.dp).size(54.dp).background(colour, RoundedCornerShape(9.dp)).clickable { cells[index] = selected })
        }
    }
    OutlinedButton(onClick = { for (index in cells.indices) cells[index] = Color(0xFFF1F5F9) }) { Text("Clear picture") }
}


@Composable
private fun JigsawGame(ageBand: String, onStar: () -> Unit) {
    val size = if (ageBand == "4–6") 3 else 4
    val total = size * size
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    var moves by rememberSaveable { mutableIntStateOf(0) }
    var completed by rememberSaveable { mutableStateOf(false) }
    val tiles = remember(size) { mutableStateListOf<Int>().also { list -> list.addAll((1..total).shuffled()) } }
    Text("Put the numbered tiles in order. Tap two tiles to swap them.", color = gameBlue)
    LazyVerticalGrid(columns = GridCells.Fixed(size), modifier = Modifier.fillMaxWidth().height(if (size == 3) 210.dp else 260.dp), userScrollEnabled = false) {
        itemsIndexed(tiles) { index, value ->
            Button(onClick = {
                if (!completed) {
                    if (selected == -1) selected = index
                    else {
                        val temp = tiles[selected]; tiles[selected] = tiles[index]; tiles[index] = temp
                        selected = -1; moves++
                        if (tiles.indices.all { tiles[it] == it + 1 }) { completed = true; onStar() }
                    }
                }
            }, modifier = Modifier.padding(3.dp).size(if (size == 3) 58.dp else 48.dp)) {
                Text(value.toString(), fontSize = 18.sp)
            }
        }
    }
    Text(if (completed) "Puzzle complete! You earned a star! ⭐" else "Moves: $moves", color = gameGreen, fontWeight = FontWeight.Bold)
    OutlinedButton(onClick = { tiles.clear(); tiles.addAll((1..total).shuffled()); selected = -1; moves = 0; completed = false }) { Text("New puzzle") }
}

@Composable
private fun AnimalGame(ageBand: String, onStar: () -> Unit) {
    val questions = if (ageBand == "4–6") listOf(
        Triple("Which animal says moo?", "🐄", listOf("🐄", "🐱", "🐶")),
        Triple("Which animal has a long trunk?", "🐘", listOf("🦒", "🐘", "🐟"))
    ) else listOf(
        Triple("Which animal is a mammal that lays eggs?", "🦆", listOf("🐘", "🦆", "🦁")),
        Triple("Which animal is known as the king of the jungle?", "🦁", listOf("🦁", "🐸", "🐧")),
        Triple("Which animal can change its colour?", "🦎", listOf("🐢", "🦎", "🐄"))
    )
    var round by rememberSaveable(ageBand) { mutableIntStateOf(0) }
    var feedback by rememberSaveable(ageBand) { mutableStateOf("") }
    var earned by rememberSaveable(ageBand) { mutableStateOf(false) }
    val q = questions[round % questions.size]
    Text(q.first, color = gameBlue, fontSize = 18.sp)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        q.third.forEach { animal ->
            Button(onClick = {
                if (animal == q.second && !earned) { feedback = "Correct! Animal expert! ⭐"; earned = true; onStar() }
                else feedback = if (animal == q.second) "Correct! Great work." else "Good try. Have another look!"
            }) { Text(animal, fontSize = 27.sp) }
        }
    }
    Text(feedback, color = gameGreen)
    OutlinedButton(onClick = { round++; feedback = ""; earned = false }) { Text("Next animal") }
}

@Composable
private fun RhythmGame(onStar: () -> Unit) {
    val patterns = listOf("👏 👏 ⭐", "🥁 👏 🥁", "⭐ 👏 ⭐ 👏")
    val answers = listOf("👏 👏 ⭐", "🥁 👏 🥁", "⭐ 👏 ⭐ 👏")
    var round by rememberSaveable { mutableIntStateOf(0) }
    var feedback by rememberSaveable { mutableStateOf("") }
    var earned by rememberSaveable { mutableStateOf(false) }
    Text("Look at the rhythm and choose the matching pattern.", color = gameBlue)
    Text(patterns[round % patterns.size], fontSize = 28.sp)
    listOf("👏 👏 ⭐", "🥁 👏 🥁", "⭐ 👏 ⭐ 👏").shuffled().forEach { option ->
        OutlinedButton(onClick = {
            if (option == answers[round % answers.size] && !earned) { feedback = "Wonderful rhythm! You earned a star. ⭐"; earned = true; onStar() }
            else feedback = if (option == answers[round % answers.size]) "That's right!" else "Listen to the beat in your head and try again."
        }, modifier = Modifier.fillMaxWidth()) { Text(option) }
    }
    Text(feedback, color = gameGreen)
    OutlinedButton(onClick = { round++; feedback = ""; earned = false }) { Text("Next rhythm") }
}

@Composable
private fun SpellingGame(ageBand: String, onStar: () -> Unit) {
    val questions = if (ageBand == "4–6") listOf("CAT" to listOf("CAT", "CTA", "ACT"), "SUN" to listOf("SNU", "SUN", "UNS"))
    else if (ageBand == "7–9") listOf("SCHOOL" to listOf("SCOHOL", "SCHOOL", "SHCOOL"), "FRIEND" to listOf("FREIND", "FRIEND", "FREND"))
    else listOf("BEAUTIFUL" to listOf("BEUTIFUL", "BEAUTIFUL", "BEAUTIFULL"), "KNOWLEDGE" to listOf("KNOWLEGE", "KNOWLEDGE", "KNOWLADGE"))
    var round by rememberSaveable(ageBand) { mutableIntStateOf(0) }
    var feedback by rememberSaveable(ageBand) { mutableStateOf("") }
    var earned by rememberSaveable(ageBand) { mutableStateOf(false) }
    val q = questions[round % questions.size]
    Text("Choose the correctly spelled word:", color = gameBlue)
    Text(q.first, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = gameBlue)
    q.second.forEach { option ->
        OutlinedButton(onClick = {
            if (option == q.first && !earned) { feedback = "Excellent spelling! ⭐"; earned = true; onStar() }
            else feedback = if (option == q.first) "Correct!" else "Not quite. Try again."
        }, modifier = Modifier.fillMaxWidth()) { Text(option) }
    }
    Text(feedback, color = gameGreen)
    OutlinedButton(onClick = { round++; feedback = ""; earned = false }) { Text("Next word") }
}

@Composable
private fun AdvancedMathsGame(ageBand: String, onStar: () -> Unit) {
    val questions = when (ageBand) {
        "4–6" -> listOf(Triple("5 + 2 = ?", "7", listOf("6", "7", "8")), Triple("9 - 3 = ?", "6", listOf("5", "6", "7")))
        "7–9" -> listOf(Triple("6 × 4 = ?", "24", listOf("20", "24", "28")), Triple("36 ÷ 6 = ?", "6", listOf("5", "6", "7")))
        else -> listOf(Triple("12 × 8 = ?", "96", listOf("86", "96", "108")), Triple("144 ÷ 12 = ?", "12", listOf("10", "12", "14")))
    }
    var round by rememberSaveable(ageBand) { mutableIntStateOf(0) }
    var feedback by rememberSaveable(ageBand) { mutableStateOf("") }
    var earned by rememberSaveable(ageBand) { mutableStateOf(false) }
    val q = questions[round % questions.size]
    Text(q.first, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = gameBlue)
    q.third.forEach { option ->
        OutlinedButton(onClick = {
            if (option == q.second && !earned) { feedback = "Brilliant maths! You earned a star. ⭐"; earned = true; onStar() }
            else feedback = if (option == q.second) "Correct answer!" else "Keep thinking. You can do it!"
        }, modifier = Modifier.fillMaxWidth()) { Text(option, fontSize = 18.sp) }
    }
    Text(feedback, color = gameGreen)
    OutlinedButton(onClick = { round++; feedback = ""; earned = false }) { Text("Next question") }
}
