package com.example.appvidasalud.ui.theme.view

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appvidasalud.ui.theme.GreenPrimary
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// -------------------- MODELO --------------------

data class Goal(
    val id: Int,
    val description: String,
    var isCompleted: Boolean,
    val date: LocalDate
)

val dummyGoals = mutableStateListOf(
    Goal(1, "Haber bajado 10kg", true, LocalDate.now().minusDays(3)),
    Goal(2, "Correr 5km sin parar", false, LocalDate.now()),
    Goal(3, "Comer más verduras", true, LocalDate.now())
)

fun getGoalsForDate(date: LocalDate): List<Goal> =
    dummyGoals.filter { it.date == date }

fun addGoal(description: String, date: LocalDate) {
    if (description.isNotBlank()) {
        dummyGoals.add(
            Goal(
                (System.currentTimeMillis() % 99999).toInt(),
                description,
                false,
                date
            )
        )
    }
}

fun deleteGoal(goal: Goal) {
    dummyGoals.remove(goal)
}

// -------------------- MAIN SCREEN --------------------

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun GoalsScreen() {
    var currentMonth by remember { mutableStateOf(LocalDate.now().withDayOfMonth(1)) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showAddGoalDialog by remember { mutableStateOf(false) }
    var newGoalText by remember { mutableStateOf("") }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddGoalDialog = true },
                containerColor = GreenPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar meta")
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {

            // ---------------- HEADER ----------------
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(GreenPrimary),
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                        .align(Alignment.BottomCenter)
                        .clip(
                            RoundedCornerShape(
                                topStart = 32.dp,
                                topEnd = 32.dp
                            )
                        )
                        .background(MaterialTheme.colorScheme.background)
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Tus metas",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Organiza tus objetivos diarios",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // ---------------- CALENDARIO ----------------
            CalendarCard(
                currentMonth = currentMonth,
                selectedDate = selectedDate,
                onPrevMonth = { currentMonth = currentMonth.minusMonths(1) },
                onNextMonth = { currentMonth = currentMonth.plusMonths(1) },
                onSelectDay = { selectedDate = it }
            )

            Spacer(Modifier.height(18.dp))

            // ---------------- RESUMEN DEL DÍA ----------------
            DailySummarySection(selectedDate)

            // ---------------- LISTA DE METAS ----------------
            GoalsListSection(selectedDate)
        }

        // ---------------- DIALOGO NUEVA META ----------------
        if (showAddGoalDialog) {
            AlertDialog(
                onDismissRequest = { showAddGoalDialog = false },
                title = { Text("Nueva meta") },
                text = {
                    OutlinedTextField(
                        value = newGoalText,
                        onValueChange = { newGoalText = it },
                        label = { Text("Descripción") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenPrimary,
                            focusedLabelColor = GreenPrimary
                        )
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            addGoal(newGoalText, selectedDate)
                            newGoalText = ""
                            showAddGoalDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GreenPrimary
                        )
                    ) {
                        Text("Guardar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddGoalDialog = false }) {
                        Text("Cancelar", color = Color.Gray)
                    }
                }
            )
        }
    }
}

