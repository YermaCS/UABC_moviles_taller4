package com.example.taller4.ViewModel
import com.example.taller4.Model.data.Jugador
import com.example.taller4.Model.data.JugadorDao
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class JugadoresViewModel(private val jugadorDao: JugadorDao) : ViewModel() {

    //Estado del filtro seleccionado, inicia en todos para que se muestren todos
    private val _filtroEquipo = MutableStateFlow("Todos")
    val filtroEquipo: StateFlow<String> = _filtroEquipo

    //Equipos extraídos directamente de la BD para mostrar en el Dropdown
    val equiposDisponibles: StateFlow<List<String>> = jugadorDao.obtenerEquiposUnicos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    //Lista de jugadores filtrada
    val listaJugadores: StateFlow<List<Jugador>> = combine(
        jugadorDao.obtenerTodos(),
        _filtroEquipo
    ) { listaCompleta, filtro ->
        if (filtro == "Todos") {
            listaCompleta
        } else {
            listaCompleta.filter { it.equipo == filtro }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun filtrarPorEquipo(equipo: String) {
        _filtroEquipo.value = equipo
    }

    fun registrarJugador(nombre: String, numero: Int, equipo: String, posicion: String) {
        viewModelScope.launch {
            val nuevoJugador = Jugador(
                nombre = nombre,
                numero = numero,
                equipo = equipo,
                posicion = posicion
            )
            jugadorDao.insertarJugador(nuevoJugador)
        }
    }

    fun eliminarJugador(jugador: Jugador) {
        viewModelScope.launch {
            jugadorDao.eliminarJugador(jugador)
        }
    }

    fun actualizarJugador(jugador: Jugador) {
        viewModelScope.launch {
            jugadorDao.actualizarJugador(jugador)
        }
    }
}