package ni.edu.uam.inventarioacademico.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class InventarioRepository(
    private val equipoDao: EquipoDao,
    private val prestamoDao: PrestamoDao
) {
    // Equipos
    fun getEquipos(): Flow<List<Equipo>> = equipoDao.getAllEquipos()
    fun getEquiposDisponibles(): Flow<List<Equipo>> = equipoDao.getEquiposDisponibles()
    fun buscarEquipos(query: String): Flow<List<Equipo>> = equipoDao.buscarEquipos(query)
    fun filtrarPorCategoria(categoria: String): Flow<List<Equipo>> = equipoDao.filtrarPorCategoria(categoria)
    
    suspend fun getEquipoById(id: Int): Equipo? = withContext(Dispatchers.IO) {
        equipoDao.getEquipoById(id)
    }

    suspend fun insertarEquipo(equipo: Equipo) = withContext(Dispatchers.IO) {
        equipoDao.insert(equipo)
    }

    suspend fun actualizarEquipo(equipo: Equipo) = withContext(Dispatchers.IO) {
        equipoDao.update(equipo)
    }

    suspend fun eliminarEquipo(equipo: Equipo) = withContext(Dispatchers.IO) {
        equipoDao.delete(equipo)
    }

    // Préstamos
    fun getHistorialPrestamos(): Flow<List<EquipoConPrestamo>> = prestamoDao.getHistorialPrestamos()
    fun getPrestamosActivos(): Flow<List<EquipoConPrestamo>> = prestamoDao.getPrestamosActivos()

    suspend fun registrarPrestamo(equipoId: Int, solicitante: String, diasPrestamo: Int = 3) = withContext(Dispatchers.IO) {
        val equipo = equipoDao.getEquipoById(equipoId)
        if (equipo != null && equipo.disponible) {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            val ahora = LocalDateTime.now()
            val fechaActual = ahora.format(formatter)
            val fechaEsperada = ahora.plusDays(diasPrestamo.toLong()).format(formatter)
            
            val prestamo = Prestamo(
                equipoId = equipoId,
                solicitante = solicitante,
                fechaPrestamo = fechaActual,
                fechaDevolucionEsperada = fechaEsperada
            )
            prestamoDao.insert(prestamo)
            equipoDao.update(equipo.copy(disponible = false))
        }
    }

    suspend fun registrarDevolucion(prestamoId: Int) = withContext(Dispatchers.IO) {
        val prestamo = prestamoDao.getPrestamoById(prestamoId)
        if (prestamo != null && prestamo.fechaDevolucion == null) {
            val fechaActual = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            prestamoDao.update(prestamo.copy(fechaDevolucion = fechaActual))
            
            val equipo = equipoDao.getEquipoById(prestamo.equipoId)
            if (equipo != null) {
                equipoDao.update(equipo.copy(disponible = true))
            }
        }
    }

    // Dashboard
    fun getTotalEquipos(): Flow<Int> = equipoDao.getTotalEquipos()
    fun getEquiposDisponiblesCount(): Flow<Int> = equipoDao.getEquiposDisponiblesCount()
    fun getEquiposPrestadosCount(): Flow<Int> = equipoDao.getEquiposPrestadosCount()
    fun getCategoriaPrincipal(): Flow<String?> = equipoDao.getCategoriaPrincipal()
}
