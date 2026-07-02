package com.example.gestoreventospayaso

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import android.provider.MediaStore
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.example.gestoreventospayaso.R
import android.graphics.Bitmap
import android.graphics.BitmapFactory


// ═══════════════════════════════════════════════════════════════════════
// COLORES GLOBALES DE LA APP
// ═══════════════════════════════════════════════════════════════════════
val AzulTurquesa  = Color(0xFF40E0D0)
val RojoChepillin = Color(0xFFD32F2F)
val FondoOscuro   = Color(0xFF0A0A0A)
val TarjetaOscura = Color(0xFF1E1E1E)
val VerdeImporte  = Color(0xFF4CAF50)
val AzulOscuro    = Color(0xFF1A237E)
val MoradoCalend  = Color(0xFF6A1B9A)
val AzulBoton     = Color(0xFF1565C0)
val VerdePDF      = Color(0xFF558B2F)
val VerdeWhatsApp = Color(0xFF2E7D32)
val NaranjaMapas  = Color(0xFFE65100)

// ═══════════════════════════════════════════════════════════════════════
// MODELO DE DATOS — campos basados en el PDF de Chepillín
// ═══════════════════════════════════════════════════════════════════════
data class Evento(
    val id           : Int    = 0,
    var nombreCliente: String = "",
    var direccion    : String = "",
    var telefono     : String = "",
    var fecha        : String = "",
    var hora         : String = "",
    var lugar        : String = "",
    var paquete      : String = "",
    var artista      : String = "",
    var botargas     : String = "",
    var duracion     : String = "1 hora",
    var costoTotal   : Double = 0.0,
    var anticipo     : Double = 0.0,
    var descripcion  : String = ""
) {
    // Propiedad calculada: lo que falta pagar
    val resta: Double get() = costoTotal - anticipo
}

// ═══════════════════════════════════════════════════════════════════════
// ENUM DE PANTALLAS — navegación sin Jetpack Navigation
// ═══════════════════════════════════════════════════════════════════════
enum class Pantalla { INICIO, LISTA, CALENDARIO, FORMULARIO, DETALLE }

// ═══════════════════════════════════════════════════════════════════════
// MAIN ACTIVITY
// ═══════════════════════════════════════════════════════════════════════

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AppChepillin() }
    }
}

// ═══════════════════════════════════════════════════════════════════════
// RAÍZ DE LA APP — controla qué pantalla se muestra
// ═══════════════════════════════════════════════════════════════════════
@Composable
fun AppChepillin() {

    // Lista reactiva de eventos (precargada con 2 ejemplos)
    val listaEventos = remember {
        mutableStateListOf(
            Evento(
                id = 1, nombreCliente = "Isaias Cabrera",
                direccion  = "Camino al Batan sn.72573, Lomas de San Miguel",
                telefono   = "2228441423",
                fecha      = "14/03/2026", hora = "5:30 pm",
                lugar      = "Lomas de San Miguel, Puebla",
                paquete    = "Show de maga + 3 botargas + equipo audio",
                artista    = "Maga Estrella",
                botargas   = "Bluey, Bingo, Rene",
                duracion   = "1 hora",
                costoTotal = 3800.0, anticipo = 1500.0,
                descripcion = "Cumpleaños infantil"
            ),
            Evento(
                id = 2, nombreCliente = "Empresa TechCorp",
                direccion  = "Blvd. Norte 55, Puebla",
                telefono   = "2229876543",
                fecha      = "22/06/2025", hora = "4:00 pm",
                lugar      = "Auditorio Central",
                paquete    = "Show corporativo completo",
                artista    = "Payaso Chepillín",
                botargas   = "Mickey, Minnie",
                duracion   = "2 horas",
                costoTotal = 7500.0, anticipo = 3000.0,
                descripcion = "Evento corporativo familiar"
            )
        )
    }

    var idContador         by remember { mutableStateOf(3) }
    var pantallaActual     by remember { mutableStateOf(Pantalla.INICIO) }
    var eventoSeleccionado by remember { mutableStateOf<Evento?>(null) }

    // Router principal — muestra la pantalla correcta según el estado
    when (pantallaActual) {

        Pantalla.INICIO -> PantallaInicio(
            onNavLista      = { pantallaActual = Pantalla.LISTA },
            onNavCalendario = { pantallaActual = Pantalla.CALENDARIO },
            onNavFormulario = {
                eventoSeleccionado = null
                pantallaActual     = Pantalla.FORMULARIO
            }
        )

        Pantalla.LISTA -> PantallaLista(
            eventos   = listaEventos,
            onVolver  = { pantallaActual = Pantalla.INICIO },
            onEditar  = { ev ->
                eventoSeleccionado = ev
                pantallaActual     = Pantalla.FORMULARIO
            },
            onBorrar  = { id -> listaEventos.removeAll { it.id == id } },
            onDetalle = { ev ->
                eventoSeleccionado = ev
                pantallaActual     = Pantalla.DETALLE
            }
        )

        Pantalla.CALENDARIO -> PantallaCalendario(
            eventos  = listaEventos,
            onVolver = { pantallaActual = Pantalla.INICIO },
            onNuevo  = { fechaElegida ->
                eventoSeleccionado = Evento(id = idContador, fecha = fechaElegida)
                pantallaActual     = Pantalla.FORMULARIO
            }
        )

        Pantalla.FORMULARIO -> PantallaFormulario(
            eventoInicial = eventoSeleccionado,
            onGuardar = { ev ->
                val idx = listaEventos.indexOfFirst { it.id == ev.id }
                if (idx >= 0) listaEventos[idx] = ev          // editar existente
                else {
                    listaEventos.add(ev.copy(id = idContador)) // agregar nuevo
                    idContador++
                }
                pantallaActual = Pantalla.LISTA
            },
            onCancelar = { pantallaActual = Pantalla.LISTA }
        )

        Pantalla.DETALLE -> PantallaDetalle(
            evento   = eventoSeleccionado!!,
            onVolver = { pantallaActual = Pantalla.LISTA }
        )
    }
}

