package ni.edu.uam.inventarioacademico.ui.navigation

sealed class AppScreens(val route: String) {
    object Login : AppScreens("login")
    object Dashboard : AppScreens("dashboard")
    object EquipoList : AppScreens("equipos")
    object EquipoForm : AppScreens("equipo_form?equipoId={equipoId}") {
        fun createRoute(equipoId: Int? = null) = "equipo_form?equipoId=$equipoId"
    }
    object PrestamoList : AppScreens("prestamos")
    object PrestamoForm : AppScreens("prestamo_form")
    object Historial : AppScreens("historial")
}
