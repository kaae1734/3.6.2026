package ni.edu.uam.inventarioacademico.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import ni.edu.uam.inventarioacademico.data.EquipoConPrestamo
import ni.edu.uam.inventarioacademico.ui.components.EmptyState
import ni.edu.uam.inventarioacademico.viewmodel.PrestamoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrestamoListScreen(
    viewModel: PrestamoViewModel,
    onNavigateToForm: () -> Unit,
    onBack: () -> Unit
) {
    val prestamos by viewModel.prestamosActivos.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "PRÉSTAMOS ACTIVOS", 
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToForm,
                containerColor = NeonPurple,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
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
            if (prestamos.isEmpty()) {
                EmptyState(
                    message = "SIN PRÉSTAMOS",
                    icon = Icons.Default.Assignment,
                    description = "No hay equipos fuera del inventario en este momento."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(prestamos) { item ->
                        PrestamoItem(item) {
                            viewModel.registrarDevolucion(item.prestamo.id)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrestamoItem(item: EquipoConPrestamo, onReturn: () -> Unit) {
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
    val fechaEsperadaStr = item.prestamo.fechaDevolucionEsperada
    
    val isOverdue = remember(fechaEsperadaStr) {
        try {
            if (fechaEsperadaStr != null) {
                val fechaEsperada = LocalDateTime.parse(fechaEsperadaStr, formatter)
                LocalDateTime.now().isAfter(fechaEsperada)
            } else false
        } catch (e: Exception) {
            false
        }
    }

    val accentColor = if (isOverdue) Color(0xFFFF3D00) else NeonCyan

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    if (isOverdue) listOf(Color.Red, Color.Transparent)
                    else listOf(NeonCyan.copy(alpha = 0.3f), Color.Transparent)
                ),
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.equipo.nombre, 
                    style = MaterialTheme.typography.titleMedium, 
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Solicitante: ${item.prestamo.solicitante}", 
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "Límite: ${item.prestamo.fechaDevolucionEsperada ?: "N/A"}", 
                    style = MaterialTheme.typography.bodySmall,
                    color = accentColor,
                    fontWeight = if (isOverdue) FontWeight.ExtraBold else FontWeight.Normal
                )
                
                if (isOverdue) {
                    Text(
                        text = "¡ATRASADO!",
                        color = Color.Red,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black
                    )
                }
            }
            
            Button(
                onClick = onReturn,
                colors = ButtonDefaults.buttonColors(
                    containerColor = (if (isOverdue) Color.Red else Color(0xFF00FF88)).copy(alpha = 0.1f)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp, 
                    (if (isOverdue) Color.Red else Color(0xFF00FF88)).copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    Icons.Default.CheckCircle, 
                    contentDescription = null, 
                    tint = if (isOverdue) Color.Red else Color(0xFF00FF88)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "DEVOLVER", 
                    color = if (isOverdue) Color.Red else Color(0xFF00FF88), 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 12.sp
                )
            }
        }
    }
}
