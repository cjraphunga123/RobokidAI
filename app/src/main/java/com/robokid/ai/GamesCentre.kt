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
    val games = listOf(
        "🔤  Letters and words", "🔢  Maths challenge", "🧠  Memory match",
        "🧩  Shape finder", "🐠  Fish catch", "🏎️  Little car race", "🎨  Colouring"
    )
    Column(Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(24.dp))
        Text("🎮 RoboKid Games Centre", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = gameBlue)
        Text("Seven playful activities. Learn, explore and have fun!", color = Color(0xFF52677F), fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        if (game.isEmpty()) {
            games.forEachIndexed { index, label ->
                OutlinedButton(onClick = { game = listOf("Letters", "Maths", "Memory", "Shapes", "Fish", "Cars", "Colour")[index] }, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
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
                "Memory" -> MemoryGame()
                "Shapes" -> ShapeGame()
                "Fish" -> FishGame()
                "Cars" -> CarGame()
                "Colour" -> ColourGame()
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
private fun MemoryGame() {
    val animals = remember { listOf("🐶", "🐱", "🐸", "🦁", "🐱", "🐶", "🦁", "🐸").shuffled() }
    val opened = remember { mutableStateListOf<Int>() }
    val matched = remember { mutableStateListOf<Int>() }
    Text("Tap two cards to find matching animals.", color = gameBlue)
    LazyVerticalGrid(columns = GridCells.Fixed(4), modifier = Modifier.fillMaxWidth().height(180.dp), userScrollEnabled = false) {
        itemsIndexed(animals) { index, animal ->
            val visible = index in opened || index in matched
            Button(onClick = {
                if (!visible && opened.size < 2) {
                    opened.add(index)
                    if (opened.size == 2 && animals[opened[0]] == animals[opened[1]]) {
                        matched.addAll(opened)
                        opened.clear()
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
