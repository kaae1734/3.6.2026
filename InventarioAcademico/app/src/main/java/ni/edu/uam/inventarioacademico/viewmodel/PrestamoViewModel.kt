package ni.edu.uam.inventarioacademico.viewmodel

import androidx.lifecycle.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ni.edu.uam.inventarioacademico.data.Equipo
import ni.edu.uam.inventarioacademico.data.EquipoConPrestamo
import ni.edu.uam.inventarioacademico.data.InventarioRepository

class PrestamoViewModel(private val repository: InventarioRepository) : ViewModel() {
    val prestamosActivos: StateFlow<List<EquipoConPrestamo>> = repository.getPrestamosActivos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val historialPrestamos: StateFlow<List<EquipoConPrestamo>> = repository.getHistorialPrestamos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val equiposDisponibles: StateFlow<List<Equipo>> = repository.getEquiposDisponibles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun registrarPrestamo(equipoId: Int, solicitante: String, diasPrestamo: Int) {
        viewModelScope.launch {
            repository.registrarPrestamo(equipoId, solicitante, diasPrestamo)
        }
    }

    fun registrarDevolucion(prestamoId: Int) {
        viewModelScope.launch {
            repository.registrarDevolucion(prestamoId)
        }
    }
}

class PrestamoViewModelFactory(private val repository: InventarioRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PrestamoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PrestamoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
