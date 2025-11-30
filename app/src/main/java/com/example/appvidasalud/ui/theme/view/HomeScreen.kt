package com.example.appvidasalud.ui.theme.view

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.appvidasalud.utils.translateToSpanish
import com.example.appvidasalud.data.remote.HealthTipRetrofit
import com.example.appvidasalud.data.remote.PostDto
import com.example.appvidasalud.data.remote.RetrofitInstance
import com.example.appvidasalud.viewmodel.HealthViewModel
import com.example.appvidasalud.viewmodel.HealthViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen(
    navController: NavController,
    userName: String,
    healthViewModel: HealthViewModel = viewModel(
        factory = HealthViewModelFactory(LocalContext.current.applicationContext as Application)
    )
) {

    LaunchedEffect(Unit) {
        healthViewModel.updateUserName(userName)
    }

    val uiState by healthViewModel.uiState.collectAsState()
    val healthData = uiState.healthData
    val context = LocalContext.current

    //----------------------------------------------------
    // PERMISOS SENSOR
    //----------------------------------------------------
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION)
                != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
            }
        }
    }

    //----------------------------------------------------
    // SENSOR DE PASOS
    //----------------------------------------------------
    val sensorManager = remember {
        context.getSystemService(android.content.Context.SENSOR_SERVICE) as SensorManager
    }

    val stepSensor = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    }

    val sensorEventListener = remember {
        object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.sensor?.type == Sensor.TYPE_STEP_COUNTER) {
                    healthViewModel.processNewStepData(event.values[0].toInt())
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
    }

    DisposableEffect(Unit) {
        if (stepSensor != null) {
            sensorManager.registerListener(
                sensorEventListener,
                stepSensor,
                SensorManager.SENSOR_DELAY_UI
            )
        }
        onDispose { sensorManager.unregisterListener(sensorEventListener) }
    }

    //----------------------------------------------------
    // DIÁLOGOS (CALORÍAS / SUEÑO)
    //----------------------------------------------------
    var showCaloriesDialog by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }

    if (showCaloriesDialog) {
        AddDataDialog(
            title = "Registrar calorías",
            label = "Calorías consumidas",
            onDismiss = { showCaloriesDialog = false },
            onConfirm = {
                healthViewModel.addCalories(it.toIntOrNull() ?: 0)
                showCaloriesDialog = false
            }
        )
    }

    if (showSleepDialog) {
        AddDataDialog(
            title = "Registrar horas de sueño",
            label = "Horas de sueño (ej: 7.5)",
            onDismiss = { showSleepDialog = false },
            onConfirm = {
                healthViewModel.updateSleep(it.toFloatOrNull() ?: 0f)
                showSleepDialog = false
            }
        )
    }

    //----------------------------------------------------
    // CONSEJO + POSTS DESDE BACKEND
    //----------------------------------------------------
    var healthTip by remember { mutableStateOf("Toca para cargar un consejo saludable...") }
    var isTipLoading by remember { mutableStateOf(false) }

    var posts by remember { mutableStateOf<List<PostDto>>(emptyList()) }
    var isLoadingPosts by remember { mutableStateOf(true) }

    // Cargar posts del backend Render
    LaunchedEffect(Unit) {
        try {
            val response = withContext(Dispatchers.IO) {
                RetrofitInstance.api.getPosts()
            }
            if (response.isSuccessful) {
                posts = response.body() ?: emptyList()
            }
        } catch (_: Exception) {
        } finally {
            isLoadingPosts = false
        }
    }

    val scrollState = rememberScrollState()

    //----------------------------------------------------
    // UI PRINCIPAL
    //----------------------------------------------------
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F8F8))
            .verticalScroll(scrollState)
    ) {

        //----------------------
        // 🔥 HEADER NUEVO
        //----------------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(MaterialTheme.colorScheme.primary)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .align(Alignment.CenterStart)
            ) {
                Text(
                    text = "Hola, $userName 👋",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "Tu estado general hoy",
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                )
            }

            IconButton(
                onClick = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Icon(Icons.Default.Logout, contentDescription = "Salir", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        //----------------------
        // ⭐ RESUMEN SALUD
        //----------------------
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                MiniStatCard("Pasos", healthData.steps.toString(), Icons.Default.DirectionsWalk)
            }
            Box(modifier = Modifier.weight(1f)) {
                MiniStatCard("Calorías", healthData.calories.toString(),
                    Icons.Default.LocalFireDepartment,
                    onClick = { showCaloriesDialog = true })
            }
            Box(modifier = Modifier.weight(1f)) {
                MiniStatCard("Agua", "${healthData.waterLiters} L", Icons.Default.WaterDrop)
            }
            Box(modifier = Modifier.weight(1f)) {
                MiniStatCard("Sueño", "${healthData.sleepHours} h",
                    Icons.Default.Bedtime,
                    onClick = { showSleepDialog = true })
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        //----------------------
        // 🌱 CONSEJO DE SALUD DEL DÍA (ESPAÑOL)
        //----------------------
        val scope = rememberCoroutineScope()

        HealthTipCard(
            tip = healthTip,
            isLoading = isTipLoading,
            onClick = {
                if (!isTipLoading) {
                    isTipLoading = true
                    healthTip = "Cargando..."

                    scope.launch {
                        try {
                            val response = withContext(Dispatchers.IO) {
                                HealthTipRetrofit.api.getAdvice()
                            }

                            if (response.isSuccessful) {
                                val english = response.body()?.slip?.advice ?: ""
                                healthTip = translateToSpanish(english)
                            } else {
                                healthTip = "No se pudo obtener consejo"
                            }

                        } catch (e: Exception) {
                            healthTip = "Error: ${e.message}"
                        } finally {
                            isTipLoading = false
                        }
                    }
                }
            }
        )


        Spacer(modifier = Modifier.height(24.dp))

        //----------------------
        // ⚡ ACCIONES RÁPIDAS
        //----------------------
        Text(
            "Acciones rápidas",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                QuickActionCard("Entrenar", Icons.Default.FitnessCenter,
                    Color(0xFF5DB075)) {
                    navController.navigate("training")
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                QuickActionCard("Comida", Icons.Default.Restaurant,
                    Color(0xFFE76F51)) {
                    navController.navigate("food_log")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        //----------------------
        // 📸 POSTS REALES
        //----------------------
        Text(
            "Posts recientes",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        PostList(posts, isLoadingPosts)
    }
}

@Composable
fun MiniStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(label, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
fun QuickActionCard(title: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            Text(title, fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun HealthTipCard(
    tip: String,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFDEF7E6))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Consejo de salud del día", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isLoading) "Cargando..." else tip,
                fontSize = 14.sp,
                color = Color.DarkGray
            )
        }
    }
}

@Composable
fun PostList(posts: List<PostDto>, isLoading: Boolean) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        when {
            isLoading -> Text("Cargando posts...", color = Color.Gray)
            posts.isEmpty() -> Text("No hay posts disponibles", color = Color.Gray)
            else -> posts.forEach { post ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(post.title, fontWeight = FontWeight.Bold)
                        Text(post.description, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDataDialog(
    title: String,
    label: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var textInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                label = { Text(label) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(textInput) }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