// ═══════════════════════════════════════════════════════════════════════
// PANTALLA 1 — INICIO
// Logo + fecha de hoy + 6 botones de acceso rápido
// ═══════════════════════════════════════════════════════════════════════
@Composable
fun PantallaInicio(
    onNavLista: () -> Unit,
    onNavCalendario: () -> Unit,
    onNavFormulario: () -> Unit
) {
    val context = LocalContext.current

    val fechaHoy = remember {
        SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", Locale("es", "MX"))
            .format(Date())
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
    }

    // Launcher moderno para pedir el permiso de cámara y abrirla al concederlo
    val permisoCamaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            abrirCamaraDirecto(context)
        } else {
            Toast.makeText(context, "Se necesita permiso de cámara para continuar", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoOscuro)
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(12.dp))

        // Logo
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo Chepillín",
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(2.dp, AzulTurquesa, RoundedCornerShape(20.dp)),
            contentScale = ContentScale.FillWidth
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "GESTOR DE CONTRATOS",
            fontSize = 16.sp,
            color = AzulTurquesa,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(6.dp))

        // Fecha del día
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = TarjetaOscura),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = AzulTurquesa,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = fechaHoy,
                    fontSize = 14.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── FILA 1: Contratos + Calendario ──────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BotonInicio(
                icono = Icons.Default.Description,
                label = "Contratos",
                color = RojoChepillin,
                modifier = Modifier.weight(1f),
                onClick = onNavLista
            )
            BotonInicio(
                icono = Icons.Default.CalendarMonth,
                label = "Calendario",
                color = MoradoCalend,
                modifier = Modifier.weight(1f),
                onClick = onNavCalendario
            )
        }

        Spacer(Modifier.height(12.dp))

        // ── FILA 2: Nuevo contrato + Ver contratos ──────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BotonInicio(
                icono = Icons.Default.AddCircle,
                label = "Nuevo contrato",
                color = AzulBoton,
                modifier = Modifier.weight(1f),
                onClick = onNavFormulario
            )
            BotonInicio(
                icono = Icons.Default.PictureAsPdf,
                label = "Ver contratos",
                color = VerdePDF,
                modifier = Modifier.weight(1f),
                onClick = onNavLista
            )
        }

        Spacer(Modifier.height(12.dp))

        // ── FILA 3: WhatsApp + Google Maps ──────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Botón WhatsApp — fuerza que abra SOLO la app de WhatsApp
            BotonInicio(
                icono = Icons.Default.Chat,
                label = "WhatsApp",
                color = VerdeWhatsApp,
                modifier = Modifier.weight(1f),
                onClick = { abrirWhatsApp(context, "522224137290") }
            )
            // Botón Google Maps — fuerza que abra SOLO la app de Maps
            BotonInicio(
                icono = Icons.Default.Map,
                label = "Google Maps",
                color = NaranjaMapas,
                modifier = Modifier.weight(1f),
                onClick = { abrirGoogleMaps(context, 19.0414, 98.2063, "Puebla,México") }
            )
        }

        Spacer(Modifier.height(12.dp))

        // ── FILA 4: Cámara + Llamada ────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Botón Cámara — pide permiso si hace falta y abre la app de cámara
            BotonInicio(
                icono = Icons.Default.PhotoCamera,
                label = "Cámara",
                color = Color(0xFFFF9800),
                modifier = Modifier.weight(1f),
                onClick = {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                        == PackageManager.PERMISSION_GRANTED
                    ) {
                        abrirCamaraDirecto(context)
                    } else {
                        permisoCamaraLauncher.launch(Manifest.permission.CAMERA)
                    }
                }
            )
            // Botón Llamada — abre SOLO el marcador telefónico
            BotonInicio(
                icono = Icons.Default.Phone,
                label = "Llamada",
                color = Color(0xFF4CAF50),
                modifier = Modifier.weight(1f),
                onClick = { realizarLlamada(context) }
            )
        }

        Spacer(Modifier.height(24.dp))

        // ── Pie de página ────────────────────────────────────────────
        Text(
            "Espectáculos Chepillín · Puebla, México\n2224137290 · 2228089650",
            fontSize = 11.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
    }
}

