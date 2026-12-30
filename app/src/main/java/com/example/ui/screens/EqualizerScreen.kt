package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.EqualizerPresetEntity
import com.example.ui.components.VisualizerCanvas
import com.example.ui.theme.CharcoalBackground
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalDivider
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VibrantOrange
import java.util.Locale

@Composable
fun EqualizerScreen(
    isPlaying: Boolean,
    allPresets: List<EqualizerPresetEntity>,
    onPresetSelect: (EqualizerPresetEntity) -> Unit,
    onEqualizerUpdate: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPresetName by remember { mutableStateOf("Graves Profundos") }
    var bassBoostValue by remember { mutableFloatStateOf(85f) }
    var virtualizerValue by remember { mutableFloatStateOf(40f) }

    // 5-band gain offsets in dB (-12 to +12)
    var band60Hz by remember { mutableFloatStateOf(6f) }
    var band230Hz by remember { mutableFloatStateOf(4f) }
    var band910Hz by remember { mutableFloatStateOf(0f) }
    var band3k6Hz by remember { mutableFloatStateOf(-2f) }
    var band14kHz by remember { mutableFloatStateOf(-3f) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalBackground)
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 120.dp)
            .testTag("equalizer_screen")
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Ecualizador de Audio",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Ajusta frecuencias y graves profundos",
                    style = MaterialTheme.typography.bodySmall,
                    color = VibrantOrange
                )
            }

            Icon(
                imageVector = Icons.Default.Equalizer,
                contentDescription = null,
                tint = VibrantOrange,
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Animated Visualizer Canvas
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CharcoalCard)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ESPECTRO EN TIEMPO REAL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = VibrantOrange
                    )
                    Text(
                        text = if (isPlaying) "REPRODUCIENDO" else "EN PAUSA",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                VisualizerCanvas(
                    isPlaying = isPlaying,
                    height = 70.dp,
                    barCount = 28
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Presets Chips Row
        Text(
            text = "Preajustes",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val presetNames = listOf("Plano", "Graves Profundos", "Voz Clara", "Calidez Acústica", "Meditación Suave")
            items(presetNames) { name ->
                val isSelected = selectedPresetName == name
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        selectedPresetName = name
                        when (name) {
                            "Plano" -> {
                                bassBoostValue = 0f; virtualizerValue = 0f
                                band60Hz = 0f; band230Hz = 0f; band910Hz = 0f; band3k6Hz = 0f; band14kHz = 0f
                            }
                            "Graves Profundos" -> {
                                bassBoostValue = 85f; virtualizerValue = 40f
                                band60Hz = 6f; band230Hz = 4f; band910Hz = 0f; band3k6Hz = -2f; band14kHz = -3f
                            }
                            "Voz Clara" -> {
                                bassBoostValue = 30f; virtualizerValue = 20f
                                band60Hz = -2f; band230Hz = 2f; band910Hz = 6f; band3k6Hz = 4f; band14kHz = 1f
                            }
                            "Calidez Acústica" -> {
                                bassBoostValue = 50f; virtualizerValue = 30f
                                band60Hz = 3f; band230Hz = 2f; band910Hz = 1f; band3k6Hz = 2f; band14kHz = 4f
                            }
                            "Meditación Suave" -> {
                                bassBoostValue = 40f; virtualizerValue = 55f
                                band60Hz = 2f; band230Hz = 1f; band910Hz = 0f; band3k6Hz = -1f; band14kHz = -2f
                            }
                        }
                        allPresets.firstOrNull { it.name == name }?.let { onPresetSelect(it) }
                        onEqualizerUpdate(bassBoostValue.toInt(), selectedPresetName)
                    },
                    label = { Text(name) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VibrantOrange,
                        selectedLabelColor = CharcoalBackground,
                        containerColor = CharcoalCard,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Bass Boost & Virtualizer Dial Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = CharcoalCard)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint = VibrantOrange,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "REFUERZO GRAVES",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextSecondary
                    )
                    Text(
                        text = "${bassBoostValue.toInt()}%",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = VibrantOrange
                    )
                    Slider(
                        value = bassBoostValue,
                        onValueChange = {
                            bassBoostValue = it
                            onEqualizerUpdate(bassBoostValue.toInt(), selectedPresetName)
                        },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = VibrantOrange,
                            activeTrackColor = VibrantOrange,
                            inactiveTrackColor = CharcoalDivider
                        )
                    )
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = CharcoalCard)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.SurroundSound,
                        contentDescription = null,
                        tint = VibrantOrange,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "VIRTUALIZADOR 3D",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextSecondary
                    )
                    Text(
                        text = "${virtualizerValue.toInt()}%",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = VibrantOrange
                    )
                    Slider(
                        value = virtualizerValue,
                        onValueChange = { virtualizerValue = it },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = VibrantOrange,
                            activeTrackColor = VibrantOrange,
                            inactiveTrackColor = CharcoalDivider
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 5-Band Frequencies Sliders
        Text(
            text = "Ecualizador Gráfico de 5 Bandas",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = CharcoalCard)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val bands = listOf(
                    Triple("60 Hz (Sub)", band60Hz) { v: Float -> band60Hz = v },
                    Triple("230 Hz (Graves)", band230Hz) { v: Float -> band230Hz = v },
                    Triple("910 Hz (Medios)", band910Hz) { v: Float -> band910Hz = v },
                    Triple("3.6 kHz (Agudos)", band3k6Hz) { v: Float -> band3k6Hz = v },
                    Triple("14 kHz (Brillo)", band14kHz) { v: Float -> band14kHz = v }
                )

                bands.forEach { (label, value, onValChange) ->
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = String.format(Locale.getDefault(), "%+.1f dB", value),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = VibrantOrange
                            )
                        }
                        Slider(
                            value = value,
                            onValueChange = onValChange,
                            valueRange = -12f..12f,
                            colors = SliderDefaults.colors(
                                thumbColor = VibrantOrange,
                                activeTrackColor = VibrantOrange,
                                inactiveTrackColor = CharcoalDivider
                            )
                        )
                    }
                }
            }
        }
    }
}
