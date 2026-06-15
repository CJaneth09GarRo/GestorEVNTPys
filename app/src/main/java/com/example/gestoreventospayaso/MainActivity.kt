package com.example.gestoreventospayaso

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ===============================
// CLASE EVENTO
// ===============================
data class Evento(
    val id: Int,
    var nombreCliente: String,
    var fecha: String,
    var lugar: String,
    var pago: Double,
    var descripcion: String
)

// ===============================
// MAIN ACTIVITY
// ===============================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Componentes()
        }
    }
}

// ===============================
// IMAGEN LOGO
// ===============================
@Composable
fun LogoChepillin() {
    Image(
        painter = painterResource(id = R.drawable.chepillin_logo),
        contentDescription = "Logo Chepillín Espectáculos Infantiles",
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(8.dp)),
        contentScale = ContentScale.FillWidth
    )
    Spacer(modifier = Modifier.height(12.dp))
}

// ===============================
// SUBTITULO
// ===============================
@Composable
fun Subtitulo() {
    Text(
        text = "GESTOR DE CONTRATOS",
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        color = Color(0xFF40E0D0),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
    )
}

// ===============================
// BOTON AGREGAR
// ===============================
@Composable
fun BotonAgregar(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFD32F2F)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = "+ Agregar nuevo evento",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}

// ===============================
// TARJETA EVENTO
// ===============================
@Composable
fun TarjetaEvento(
    evento: Evento,
    onEditar: () -> Unit,
    onBorrar: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1E1E1E)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = evento.nombreCliente,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF40E0D0)
                )

                Row {
                    TextButton(
                        onClick = onEditar,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFFEB3B))
                    ) {
                        Text("Editar", fontWeight = FontWeight.Medium)
                    }

                    TextButton(
                        onClick = onBorrar,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFF5252))
                    ) {
                        Text("Borrar", fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Fecha: " + evento.fecha,
                fontSize = 13.sp,
                color = Color.LightGray
            )

            Text(
                text = "Lugar: " + evento.lugar,
                fontSize = 13.sp,
                color = Color.LightGray
            )

            Text(
                text = "Pago: $" + evento.pago + " MXN",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4CAF50)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = evento.descripcion,
                fontSize = 13.sp,
                color = Color.Gray
            )
        }
    }
}

// ===============================
// DIALOGO FORMULARIO
// ===============================
@Composable
fun DialogoEvento(
    eventoInicial: Evento?,
    onGuardar: (String, String, String, Double, String) -> Unit,
    onCancelar: () -> Unit
) {
    var cliente by remember { mutableStateOf(eventoInicial?.nombreCliente ?: "") }
    var fecha by remember { mutableStateOf(eventoInicial?.fecha ?: "") }
    var lugar by remember { mutableStateOf(eventoInicial?.lugar ?: "") }
    var pago by remember { mutableStateOf(eventoInicial?.pago?.toString() ?: "") }
    var descripcion by remember { mutableStateOf(eventoInicial?.descripcion ?: "") }

    AlertDialog(
        onDismissRequest = onCancelar,
        containerColor = Color(0xFF222222),
        titleContentColor = Color.White,
        title = {
            Text(
                text = if (eventoInicial == null) "Nuevo Evento Infantil" else "Editar Evento",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val textFieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF40E0D0),
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = Color(0xFF40E0D0),
                    unfocusedLabelColor = Color.LightGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )

                OutlinedTextField(value = cliente, onValueChange = { cliente = it }, label = { Text("Cliente") }, colors = textFieldColors)
                OutlinedTextField(value = fecha, onValueChange = { fecha = it }, label = { Text("Fecha (DD/MM/AAAA)") }, colors = textFieldColors)
                OutlinedTextField(value = lugar, onValueChange = { lugar = it }, label = { Text("Lugar") }, colors = textFieldColors)
                OutlinedTextField(value = pago, onValueChange = { pago = it }, label = { Text("Pago ($)") }, colors = textFieldColors)
                OutlinedTextField(value = descripcion, onValueChange = { descripcion = it }, label = { Text("Descripción del show") }, colors = textFieldColors)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val dinero = pago.toDoubleOrNull() ?: 0.0
                    onGuardar(cliente, fecha, lugar, dinero, descripcion)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF40E0D0))
            ) {
                Text("Guardar", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text("Cancelar", color = Color.LightGray)
            }
        }
    )
}