// ── Función: abre SOLO la app de WhatsApp (normal o Business) ─────
fun abrirWhatsApp(context: Context, telefonoConLada: String) {
    val uri = Uri.parse("https://wa.me/$telefonoConLada")
    val intentNormal = Intent(Intent.ACTION_VIEW, uri).apply {
        setPackage("com.whatsapp")
    }
    try {
        context.startActivity(intentNormal)
    } catch (e: Exception) {
        try {
            val intentBusiness = Intent(Intent.ACTION_VIEW, uri).apply {
                setPackage("com.whatsapp.w4b")
            }
            context.startActivity(intentBusiness)
        } catch (e2: Exception) {
            Toast.makeText(context, "WhatsApp no está instalado", Toast.LENGTH_SHORT).show()
        }
    }
}

// ── Función: abre SOLO la app de Google Maps ───────────────────────
fun abrirGoogleMaps(context: Context, lat: Double, lng: Double, etiqueta: String) {
    val uri = Uri.parse("geo:$lat,$lng?q=$etiqueta")
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        setPackage("com.google.android.apps.maps")
    }
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Google Maps no está instalado", Toast.LENGTH_SHORT).show()
    }
}

// ── Función: abre la app de cámara del sistema para tomar una foto ─
fun abrirCamaraDirecto(context: Context) {
    try {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
        } else {
            Toast.makeText(context, "No se encontró una aplicación de cámara", Toast.LENGTH_SHORT).show()
        }
    } catch (e: Exception) {
        Toast.makeText(context, "Error al abrir la cámara: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

// ── Función: abre SOLO el marcador telefónico ──────────────────────
fun realizarLlamada(context: Context) {
    try {
        val numeroTelefono = "2224137290"
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$numeroTelefono")
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Error al realizar la llamada: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

// Botón cuadrado reutilizable para la pantalla de inicio
@Composable
fun BotonInicio(
    icono   : ImageVector,
    label   : String,
    color   : Color,
    modifier: Modifier = Modifier,
    onClick : () -> Unit
) {
    Button(
        onClick  = onClick,
        modifier = modifier.aspectRatio(1f),
        colors   = ButtonDefaults.buttonColors(containerColor = color),
        shape    = RoundedCornerShape(18.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier            = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector        = icono,
                contentDescription = label,
                tint               = Color.White,
                modifier           = Modifier.size(34.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text       = label,
                color      = Color.White,
                fontSize   = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign  = TextAlign.Center,
                lineHeight = 15.sp
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════
// PANTALLA 2 — LISTA DE CONTRATOS
// LazyColumn con tarjetas; botones Editar, Borrar, PDF por tarjeta
// ═══════════════════════════════════════════════════════════════════════
@Composable
fun PantallaLista(
    eventos  : List<Evento>,
    onVolver : () -> Unit,
    onEditar : (Evento) -> Unit,
    onBorrar : (Int) -> Unit,
    onDetalle: (Evento) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoOscuro)
            .safeDrawingPadding()
    ) {
        // ── Barra superior ───────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(TarjetaOscura)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = Color.White)
            }
            Text(
                "Contratos activos",
                color      = Color.White,
                fontSize   = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            // Contador de contratos
            Box(
                modifier = Modifier
                    .background(RojoChepillin, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    "${eventos.size}",
                    color      = Color.White,
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
        }

        // ── Lista vacía ──────────────────────────────────────────────
        if (eventos.isEmpty()) {
            Box(
                modifier        = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.EventBusy,
                        contentDescription = null,
                        tint     = Color.Gray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Sin contratos activos",
                        color    = Color.Gray,
                        fontSize = 16.sp
                    )
                }
            }
        } else {
            // ── LazyColumn: lista eficiente de tarjetas ──────────────
            LazyColumn(
                modifier            = Modifier.fillMaxSize(),
                contentPadding      = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(eventos, key = { it.id }) { ev ->
                    TarjetaEvento(
                        evento    = ev,
                        onEditar  = { onEditar(ev) },
                        onBorrar  = { onBorrar(ev.id) },
                        onDetalle = { onDetalle(ev) },
                        onPdf     = { generarPdf(context, ev) }
                    )
                }
            }
        }
    }
}

// Tarjeta individual de cada evento
@Composable
fun TarjetaEvento(
    evento   : Evento,
    onEditar : () -> Unit,
    onBorrar : () -> Unit,
    onDetalle: () -> Unit,
    onPdf    : () -> Unit
) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .clickable { onDetalle() },
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = TarjetaOscura),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // Nombre del cliente + íconos de acción
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    text       = evento.nombreCliente,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 16.sp,
                    color      = AzulTurquesa,
                    modifier   = Modifier.weight(1f)
                )
                // Botón PDF
                IconButton(onClick = onPdf, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Default.PictureAsPdf, "PDF",
                        tint = Color(0xFFFF6D00), modifier = Modifier.size(22.dp))
                }
                // Botón Editar
                IconButton(onClick = onEditar, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Default.Edit, "Editar",
                        tint = Color(0xFFFFEB3B), modifier = Modifier.size(20.dp))
                }
                // Botón Borrar
                IconButton(onClick = onBorrar, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Default.Delete, "Borrar",
                        tint = Color(0xFFFF5252), modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(6.dp))
            HorizontalDivider(color = Color.DarkGray)
            Spacer(Modifier.height(6.dp))

            // Datos del evento
            FilaInfoTarjeta(Icons.Default.CalendarMonth, "Fecha", "${evento.fecha}  |  ${evento.hora}")
            FilaInfoTarjeta(Icons.Default.LocationOn,    "Lugar", evento.lugar)
            FilaInfoTarjeta(Icons.Default.Phone,         "Tel.",  evento.telefono)

            Spacer(Modifier.height(8.dp))

            // Resumen financiero
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ResumenFinanciero("Total",    "\$${evento.costoTotal}")
                ResumenFinanciero("Anticipo", "\$${evento.anticipo}")
                ResumenFinanciero("Resta",    "\$${evento.resta}", VerdeImporte)
            }
        }
    }
}

