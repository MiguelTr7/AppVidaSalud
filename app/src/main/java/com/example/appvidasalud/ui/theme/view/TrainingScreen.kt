package com.example.appvidasalud.ui.theme.view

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.appvidasalud.ui.theme.GreenPrimary
import com.example.appvidasalud.ui.theme.ScreenBackground
import com.example.appvidasalud.ui.theme.CardBackground
import com.example.appvidasalud.viewmodel.TrainingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingScreen(
    navController: NavController,
    viewModel: TrainingViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Entrenamiento",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(GreenPrimary)
            )
        },
        containerColor = ScreenBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            // -------------------------
            // 🟩 Nombre del ejercicio
            // -------------------------
            Text(
                "Registrar entrenamiento",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            OutlinedTextField(
                value = state.exerciseName,
                onValueChange = viewModel::updateExerciseName,
                label = { Text("Nombre del ejercicio") },
                placeholder = { Text("Ej: HIIT, correr, pesas") },
                leadingIcon = { Icon(Icons.Default.FitnessCenter, null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            // -------------------------
            // 🕒 Cronómetro
            // -------------------------
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    viewModel.formatTime(state.timeMillis),
                    fontSize = 60.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GreenPrimary
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // -------------------------
            // 🎛 Botones de control
            // -------------------------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Reiniciar
                Box(modifier = Modifier.weight(1f)) {
                    ActionButton(
                        text = "Reiniciar",
                        icon = Icons.Default.Refresh,
                        color = MaterialTheme.colorScheme.error,
                        enabled = !state.isRunning && state.timeMillis > 0L,
                        onClick = { viewModel.reset() }
                    )
                }

                // Iniciar / Pausar
                Box(modifier = Modifier.weight(1f)) {
                    ActionButton(
                        text = if (state.isRunning) "Pausa"
                        else if (state.timeMillis == 0L) "Comenzar"
                        else "Continuar",
                        icon = if (state.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        color = GreenPrimary,
                        onClick = { viewModel.toggleStartPause() }
                    )
                }

                // Vuelta
                Box(modifier = Modifier.weight(1f)) {
                    ActionButton(
                        text = "Vuelta",
                        icon = Icons.Default.Flag,
                        color = MaterialTheme.colorScheme.secondary,
                        enabled = state.isRunning,
                        onClick = { viewModel.lap() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // -------------------------
            // 💾 Guardar sesión
            // -------------------------
            if (!state.isRunning && state.timeMillis > 0L) {
                Button(
                    onClick = viewModel::recordTrainingSession,
                    colors = ButtonDefaults.buttonColors(GreenPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Guardar entrenamiento", fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            // -------------------------
            // 📝 Lista de vueltas
            // -------------------------
            Text(
                "Vueltas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(CardBackground),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    if (state.laps.isEmpty()) {
                        Text("No hay vueltas registradas.", color = Color.Gray)
                    } else {
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 200.dp)
                        ) {
                            items(state.laps.reversed()) { lap ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Vuelta", fontWeight = FontWeight.Bold)
                                    Text(lap, fontSize = 16.sp)
                                }
                                Divider()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(color),
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Icon(icon, contentDescription = null)
        Spacer(modifier = Modifier.width(6.dp))
        Text(text)
    }
}
