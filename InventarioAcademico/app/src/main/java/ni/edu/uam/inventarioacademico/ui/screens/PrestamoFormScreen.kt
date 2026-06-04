package ni.edu.uam.inventarioacademico.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ni.edu.uam.inventarioacademico.viewmodel.PrestamoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrestamoFormScreen(
    viewModel: PrestamoViewModel,
    onBack: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val equiposDisponibles by viewModel.equiposDisponibles.collectAsStateWithLifecycle()
    
    var selectedEquipoId by remember { mutableStateOf<Int?>(null) }
    var solicitante by remember { mutableStateOf("") }
    var diasPrestamo by remember { mutableStateOf(3f) }
    var expanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "REGISTRAR PRÉSTAMO", 
                        fontWeight = FontWeight.ExtraBold, 
                        letterSpacing = 2.sp,
                        color = Color.White
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = NeonCyan)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = DarkBackground
                )
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(DarkBackground, Color(0xFF120024), DarkBackground)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val selectedEquipo = equiposDisponibles.find { it.id == selectedEquipoId }
                    OutlinedTextField(
                        value = selectedEquipo?.nombre ?: "Seleccionar Equipo",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Equipo Disponible", color = Color.Gray) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = Color.DarkGray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = NeonCyan
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(CardBackground)
                    ) {
                        if (equiposDisponibles.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("No hay equipos disponibles", color = Color.Gray) },
                                onClick = { expanded = false }
                            )
                        } else {
                            equiposDisponibles.forEach { equipo ->
                                DropdownMenuItem(
                                    text = { Text("${equipo.nombre} (${equipo.numeroSerie})", color = Color.White) },
                                    onClick = {
                                        selectedEquipoId = equipo.id
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = solicitante,
                    onValueChange = { solicitante = it },
                    label = { Text("Nombre del Solicitante", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = NeonCyan
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Días de préstamo: ${diasPrestamo.toInt()}",
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold
                )
                Slider(
                    value = diasPrestamo,
                    onValueChange = { diasPrestamo = it },
                    valueRange = 1f..15f,
                    steps = 13,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonCyan,
                        activeTrackColor = NeonCyan,
                        inactiveTrackColor = Color.DarkGray
                    )
                )

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        selectedEquipoId?.let {
                            viewModel.registrarPrestamo(it, solicitante, diasPrestamo.toInt())
                            onBack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent
                    ),
                    contentPadding = PaddingValues(0.dp),
                    enabled = selectedEquipoId != null && solicitante.isNotBlank()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.linearGradient(
                                    listOf(NeonPurple, NeonCyan)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                alpha = if (selectedEquipoId != null && solicitante.isNotBlank()) 1f else 0.5f
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "CONFIRMAR PRÉSTAMO",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}