@Composable
fun FilaInfoTarjeta(icono: ImageVector, etiqueta: String, valor: String) {
    Row(
        modifier          = Modifier.padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, null, tint = AzulTurquesa, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("$etiqueta: ", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(valor,          color = Color.White,     fontSize = 12.sp)
    }
}

@Composable
fun ResumenFinanciero(label: String, valor: String, color: Color = Color.White) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color.Gray,  fontSize = 11.sp)
        Text(valor, color = color,       fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

// ═══════════════════════════════════════════════════════════════════════
// PANTALLA 3 — CALENDARIO
// Grilla del mes actual, días con evento marcados en rojo
// ═══════════════════════════════════════════════════════════════════════
@Composable
fun PantallaCalendario(
    eventos: List<Evento>,
    onVolver: () -> Unit,
    onNuevo: (String) -> Unit
) {
    // Estado para el mes y año actual
    var mesActual by remember { mutableStateOf(Calendar.getInstance().get(Calendar.MONTH)) }
    var anioActual by remember { mutableStateOf(Calendar.getInstance().get(Calendar.YEAR)) }

    // Fecha de hoy para referencia
    val hoy = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
    val mesHoy = Calendar.getInstance().get(Calendar.MONTH)
    val anioHoy = Calendar.getInstance().get(Calendar.YEAR)

    // Días del mes que tienen al menos un evento
    val diasConEvento = eventos.mapNotNull {
        try {
            val partes = it.fecha.split("/")
            if (partes.size == 3) {
                val dia = partes[0].trim().toIntOrNull()
                val mes = partes[1].trim().toIntOrNull()
                val anio = partes[2].trim().toIntOrNull()
                if (dia != null && mes != null && anio != null) {
                    Triple(dia, mes, anio)
                } else null
            } else null
        } catch (e: Exception) {
            null
        }
    }.toSet()

    // Calcular días del mes
    val cal = Calendar.getInstance().apply {
        set(anioActual, mesActual, 1)
    }
    val primerDiaSemana = (cal.get(Calendar.DAY_OF_WEEK) - 1)
    val totalDias = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

    val nombreMes = remember(anioActual, mesActual) {
        val formato = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale("es", "MX"))
        formato.format(cal.time)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }
    }

    // Función para cambiar de mes
    fun cambiarMes(delta: Int) {
        val nuevaFecha = Calendar.getInstance().apply {
            set(anioActual, mesActual, 1)
            add(Calendar.MONTH, delta)
        }
        mesActual = nuevaFecha.get(Calendar.MONTH)
        anioActual = nuevaFecha.get(Calendar.YEAR)
    }

    // Función para ir al mes actual
    fun irAlMesActual() {
        mesActual = mesHoy
        anioActual = anioHoy
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoOscuro)
            .safeDrawingPadding()
    ) {
        // ── Barra superior con navegación ──────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(TarjetaOscura)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Botón Volver
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = Color.White)
            }

            // Título y mes actual
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Calendario de Eventos",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    nombreMes,
                    color = AzulTurquesa,
                    fontSize = 13.sp
                )
            }

            // Botones de navegación entre meses
            IconButton(onClick = { cambiarMes(-1) }) {
                Icon(Icons.Default.ArrowBack, "Mes anterior", tint = AzulTurquesa)
            }
            IconButton(onClick = { cambiarMes(1) }) {
                Icon(Icons.Default.ArrowForward, "Mes siguiente", tint = AzulTurquesa)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // ── Botón "Ir al mes actual" ──────────────────────────
            Button(
                onClick = { irAlMesActual() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulTurquesa),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Today, null, tint = Color.Black, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Ir al mes actual", color = Color.Black, fontWeight = FontWeight.Bold)
            }

            // ── Encabezado días de la semana ─────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("Dom", "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb").forEach { dia ->
                    Text(
                        text = dia,
                        color = AzulTurquesa,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = AzulTurquesa.copy(alpha = 0.3f))
            Spacer(Modifier.height(8.dp))

            // ── Grilla del mes ──────────────────────────────────────
            var diaContador = 1
            for (semana in 0..5) {
                if (diaContador > totalDias) break
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    for (col in 0..6) {
                        val posicion = semana * 7 + col
                        if (posicion < primerDiaSemana || diaContador > totalDias) {
                            // Celda vacía
                            Box(modifier = Modifier.weight(1f).height(50.dp))
                        } else {
                            val d = diaContador
                            val esHoy = (d == hoy && mesActual == mesHoy && anioActual == anioHoy)
                            val tieneEvento = diasConEvento.contains(Triple(d, mesActual + 1, anioActual))
                            val fechaStr = String.format("%02d/%02d/%04d",
                                d, mesActual + 1, anioActual)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .padding(2.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            esHoy -> AzulTurquesa
                                            tieneEvento -> RojoChepillin.copy(alpha = 0.7f)
                                            else -> TarjetaOscura.copy(alpha = 0.5f)
                                        }
                                    )
                                    .clickable { onNuevo(fechaStr) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = d.toString(),
                                        color = if (esHoy) Color.Black else Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = if (esHoy || tieneEvento)
                                            FontWeight.Bold
                                        else FontWeight.Normal
                                    )
                                    if (tieneEvento) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .background(Color.Yellow, CircleShape)
                                        )
                                    }
                                }
                            }
                            diaContador++
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
            }

            Spacer(Modifier.height(20.dp))

            // ── Leyenda ──────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                LeyendaItem(AzulTurquesa, "Hoy")
                LeyendaItem(RojoChepillin.copy(alpha = 0.7f), "Evento")
                LeyendaItem(TarjetaOscura.copy(alpha = 0.5f), "Sin evento")
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = Color.DarkGray)
            Spacer(Modifier.height(12.dp))

            // ── Lista de eventos del mes ──────────────────────────────
            Text(
                "Eventos este mes",
                color = AzulTurquesa,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))

            // Filtrar eventos del mes actual
            val eventosMes = eventos.filter {
                try {
                    val partes = it.fecha.split("/")
                    if (partes.size == 3) {
                        val mes = partes[1].trim().toIntOrNull()
                        mes == mesActual + 1
                    } else false
                } catch (e: Exception) {
                    false
                }
            }

            if (eventosMes.isEmpty()) {
                Text(
                    "No hay eventos este mes",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(8.dp)
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(eventosMes) { ev ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(TarjetaOscura, RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Event, null,
                                tint = RojoChepillin, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(ev.nombreCliente, color = Color.White,
                                    fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("${ev.fecha} · ${ev.hora} · ${ev.lugar}",
                                    color = Color.Gray, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeyendaItem(color: Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).background(color, RoundedCornerShape(3.dp)))
        Spacer(Modifier.width(5.dp))
        Text(texto, color = Color.LightGray, fontSize = 11.sp)
    }
}

// ═══════════════════════════════════════════════════════════════════════
// PANTALLA 4 — FORMULARIO
// Campos basados en el PDF de Chepillín: datos del cliente,
// fecha/hora/lugar, detalles del show, importes
// ═══════════════════════════════════════════════════════════════════════
@Composable
fun PantallaFormulario(
    eventoInicial: Evento?,
    onGuardar    : (Evento) -> Unit,
    onCancelar   : () -> Unit
) {
    // Estado de cada campo, inicializado con valores existentes si se edita
    var nombreCliente by remember { mutableStateOf(eventoInicial?.nombreCliente ?: "") }
    var direccion     by remember { mutableStateOf(eventoInicial?.direccion     ?: "") }
    var telefono      by remember { mutableStateOf(eventoInicial?.telefono      ?: "") }
    var fecha         by remember { mutableStateOf(eventoInicial?.fecha         ?: "") }
    var hora          by remember { mutableStateOf(eventoInicial?.hora          ?: "") }
    var lugar         by remember { mutableStateOf(eventoInicial?.lugar         ?: "") }
    var paquete       by remember { mutableStateOf(eventoInicial?.paquete       ?: "") }
    var artista       by remember { mutableStateOf(eventoInicial?.artista       ?: "") }
    var botargas      by remember { mutableStateOf(eventoInicial?.botargas      ?: "") }
    var duracion      by remember { mutableStateOf(eventoInicial?.duracion      ?: "1 hora") }
    var costoTotal    by remember { mutableStateOf(eventoInicial?.costoTotal?.toString() ?: "") }
    var anticipo      by remember { mutableStateOf(eventoInicial?.anticipo?.toString()   ?: "") }
    var descripcion   by remember { mutableStateOf(eventoInicial?.descripcion   ?: "") }

    val esNuevo = eventoInicial == null

    // Colores de los campos de texto
    val coloresCampo = OutlinedTextFieldDefaults.colors(
        focusedBorderColor   = AzulTurquesa,
        unfocusedBorderColor = Color.Gray,
        focusedLabelColor    = AzulTurquesa,
        unfocusedLabelColor  = Color.LightGray,
        focusedTextColor     = Color.White,
        unfocusedTextColor   = Color.White,
        cursorColor          = AzulTurquesa
    )

    // Calcula la resta en tiempo real mientras el usuario escribe
    val total  = costoTotal.toDoubleOrNull() ?: 0.0
    val ant    = anticipo.toDoubleOrNull()   ?: 0.0
    val resta  = total - ant

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoOscuro)
            .safeDrawingPadding()
    ) {
        // ── Barra superior ───────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(TarjetaOscura)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onCancelar) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Cancelar", tint = Color.White)
            }
            Text(
                if (esNuevo) "Nueva Orden de Espectáculo" else "Editar Orden",
                color      = Color.White,
                fontSize   = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // ── Formulario con scroll ────────────────────────────────────
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // SECCIÓN 1: Datos del cliente
            SeccionFormulario("DATOS DEL CLIENTE")
            CampoTexto("Nombre del cliente *", nombreCliente, coloresCampo) { nombreCliente = it }
            CampoTexto("Dirección completa",   direccion,     coloresCampo) { direccion = it }
            CampoTexto("Teléfono",             telefono,      coloresCampo) { telefono = it }

            // SECCIÓN 2: Fecha y lugar
            SeccionFormulario("FECHA Y LUGAR")
            CampoTexto("Fecha (DD/MM/AAAA) *", fecha,  coloresCampo) { fecha = it }
            CampoTexto("Hora del evento",       hora,   coloresCampo) { hora = it }
            CampoTexto("Lugar / Salón *",       lugar,  coloresCampo) { lugar = it }

            // SECCIÓN 3: Detalles del espectáculo
            SeccionFormulario("DETALLES DEL ESPECTÁCULO")
            CampoTexto("Paquete contratado",            paquete,    coloresCampo) { paquete = it }
            CampoTexto("Artista / Show principal",      artista,    coloresCampo) { artista = it }
            CampoTexto("Botargas (separar con coma)",   botargas,   coloresCampo) { botargas = it }
            CampoTexto("Duración del show",             duracion,   coloresCampo) { duracion = it }
            CampoTexto("Descripción / notas adicionales", descripcion, coloresCampo) { descripcion = it }

            // SECCIÓN 4: Pago
            SeccionFormulario("DESGLOSE DE PAGO")
            CampoTexto("Costo total del paquete (\$)", costoTotal, coloresCampo) { costoTotal = it }
            CampoTexto("Anticipo recibido (\$)",        anticipo,   coloresCampo) { anticipo = it }

            // Resta calculada en tiempo real
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B5E20)),
                shape  = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text("Resta por cobrar:",
                        color = Color.White, fontSize = 15.sp)
                    Text("\$${"%.2f".format(resta)} MXN",
                        color = VerdeImporte, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(8.dp))
        }

        // ── Botón Guardar ────────────────────────────────────────────
        Button(
            onClick = {
                val nuevo = Evento(
                    id            = eventoInicial?.id ?: 0,
                    nombreCliente = nombreCliente,
                    direccion     = direccion,
                    telefono      = telefono,
                    fecha         = fecha,
                    hora          = hora,
                    lugar         = lugar,
                    paquete       = paquete,
                    artista       = artista,
                    botargas      = botargas,
                    duracion      = duracion,
                    costoTotal    = costoTotal.toDoubleOrNull() ?: 0.0,
                    anticipo      = anticipo.toDoubleOrNull()   ?: 0.0,
                    descripcion   = descripcion
                )
                onGuardar(nuevo)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RojoChepillin),
            shape  = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Save, null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text(
                "Guardar orden de espectáculo",
                color      = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize   = 16.sp
            )
        }
    }
}

