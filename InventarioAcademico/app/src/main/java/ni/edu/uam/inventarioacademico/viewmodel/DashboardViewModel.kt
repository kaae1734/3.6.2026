package ni.edu.uam.inventarioacademico.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import ni.edu.uam.inventarioacademico.data.InventarioRepository

class DashboardViewModel(repository: InventarioRepository) : ViewModel() {
    val totalEquipos: StateFlow<Int> = repository.getTotalEquipos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val equiposDisponibles: StateFlow<Int> = repository.getEquiposDisponiblesCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val equiposPrestados: StateFlow<Int> = repository.getEquiposPrestadosCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val categoriaPrincipal: StateFlow<String?> = repository.getCategoriaPrincipal()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}

class DashboardViewModelFactory(private val repository: InventarioRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
