package ni.edu.uam.inventarioacademico.viewmodel

import androidx.lifecycle.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ni.edu.uam.inventarioacademico.data.Equipo
import ni.edu.uam.inventarioacademico.data.InventarioRepository

@OptIn(ExperimentalCoroutinesApi::class)
class EquipoViewModel(private val repository: InventarioRepository) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategoria = MutableStateFlow<String?>(null)
    val selectedCategoria = _selectedCategoria.asStateFlow()

    private val _soloDisponibles = MutableStateFlow<Boolean?>(null) // null = todos, true = disponibles, false = prestados
    val soloDisponibles = _soloDisponibles.asStateFlow()

    val equipos: StateFlow<List<Equipo>> = combine(
        repository.getEquipos(),
        _searchQuery,
        _selectedCategoria,
        _soloDisponibles
    ) { lista, query, categoria, disponibles ->
        lista.filter { equipo ->
            val matchesQuery = query.isEmpty() || 
                    equipo.nombre.contains(query, ignoreCase = true) || 
                    equipo.numeroSerie.contains(query, ignoreCase = true) ||
                    equipo.marca.contains(query, ignoreCase = true)
            
            val matchesCategoria = categoria == null || equipo.categoria == categoria
            
            val matchesDisponibilidad = disponibles == null || equipo.disponible == disponibles
            
            matchesQuery && matchesCategoria && matchesDisponibilidad
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategoriaChange(categoria: String?) {
        _selectedCategoria.value = if (_selectedCategoria.value == categoria) null else categoria
    }

    fun onDisponibilidadChange(disponible: Boolean?) {
        _soloDisponibles.value = disponible
    }

    fun insertarEquipo(equipo: Equipo) {
        viewModelScope.launch {
            repository.insertarEquipo(equipo)
        }
    }

    fun actualizarEquipo(equipo: Equipo) {
        viewModelScope.launch {
            repository.actualizarEquipo(equipo)
        }
    }

    fun eliminarEquipo(equipo: Equipo) {
        viewModelScope.launch {
            repository.eliminarEquipo(equipo)
        }
    }

    suspend fun getEquipoById(id: Int): Equipo? {
        return repository.getEquipoById(id)
    }
}

class EquipoViewModelFactory(private val repository: InventarioRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EquipoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EquipoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
