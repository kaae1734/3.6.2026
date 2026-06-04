package ni.edu.uam.inventarioacademico

import android.app.Application
import ni.edu.uam.inventarioacademico.data.AppDatabase
import ni.edu.uam.inventarioacademico.data.InventarioRepository

class InventarioApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { InventarioRepository(database.equipoDao(), database.prestamoDao()) }
}