// Encabezado de sección dentro del formulario
@Composable
fun SeccionFormulario(titulo: String) {
    Column {
        Spacer(Modifier.height(6.dp))
        Text(
            text       = titulo,
            color      = AzulTurquesa,
            fontWeight = FontWeight.Bold,
            fontSize   = 12.sp,
            letterSpacing = 1.5.sp
        )
        HorizontalDivider(
            color     = AzulTurquesa.copy(alpha = 0.4f),
            thickness = 1.dp
        )
        Spacer(Modifier.height(2.dp))
    }
}

// Campo de texto reutilizable
@Composable
fun CampoTexto(
    label   : String,
    valor   : String,
    colores : TextFieldColors,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value         = valor,
        onValueChange = onChange,
        label         = { Text(label, fontSize = 13.sp) },
        colors        = colores,
        modifier      = Modifier.fillMaxWidth(),
        shape         = RoundedCornerShape(12.dp),
        singleLine    = label.contains("notas").not()
    )
}

// ═══════════════════════════════════════════════════════════════════════
// PANTALLA 5 — DETALLE DEL CONTRATO
// Vista previa al estilo del PDF + botón para generar el PDF real
// ═══════════════════════════════════════════════════════════════════════
@Composable
fun PantallaDetalle(evento: Evento, onVolver: () -> Unit) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoOscuro)
            .safeDrawingPadding()
    ) {
        // ── Barra superior ───────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(TarjetaOscura)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = Color.White)
            }
            Text(
                "Orden de Espectáculo",
                color      = Color.White,
                fontSize   = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // ── Contenido con scroll ─────────────────────────────────────
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // Encabezado visual del contrato
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors   = CardDefaults.cardColors(containerColor = AzulOscuro),
                shape    = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier            = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "ESPECTÁCULOS CHEPILLÍN",
                        color      = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 18.sp
                    )
                    Text(
                        "ORDEN DE ESPECTÁCULO PARTICULAR",
                        color    = AzulTurquesa,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Datos del contrato al estilo tabla
            SeccionDetalle("DATOS DEL CLIENTE")
            FilaDato("Nombre",     evento.nombreCliente)
            FilaDato("Dirección",  evento.direccion)
            FilaDato("Teléfono",   evento.telefono)

            SeccionDetalle("EVENTO")
            FilaDato("Fecha",    evento.fecha)
            FilaDato("Hora",     evento.hora)
            FilaDato("Lugar",    evento.lugar)

            SeccionDetalle("ESPECTÁCULO")
            FilaDato("Paquete",   evento.paquete)
            FilaDato("Artista",   evento.artista)
            FilaDato("Botargas",  evento.botargas)
            FilaDato("Duración",  evento.duracion)
            FilaDato("Notas",     evento.descripcion)

            SeccionDetalle("DESGLOSE DE PAGO")
            FilaDato("Costo total",  "\$${evento.costoTotal} MXN")
            FilaDato("Anticipo",     "\$${evento.anticipo} MXN")

            // Resta destacada
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors   = CardDefaults.cardColors(containerColor = Color(0xFF1B5E20)),
                shape    = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("RESTA:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("\$${evento.resta} MXN", color = VerdeImporte,
                        fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }

            Spacer(Modifier.height(12.dp))

            // Términos y condiciones (resumen del PDF)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors   = CardDefaults.cardColors(containerColor = TarjetaOscura),
                shape    = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Términos y condiciones",
                        color = AzulTurquesa, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    val terminos = listOf(
                        "1. Tolerancia de 30 min por traslado.",
                        "5. El espectáculo se liquida antes de iniciar.",
                        "6. El costo no varía por causas ajenas a Chepillín.",
                        "7. Esta orden tiene validez legal al ser enviada."
                    )
                    terminos.forEach {
                        Text(it, color = Color.Gray, fontSize = 11.sp,
                            modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }
        }

        // ── Botón generar PDF ────────────────────────────────────────
        Button(
            onClick  = { generarPdf(context, evento) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VerdePDF),
            shape  = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.PictureAsPdf, null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text(
                "Generar PDF del contrato",
                color      = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize   = 16.sp
            )
        }
    }
}

