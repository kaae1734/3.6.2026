package ni.edu.uam.inventarioacademico.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ni.edu.uam.inventarioacademico.ui.components.neonFlicker
import ni.edu.uam.inventarioacademico.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToEquipos: () -> Unit,
    onNavigateToPrestamos: () -> Unit,
    onNavigateToHistorial: () -> Unit
) {
    val total by viewModel.totalEquipos.collectAsStateWithLifecycle()
    val disponibles by viewModel.equiposDisponibles.collectAsStateWithLifecycle()
    val prestados by viewModel.equiposPrestados.collectAsStateWithLifecycle()
    val catPrincipal by viewModel.categoriaPrincipal.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "DASHBOARD", 
                        fontWeight = FontWeight.ExtraBold, 
                        letterSpacing = 2.sp,
                        color = Color.White,
                        modifier = Modifier.neonFlicker()
                    ) 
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
            // Decoración neón de fondo
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 80.dp, y = (-50).dp)
                    .background(Brush.radialGradient(listOf(NeonPurple.copy(alpha = 0.1f), Color.Transparent)))
            )

            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxSize()
            ) {
                // Estadísticas en Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.height(280.dp)
                ) {
                    item {
                        StatCard("TOTAL", total.toString(), Icons.Default.Inventory, NeonCyan)
                    }
                    item {
                        StatCard("DISPONIBLES", disponibles.toString(), Icons.Default.CheckCircle, Color(0xFF00FF88))
                    }
                    item {
                        StatCard("PRESTADOS", prestados.toString(), Icons.Default.Pending, NeonPurple)
                    }
                    item {
                        StatCard("TOP CATEGORÍA", catPrincipal ?: "N/A", Icons.Default.Category, Color(0xFFFFD600))
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
                
                Text(
                    "ACCIONES RÁPIDAS",
                    color = Color.Gray,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                // Menú de Acciones con nuevo orden y estilo
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionCard(
                        text = "PRÉSTAMOS",
                        icon = Icons.Default.Assignment,
                        color = NeonPurple,
                        onClick = onNavigateToPrestamos,
                        modifier = Modifier.weight(1f)
                    )
                    ActionCard(
                        text = "EQUIPOS",
                        icon = Icons.Default.Devices,
                        color = NeonCyan,
                        onClick = onNavigateToEquipos,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                ActionCard(
                    text = "HISTORIAL DE PRÉSTAMOS",
                    icon = Icons.Default.History,
                    color = Color.White,
                    onClick = onNavigateToHistorial,
                    modifier = Modifier.fillMaxWidth(),
                    height = 80.dp,
                    horizontal = true
                )
                
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: ImageVector, accentColor: Color) {
    Card(
        modifier = Modifier
            .height(130.dp)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(listOf(accentColor.copy(alpha = 0.5f), Color.Transparent)),
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon, 
                contentDescription = null, 
                tint = accentColor,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title, 
                style = MaterialTheme.typography.labelSmall, 
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = value, 
                style = MaterialTheme.typography.headlineSmall, 
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun ActionCard(
    text: String, 
    icon: ImageVector, 
    color: Color, 
    onClick: () -> Unit, 
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 120.dp,
    horizontal: Boolean = false
) {
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(20.dp))
            .background(CardBackground)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(listOf(color.copy(alpha = 0.7f), Color.Transparent)),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (horizontal) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
                Spacer(Modifier.width(16.dp))
                Text(
                    text = text,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    fontSize = 14.sp
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(40.dp))
                Spacer(Modifier.height(12.dp))
                Text(
                    text = text,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    fontSize = 12.sp
                )
            }
        }
    }
}
