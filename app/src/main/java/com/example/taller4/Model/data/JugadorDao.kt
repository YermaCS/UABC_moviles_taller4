package com.example.taller4.Model.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

//Interface DAO
//El dao se encarga de realizar las operaciones de la base de datos
@Dao
interface JugadorDao {
    //Insertar un jugador, si existe lo remplaza
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    //Suspend funciona como corutina para que no se
    //quede esperando a que termine el proceso de insertar
    suspend fun insertarJugador(jugador: Jugador)

    //Eliminamos un jugador específico, usamos suspend también
    @Delete
    suspend fun eliminarJugador(jugador: Jugador)

    @Update
    suspend fun actualizarJugador(jugador: Jugador)

    //Queries
    @Query("SELECT DISTINCT equipo FROM jugadores_table ORDER BY equipo ASC")
    fun obtenerEquiposUnicos(): Flow<List<String>>

    @Query("SELECT * FROM jugadores_table ORDER BY nombre ASC")
    fun obtenerTodos(): Flow<List<Jugador>>
}