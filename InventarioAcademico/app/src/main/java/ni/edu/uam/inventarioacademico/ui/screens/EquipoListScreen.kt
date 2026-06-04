package ni.edu.uam.inventarioacademico.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import ni.edu.uam.inventarioacademico.data.Equipo
import ni.edu.uam.inventarioacademico.ui.components.EmptyState
import ni.edu.uam.inventarioacademico.viewmodel.EquipoViewModel

// Los colores neón se toman de LoginScreen.kt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipoListScreen(
    viewModel: EquipoViewModel,
    onNavigateToForm: (Int?) -> Unit,
    onBack: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val equipos by viewModel.equipos.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategoria by viewModel.selectedCategoria.collectAsStateWithLifecycle()
    val soloDisponibles by viewModel.soloDisponibles.collectAsStateWithLifecycle()
    
    var showFilters by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf<Equipo?>(null) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "EQUIPOS", 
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
                onClick = { onNavigateToForm(null) },
                containerColor = NeonCyan,
                contentColor = Color.Black,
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    label = { Text("Buscar por nombre, serie o marca", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NeonCyan) },
                    trailingIcon = {
                        Row {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = null, tint = NeonPurple)
                                }
                            }
                            IconButton(onClick = { showFilters = !showFilters }) {
                                Icon(
                                    imageVector = if (showFilters) Icons.Default.FilterListOff else Icons.Default.FilterList,
                                    contentDescription = null,
                                    tint = if (showFilters) NeonCyan else Color.Gray
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = NeonCyan
                    )
                )
                
                AnimatedVisibility(visible = showFilters) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Text("Categoría", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                        val categorias = listOf("Laptops", "Monitores", "Proyectores", "Periféricos", "Otros")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            categorias.forEach { cat ->
                                NeonFilterChip(
                                    selected = selectedCategoria == cat,
                                    onClick = { viewModel.onCategoriaChange(cat) },
                                    label = cat
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Estado", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NeonFilterChip(
                                selected = soloDisponibles == true,
                                onClick = { viewModel.onDisponibilidadChange(if (soloDisponibles == true) null else true) },
                                label = "Disponibles"
                            )
                            NeonFilterChip(
                                selected = soloDisponibles == false,
                                onClick = { viewModel.onDisponibilidadChange(if (soloDisponibles == false) null else false) },
                                label = "Prestados"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (equipos.isEmpty()) {
                    EmptyState(
                        message = "SIN EQUIPOS",
                        icon = Icons.Default.Inventory,
                        description = "No se encontraron equipos que coincidan con la búsqueda."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(equipos, key = { it.id }) { equipo ->
                            AnimatedVisibility(
                                visible = true,
                                enter = slideInVertically(animationSpec = tween(500)) + fadeIn(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                EquipoItem(
                                    equipo = equipo,
                                    onEdit = { onNavigateToForm(equipo.id) },
                                    onDelete = { showDeleteDialog = equipo }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            containerColor = CardBackground,
            titleContentColor = Color.White,
            textContentColor = Color.Gray,
            title = { Text("Eliminar Equipo", fontWeight = FontWeight.Bold) },
            text = { Text("¿Estás seguro de eliminar ${showDeleteDialog?.nombre}?") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog?.let { viewModel.eliminarEquipo(it) }
                    showDeleteDialog = null
                }) { Text("ELIMINAR", color = Color.Red, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) { Text("CANCELAR", color = NeonCyan) }
            }
        )
    }
}

@Composable
fun NeonFilterChip(selected: Boolean, onClick: () -> Unit, label: String) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
            selectedLabelColor = NeonCyan,
            containerColor = Color.Transparent,
            labelColor = Color.Gray
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = Color.DarkGray,
            selectedBorderColor = NeonCyan,
            borderWidth = 1.dp,
            selectedBorderWidth = 1.dp
        ),
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
fun EquipoItem(equipo: Equipo, onEdit: () -> Unit, onDelete: () -> Unit) {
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
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = equipo.nombre, 
                    style = MaterialTheme.typography.titleLarge, 
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "S/N: ${equipo.numeroSerie}", 
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Text(
                    text = "Categoría: ${equipo.categoria}", 
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonPurple
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                val statusColor = if (equipo.disponible) Color(0xFF00FF88) else Color(0xFFFF3D00)
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, statusColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = if (equipo.disponible) "DISPONIBLE" else "PRESTADO",
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = NeonCyan)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red.copy(alpha = 0.7f))
            }
        }
    }
}