// -------------------- CALENDARIO --------------------

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalendarCard(
    currentMonth: LocalDate,
    selectedDate: LocalDate,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDay: (LocalDate) -> Unit
) {
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {

            // Mes + botones
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrevMonth) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = GreenPrimary
                    )
                }

                Text(
                    currentMonth.format(
                        DateTimeFormatter.ofPattern("MMMM yyyy", Locale("es"))
                    ).replaceFirstChar { it.uppercase() },
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = GreenPrimary
                )

                IconButton(onClick = onNextMonth) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = GreenPrimary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Días semana
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                DayOfWeek.values().forEach { dayOfWeek ->
                    Text(
                        dayOfWeek.getDisplayName(TextStyle.NARROW, Locale("es")),
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Gray
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            DaysGrid(
                currentMonth = currentMonth,
                selectedDate = selectedDate,
                onSelectDay = onSelectDay
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DaysGrid(
    currentMonth: LocalDate,
    selectedDate: LocalDate,
    onSelectDay: (LocalDate) -> Unit
) {
    val firstDay = currentMonth.withDayOfMonth(1)
    val daysInMonth = currentMonth.lengthOfMonth()
    val emptyCells = firstDay.dayOfWeek.value - 1

    val days = mutableListOf<LocalDate?>()
    repeat(emptyCells) { days.add(null) }
    repeat(daysInMonth) { i -> days.add(currentMonth.withDayOfMonth(i + 1)) }

    val rows = (days.size + 6) / 7

    Column {
        repeat(rows) { row ->
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                repeat(7) { col ->
                    val index = row * 7 + col
                    if (index < days.size) {
                        val day = days[index]
                        if (day == null) {
                            Spacer(Modifier.size(40.dp))
                        } else {
                            val isSelected = selectedDate == day
                            val isToday = day == LocalDate.now()
                            val hasGoals = getGoalsForDate(day).isNotEmpty()

                            val scale by animateFloatAsState(
                                targetValue = if (isSelected) 1.12f else 1f,
                                animationSpec = spring(stiffness = 200f),
                                label = ""
                            )

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                    }
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isSelected -> GreenPrimary
                                            else -> Color.Transparent
                                        }
                                    )
                                    .clickable { onSelectDay(day) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "${day.dayOfMonth}",
                                    color = when {
                                        isSelected -> Color.White
                                        isToday -> GreenPrimary
                                        else -> Color.Black
                                    },
                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal
                                )

                                if (hasGoals) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 3.dp)
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) Color.White else GreenPrimary
                                            )
                                    )
                                }
                            }
                        }
                    } else {
                        Spacer(Modifier.size(40.dp))
                    }
                }
            }
        }
    }
}

// -------------------- RESUMEN DEL DÍA --------------------

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DailySummarySection(selectedDate: LocalDate) {
    val goals = getGoalsForDate(selectedDate)
    val total = goals.size
    val completed = goals.count { it.isCompleted }
    val progress = if (total == 0) 0f else completed.toFloat() / total

    val hour = LocalTime.now().hour
    val timeText = when {
        hour < 12 -> "Mañana"
        hour < 18 -> "Tarde"
        else -> "Noche"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {

        Text(
            "Resumen del día",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(12.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Metas del día", fontSize = 14.sp)
                        Text(
                            "$completed / $total",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = GreenPrimary
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("Progreso", fontSize = 14.sp)
                        Text(
                            "${(progress * 100).toInt()}%",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = GreenPrimary
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    "Estado del día: $timeText",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

// -------------------- LISTA METAS --------------------

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun GoalsListSection(selectedDate: LocalDate) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Check, null, tint = GreenPrimary)
            Spacer(Modifier.width(8.dp))
            Text(
                selectedDate.format(
                    DateTimeFormatter.ofPattern(
                        "EEEE dd 'de' MMMM",
                        Locale("es")
                    )
                ).replaceFirstChar { it.uppercase() },
                fontWeight = FontWeight.Bold,
                color = GreenPrimary
            )
        }

        Spacer(Modifier.height(12.dp))

        val goals = getGoalsForDate(selectedDate)

        if (goals.isEmpty()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay metas para este día.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(goals, key = { it.id }) { goal ->
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        GoalItem(goal)
                    }
                }
            }
        }
    }
}

// -------------------- ITEM METAS --------------------

@Composable
fun GoalItem(goal: Goal) {

    val bgFactor by animateFloatAsState(
        targetValue = if (goal.isCompleted) 1f else 0f,
        label = ""
    )

    val containerColor = Color(
        red = (248 + (230 - 248) * bgFactor).toInt(),
        green = (249 + (255 - 249) * bgFactor).toInt(),
        blue = (250 + (230 - 250) * bgFactor).toInt()
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor)
    ) {

        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Checkbox(
                checked = goal.isCompleted,
                onCheckedChange = { goal.isCompleted = it },
                colors = CheckboxDefaults.colors(
                    checkedColor = GreenPrimary,
                    uncheckedColor = Color.Gray
                )
            )

            Text(
                goal.description,
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .fillMaxWidth(0.8f),
                color = if (goal.isCompleted) Color.Gray else Color.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textDecoration = if (goal.isCompleted)
                    androidx.compose.ui.text.style.TextDecoration.LineThrough
                else null
            )

            IconButton(onClick = { deleteGoal(goal) }) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = Color.Gray.copy(alpha = 0.7f)
                )
            }
        }
    }
}