@Composable
fun SeccionDetalle(titulo: String) {
    Spacer(Modifier.height(10.dp))
    Text(
        text       = titulo,
        color      = AzulTurquesa,
        fontWeight = FontWeight.Bold,
        fontSize   = 11.sp,
        letterSpacing = 1.sp
    )
    HorizontalDivider(color = AzulTurquesa.copy(alpha = 0.3f))
    Spacer(Modifier.height(4.dp))
}

@Composable
fun FilaDato(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Text(
            text       = etiqueta,
            color      = Color.LightGray,
            fontWeight = FontWeight.Bold,
            fontSize   = 13.sp,
            modifier   = Modifier.width(110.dp)
        )
        Text(
            text     = valor,
            color    = Color.White,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )
    }
    HorizontalDivider(color = Color.DarkGray.copy(alpha = 0.4f))
}

// ═══════════════════════════════════════════════════════════════════════
// GENERADOR DE PDF
// Usa android.graphics.pdf.PdfDocument (API nativa, sin librerías)
// Produce un archivo A4 con el formato del contrato de Chepillín
// Se guarda en /Descargas/ y se abre automáticamente
// ═══════════════════════════════════════════════════════════════════════
fun generarPdf(context: Context, evento: Evento) {
    try {
        val pdf = PdfDocument()
        val info = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(info)
        val cv: Canvas = page.canvas

        // ── Definir pinturas (Paint) ─────────────────────────────────────
        val pTitulo = Paint().apply {
            textSize = 20f
            isFakeBoldText = true
            color = android.graphics.Color.rgb(26, 35, 126)
        }
        val pSubtitulo = Paint().apply {
            textSize = 11f
            color = android.graphics.Color.rgb(0, 121, 107)
        }
        val pSeccion = Paint().apply {
            textSize = 11f
            isFakeBoldText = true
            color = android.graphics.Color.rgb(0, 121, 107)
        }
        val pLabel = Paint().apply {
            textSize = 11f
            isFakeBoldText = true
            color = android.graphics.Color.DKGRAY
        }
        val pValor = Paint().apply {
            textSize = 11f
            color = android.graphics.Color.BLACK
        }
        val pVerde = Paint().apply {
            textSize = 13f
            isFakeBoldText = true
            color = android.graphics.Color.rgb(27, 94, 32)
        }
        val pPequeno = Paint().apply {
            textSize = 9f
            color = android.graphics.Color.GRAY
        }
        val pLinea = Paint().apply {
            color = android.graphics.Color.LTGRAY
            strokeWidth = 0.7f
        }
        val pLineaAzul = Paint().apply {
            color = android.graphics.Color.rgb(0, 121, 107)
            strokeWidth = 1f
        }

        var y = 50f
        val margenIzq = 40f
        val colValor = 200f
        val anchoLinea = 555f

        // ── Encabezado ───────────────────────────────────────────────────
        cv.drawText("ESPECTÁCULOS CHEPILLÍN", margenIzq + 80, y, pTitulo)
        y += 22f
        cv.drawText("ORDEN DE ESPECTÁCULO PARTICULAR", margenIzq + 100, y, pSubtitulo)
        y += 6f
        cv.drawLine(margenIzq, y, anchoLinea, y, pLineaAzul)
        y += 18f

        // ── Función local para dibujar una fila ─────────────────────────
        fun fila(label: String, valor: String) {
            cv.drawText(label, margenIzq, y, pLabel)
            cv.drawText(valor, colValor, y, pValor)
            y += 16f
            cv.drawLine(margenIzq, y, anchoLinea, y, pLinea)
            y += 8f
        }

        fun seccion(titulo: String) {
            y += 6f
            cv.drawText(titulo, margenIzq, y, pSeccion)
            y += 4f
            cv.drawLine(margenIzq, y, anchoLinea, y, pLineaAzul)
            y += 12f
        }

        // ── Datos del contrato ───────────────────────────────────────────
        seccion("DATOS DEL CLIENTE")
        fila("Nombre", evento.nombreCliente)
        fila("Dirección", evento.direccion)
        fila("Teléfono", evento.telefono)

        seccion("FECHA Y LUGAR")
        fila("Fecha", evento.fecha)
        fila("Hora", evento.hora)
        fila("Lugar", evento.lugar)

        seccion("DETALLES DEL ESPECTÁCULO")
        fila("Paquete", evento.paquete)
        fila("Artista", evento.artista)
        fila("Botargas", evento.botargas)
        fila("Duración", evento.duracion)
        fila("Notas", evento.descripcion)

        seccion("DESGLOSE DE PAGO")
        y += 4f
        cv.drawText("Costo total:   $${evento.costoTotal} MXN", margenIzq, y, pVerde)
        y += 18f
        cv.drawText("Anticipo:      $${evento.anticipo} MXN", margenIzq, y, pVerde)
        y += 18f
        cv.drawText("RESTA:         $${evento.resta} MXN", margenIzq, y,
            pVerde.apply { textSize = 15f })
        y += 24f

        cv.drawLine(margenIzq, y, anchoLinea, y, pLineaAzul)
        y += 14f

        val terminos = listOf(
            "1. Todos nuestros artistas tienen tolerancia de 30 min por motivos de traslado.",
            "2. Una vez recibida esta orden digital será revisada para confirmar datos.",
            "3. El espectáculo contratado será liquidado en su totalidad antes de iniciar.",
            "4. El costo no podrá variar por retraso, falla eléctrica, lluvia o causas ajenas.",
            "5. Esta orden tiene validez legal al ser enviada al contratante.",
            "6. El contratante acepta condiciones y datos para fines comerciales o legales."
        )
        terminos.forEach { t ->
            cv.drawText(t, margenIzq, y, pPequeno)
            y += 13f
        }

        y += 10f
        cv.drawLine(margenIzq, y, anchoLinea, y, pLinea)
        y += 12f
        cv.drawText("Tels: 2224137290  ·  2228089650  ·  5513306432", margenIzq, y, pPequeno)
        y += 13f
        cv.drawText("alegriafiestatv@gmail.com  ·  TikTok: chucho romero  ·  FB: Espectaculo ChepillinTv Mx",
            margenIzq, y, pPequeno)

        pdf.finishPage(page)

        // ── Guardar archivo en Descargas ─────────────────────────────────
        val nombreArchivo = "Chepillin_${evento.nombreCliente.replace(" ", "_")}_${evento.fecha.replace("/", "-")}.pdf"

        // Crear carpeta Descargas si no existe
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!downloadsDir.exists()) {
            downloadsDir.mkdirs()
        }

        val archivo = File(downloadsDir, nombreArchivo)

        // Guardar el PDF
        pdf.writeTo(FileOutputStream(archivo))
        pdf.close()

        // Mostrar mensaje de éxito
        Toast.makeText(context, "✅ PDF guardado en:\n${archivo.absolutePath}", Toast.LENGTH_LONG).show()

        // Abrir el PDF
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                archivo
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "PDF guardado pero no se pudo abrir:\n${e.message}", Toast.LENGTH_SHORT).show()
        }

    } catch (e: Exception) {
        Toast.makeText(context, "❌ Error al generar PDF:\n${e.message}", Toast.LENGTH_LONG).show()
        e.printStackTrace()
    }
}
// ═══════════════════════════════════════════════════════════════════════
// PREVIEW
// ═══════════════════════════════════════════════════════════════════════
@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    AppChepillin()
}


