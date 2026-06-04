package ni.edu.uam.inventarioacademico.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipoDao {
    @Query("SELECT * FROM equipos")
    fun getAllEquipos(): Flow<List<Equipo>>

    @Query("SELECT * FROM equipos WHERE id = :id")
    fun getEquipoById(id: Int): Equipo?

    @Query("SELECT * FROM equipos WHERE nombre LIKE '%' || :query || '%' OR numeroSerie LIKE '%' || :query || '%'")
    fun buscarEquipos(query: String): Flow<List<Equipo>>

    @Query("SELECT * FROM equipos WHERE categoria = :categoria")
    fun filtrarPorCategoria(categoria: String): Flow<List<Equipo>>

    @Query("SELECT * FROM equipos WHERE disponible = 1")
    fun getEquiposDisponibles(): Flow<List<Equipo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(equipo: Equipo)

    @Update
    suspend fun update(equipo: Equipo)

    @Delete
    suspend fun delete(equipo: Equipo)

    @Query("SELECT COUNT(*) FROM equipos")
    fun getTotalEquipos(): Flow<Int>

    @Query("SELECT COUNT(*) FROM equipos WHERE disponible = 1")
    fun getEquiposDisponiblesCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM equipos WHERE disponible = 0")
    fun getEquiposPrestadosCount(): Flow<Int>

    @Query("SELECT categoria FROM equipos GROUP BY categoria ORDER BY COUNT(*) DESC LIMIT 1")
    fun getCategoriaPrincipal(): Flow<String?>
}
