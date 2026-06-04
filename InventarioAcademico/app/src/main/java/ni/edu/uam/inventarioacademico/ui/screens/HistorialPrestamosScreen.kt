package ni.edu.uam.inventarioacademico.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.History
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
import ni.edu.uam.inventarioacademico.data.EquipoConPrestamo
import ni.edu.uam.inventarioacademico.ui.components.EmptyState
import ni.edu.uam.inventarioacademico.viewmodel.PrestamoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialPrestamosScreen(
    viewModel: PrestamoViewModel,
    onBack: () -> Unit
) {
    val historial by viewModel.historialPrestamos.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "HISTORIAL", 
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
            if (historial.isEmpty()) {
                EmptyState(
                    message = "HISTORIAL VACÍO",
                    icon = Icons.Default.History,
                    description = "Aún no se han registrado devoluciones de equipos."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(historial) { item ->
                        HistorialItem(item)
                    }
                }
            }
        }
    }
}

@Composable
fun HistorialItem(item: EquipoConPrestamo) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 0.5.dp,
                brush = Brush.linearGradient(listOf(Color.DarkGray, Color.Transparent)),
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.equipo.nombre, 
                    style = MaterialTheme.typography.titleMedium, 
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                
                val isReturned = item.prestamo.fechaDevolucion != null
                val statusText = if (isReturned) "DEVUELTO" else "ACTIVO"
                val statusColor = if (isReturned) Color(0xFF00FF88) else NeonPurple
                
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, statusColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = statusText,
                        color = statusColor,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Solicitante: ${item.prestamo.solicitante}", style = MaterialTheme.typography.bodyMedium, color = Color.LightGray)
            Text(text = "Inicio: ${item.prestamo.fechaPrestamo}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            Text(text = "Límite: ${item.prestamo.fechaDevolucionEsperada ?: "N/A"}", style = MaterialTheme.typography.bodySmall, color = NeonCyan)
            item.prestamo.fechaDevolucion?.let {
                Text(text = "Devuelto: $it", style = MaterialTheme.typography.bodySmall, color = Color(0xFF00FF88))
            }
        }
    }
}
