package com.example.taller4.View

import com.example.taller4.ViewModel.JugadoresViewModel
import androidx.compose.runtime.Composable
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taller4.Model.data.Jugador

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JugadoresScreen(viewModel: JugadoresViewModel) {
    val listaActualizada by viewModel.listaJugadores.collectAsState()

    val equiposDB by viewModel.equiposDisponibles.collectAsState()
    val opcionesFiltro = listOf("Todos") + equiposDB

    //Indicadores para mostrar ventanas emergentes
    var showDialogAgregar by rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    var showDialogEditar by rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    //Variable para saber qué jugador se está actualizando
    var jugadorAEditar by rememberSaveable { androidx.compose.runtime.mutableStateOf<Jugador?>(null) }

    //Datos de los campos de texto del jugador que se van a editar o agregar
    var nombre by rememberSaveable { androidx.compose.runtime.mutableStateOf("") }
    var numero by rememberSaveable { androidx.compose.runtime.mutableStateOf("") }
    var equipo by rememberSaveable { androidx.compose.runtime.mutableStateOf("") }
    var posicion by rememberSaveable { androidx.compose.runtime.mutableStateOf("") }

    //Indicador ventana buscar
    var showDialogBuscar by rememberSaveable { mutableStateOf(false) }
    //Equipo seleccionado para el filtrado
    var equipoSeleccionado by rememberSaveable { mutableStateOf("Todos") }
    //Boolean que indica el estado del DropDown
    var expanded by remember { mutableStateOf(false) }

    //Función para limpiar los campos al cerrar la ventana emergente
    val limpiarCampos = {
        nombre = ""; numero = ""; equipo = ""; posicion = ""
        showDialogAgregar = false
        showDialogEditar = false
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("WIKI FIFA", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF3AB03E),
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        //Ventana emergente cuando se presiona botón editar o agrgar
        if (showDialogAgregar || showDialogEditar) {
            AlertDialog(
                onDismissRequest = { limpiarCampos() },
                title = { Text("Ingresa los datos") },
                text = {//Columna con textFields de los campos del jugador a editar o agregar
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") })
                        OutlinedTextField(value = numero, onValueChange = { numero = it }, label = { Text("Número") }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
                        OutlinedTextField(value = equipo, onValueChange = { equipo = it }, label = { Text("Equipo") })
                        OutlinedTextField(value = posicion, onValueChange = { posicion = it }, label = { Text("Posición") })
                    }
                },
                confirmButton = {
                    Button(onClick = {//Si se presiona el botón y no hay campos vacíos
                        if (nombre.isNotBlank() && numero.isNotBlank()) {
                            if(showDialogAgregar){//Si es para agregar simplemente se agrega nuevo jugador
                                //Con los datos de los textfields
                                viewModel.registrarJugador(nombre, numero.toIntOrNull() ?:      0, equipo, posicion)
                            }else if (showDialogEditar && jugadorAEditar != null) {
                                //Si es para editar se actualizan los datos del jugador
                                val jugadorActualizado = jugadorAEditar!!.copy(
                                    nombre = nombre,
                                    numero = numero.toIntOrNull() ?: 0,
                                    equipo = equipo,
                                    posicion = posicion
                                )
                                viewModel.actualizarJugador(jugadorActualizado)
                            }
                            limpiarCampos()
                        }
                    },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50),
                            contentColor = Color.White
                        )
                        ) { Text("Aceptar") }
                },
                dismissButton = {//Si se cancela se limpian los campos
                    TextButton(onClick = { limpiarCampos() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50),
                            contentColor = Color.White
                        )
                        ) { Text("Cancelar") }
                }
            )
        }

        //Condición para verificar si se activó el botón buscar
        if (showDialogBuscar) {
            AlertDialog(
                onDismissRequest = { showDialogBuscar = false },
                title = { Text("Buscar por Equipo") },
                text = {//Drop Down
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = equipoSeleccionado,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Selecciona equipo") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            opcionesFiltro.forEach { opcion ->
                                DropdownMenuItem(
                                    text = { Text(opcion) },
                                    onClick = {//Selección de opción del dropdown
                                        equipoSeleccionado = opcion
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {//Se manda a llamar la función de filtrado del viewmodel
                        viewModel.filtrarPorEquipo(equipoSeleccionado)
                        showDialogBuscar = false
                    },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50),
                            contentColor = Color.White
                        )
                        ) { Text("Filtrar") }
                }
            )
        }

        Column(
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(onClick = { showDialogAgregar = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50),
                        contentColor = Color.White
                    )
                ) {
                    Text("Agregar")
                }

                Button(onClick = { showDialogBuscar = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50),
                        contentColor = Color.White
                    )
                    ) {
                    Text("Buscar")
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listaActualizada) { jugador ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.Transparent
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                                Text(jugador.nombre, fontSize = 18.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                                Text("${jugador.equipo} - #${jugador.numero}", fontSize = 14.sp, color = Color.Gray)
                            }

                            IconButton(
                                onClick = {//Se almacena el jugador completo para editarlo
                                    jugadorAEditar = jugador
                                    nombre = jugador.nombre
                                    numero = jugador.numero.toString()
                                    equipo = jugador.equipo
                                    posicion = jugador.posicion
                                    showDialogEditar = true
                                }
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Edit,
                                    contentDescription = "Editar",
                                    modifier = Modifier.size(18.dp),
                                    tint = Color(0xFF40A0FA)
                                )
                            }

                            IconButton(
                                onClick = { viewModel.eliminarJugador(jugador) }
                            ) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Delete,
                                    contentDescription = "Eliminar",
                                    modifier = Modifier.size(18.dp),
                                    tint = Color(0xFFDE3939))
                            }
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = Color(0x8DC4C4C4))
                }
            }
        }
    }
}