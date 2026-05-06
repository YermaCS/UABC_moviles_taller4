package com.example.taller4.Model.data

import androidx.room.Entity
import androidx.room.PrimaryKey

//Entidad que representa la tabla de los jugadores
@Entity(tableName = "jugadores_table")
data class Jugador(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val numero: Int,
    val equipo: String,
    val posicion: String
)