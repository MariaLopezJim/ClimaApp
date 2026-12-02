package com.example.climaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { WeatherScreen() } }
    }
}

fun describeCode(code: Int): String = when (code) {
    0 -> "Despejado"
    1, 2, 3 -> "Parcialmente nublado"
    45, 48 -> "Niebla"
    in 51..57 -> "Llovizna"
    in 61..67, in 80..82 -> "Lluvia"
    in 71..77, 85, 86 -> "Nieve"
    in 95..99 -> "Tormenta"
    else -> "Desconocido"
}

fun emojiFor(code: Int): String = when (code) {
    0 -> "☀️"
    1, 2, 3 -> "⛅"
    45, 48 -> "🌫️"
    in 51..57 -> "🌦️"
    in 61..67, in 80..82 -> "🌧️"
    in 71..77, 85, 86 -> "❄️"
    in 95..99 -> "⛈️"
    else -> "🌡️"
}

fun gradientFor(code: Int?): Brush {
    val colors = when (code) {
        null -> listOf(Color(0xFF2193B0), Color(0xFF6DD5ED))
        0 -> listOf(Color(0xFF2980B9), Color(0xFFF2994A))
        1, 2, 3 -> listOf(Color(0xFF3A7BD5), Color(0xFF8FB8DE))
        45, 48 -> listOf(Color(0xFF606C88), Color(0xFF3F4C6B))
        in 51..67, in 80..82 -> listOf(Color(0xFF373B44), Color(0xFF4286F4))
        in 71..77, 85, 86 -> listOf(Color(0xFF83A4D4), Color(0xFFB6FBFF))
        in 95..99 -> listOf(Color(0xFF232526), Color(0xFF414345))
        else -> listOf(Color(0xFF2193B0), Color(0xFF6DD5ED))
    }
    return Brush.verticalGradient(colors)
}

fun formatDay(date: String): String = try {
    val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)!!
    SimpleDateFormat("EEEE d MMM", Locale("es", "MX")).format(parsed)
        .replaceFirstChar { it.uppercase() }
} catch (e: Exception) {
    date
}

@Composable
fun WeatherScreen(vm: WeatherViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    var query by remember { mutableStateOf("") }
    val currentCode = state.forecast?.current?.weather_code

    Box(
        Modifier
            .fillMaxSize()
            .background(gradientFor(currentCode))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Buscador
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar ciudad…", color = Color.White.copy(alpha = 0.7f)) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { vm.search(query) }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                        focusedContainerColor = Color.White.copy(alpha = 0.15f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { vm.search(query) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF1F4E79)
                    ),
                    modifier = Modifier.height(56.dp)
                ) { Text("Buscar", fontWeight = FontWeight.Bold) }
            }

            when {
                state.loading -> Box(Modifier.fillMaxWidth().padding(40.dp), Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }

                state.error != null -> Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xCCB3261E))
                ) {
                    Text(
                        state.error!!,
                        color = Color.White,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                state.forecast != null -> {
                    val f = state.forecast!!

                    // Tarjeta principal
                    Card(
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(state.city, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium)
                            Text(emojiFor(f.current.weather_code), fontSize = 72.sp)
                            Text(
                                "${f.current.temperature_2m.roundToInt()}°",
                                color = Color.White,
                                fontSize = 80.sp,
                                fontWeight = FontWeight.Thin
                            )
                            Text(
                                describeCode(f.current.weather_code),
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 18.sp
                            )
                            Spacer(Modifier.height(16.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                StatItem("💧", "Humedad", "${f.current.relative_humidity_2m}%")
                                StatItem("💨", "Viento", "${f.current.wind_speed_10m} km/h")
                            }
                        }
                    }

                    Text(
                        "Próximos días",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    // Pronóstico diario
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        itemsIndexed(f.daily.time) { i, day ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White.copy(alpha = 0.15f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(emojiFor(f.daily.weather_code[i]), fontSize = 28.sp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(formatDay(day), color = Color.White, fontWeight = FontWeight.Medium)
                                        Text(
                                            describeCode(f.daily.weather_code[i]),
                                            color = Color.White.copy(alpha = 0.8f),
                                            fontSize = 13.sp
                                        )
                                    }
                                    Text(
                                        "${f.daily.temperature_2m_min[i].roundToInt()}° / ${f.daily.temperature_2m_max[i].roundToInt()}°",
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                else -> Box(Modifier.fillMaxWidth().padding(top = 60.dp), Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🌤️", fontSize = 72.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Escribe una ciudad para ver el clima",
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            fontSize = 18.sp
                        )
                    }
                }
            }

            if (state.forecast == null) Spacer(Modifier.weight(1f))

            Text(
                "Weather data by Open-Meteo.com",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun StatItem(icon: String, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 24.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
    }
}