// ==============================================================================================
// COMPONENTES PRINCIPALES (Aquí esta el arreglo, una lista global de eventos y el scroll de columna)
// ==============================================================================================
@Composable
fun Componentes() {
    // Lista de arreglos reactiva local (inicializada con 2 eventos por defecto)
    val listaDeEventos = remember {
        mutableStateListOf(
            Evento(
                1,
                "Familia García",
                "15/06/2025",
                "Salón Versalles",
                2500.0,
                "Cumpleaños 5 años"
            ),
            Evento(
                2,
                "Empresa TechCorp",
                "22/06/2025",
                "Auditorio Central",
                5000.0,
                "Evento corporativo"
            )
        )
    }

    // Variables de control de ID y dialogos
    var idContador by remember { mutableStateOf(3) }
    var mostrarDialogo by remember { mutableStateOf(false) }
    var eventoEditar by remember { mutableStateOf<Evento?>(null) }

    // Función de apertura para agregar un elemento al arreglo
    fun funcionAgregar(nom: String, fec: String, lug: String, pag: Double, desc: String) {
        val nuevo = Evento(idContador, nom, fec, lug, pag, desc)
        listaDeEventos.add(nuevo)
        idContador++ // Incrementa el contador del arreglo
    }

    // Función de apertura para modificar un elemento en el arreglo
    fun funcionEditar(idBuscar: Int, nom: String, fec: String, lug: String, pag: Double, desc: String) {
        var posicionEncontrada = -1
        for (i in 0 until listaDeEventos.size) {
            if (listaDeEventos[i].id == idBuscar) {
                posicionEncontrada = i
            }
        }
        if (posicionEncontrada != -1) {
            listaDeEventos[posicionEncontrada] =
                Evento(idBuscar, nom, fec, lug, pag, desc)
        }
    }

    // Función de apertura para eliminar un elemento del arreglo
    fun funcionBorrar(idBuscar: Int) {
        var posicionEliminar = -1
        for (i in 0 until listaDeEventos.size) {
            if (listaDeEventos[i].id == idBuscar) {
                posicionEliminar = i
            }
        }
        if (posicionEliminar != -1) {
            listaDeEventos.removeAt(posicionEliminar)
        }
    }

    // Contenedor principal con Scroll llamativo y directo tal como en la captura del monitor
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A))
            .padding(horizontal = 20.dp, vertical = 35.dp)
            .border(2.dp, Color(0xFF40E0D0), RoundedCornerShape(16.dp))
            .padding(12.dp)
            .verticalScroll(state = rememberScrollState()) // Scroll de columna
    ) {
        LogoChepillin()
        Subtitulo()

        BotonAgregar(
            onClick = {
                eventoEditar = null
                mostrarDialogo = true
            }
        )

        // Renderizado del arreglo mediante un ciclo tradicional de programación (For Each)
        if (listaDeEventos.isEmpty()) {
            Text(
                text = "Sin eventos activos. Organiza un show.",
                textAlign = TextAlign.Center,
                color = Color.Gray,
                modifier = Modifier.fillMaxWidth().padding(top = 40.dp)
            )
        } else {
            listaDeEventos.forEach { objetoEvento ->
                TarjetaEvento(
                    evento = objetoEvento,
                    onEditar = {
                        eventoEditar = objetoEvento
                        mostrarDialogo = true
                    },
                    onBorrar = {
                        funcionBorrar(objetoEvento.id)
                    }
                )
            }
        }
    }

    // Despliegue seguro del diálogo condicional
    if (mostrarDialogo) {
        DialogoEvento(
            eventoInicial = eventoEditar,
            onGuardar = { c, f, l, p, d ->
                val temporal = eventoEditar
                if (temporal == null) {
                    funcionAgregar(c, f, l, p, d)
                } else {
                    funcionEditar(temporal.id, c, f, l, p, d)
                }
                mostrarDialogo = false
            },
            onCancelar = {
                mostrarDialogo = false
            }
        )
    }
}

// ===============================
// PREVIEW
// ===============================
@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Componentes()
}