package com.example.yallega

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.yallega.ui.theme.YaLLegaTheme
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            YaLLegaTheme {

                /* ---------------- ESTADOS UI ---------------- */

                var mostrarIda by remember { mutableStateOf(true) }
                var mostrarRegreso by remember { mutableStateOf(true) }
                var sentidoActual by remember { mutableStateOf(SentidoRuta.IDA) }
                var menuExpandido by remember { mutableStateOf(false) }

                /* ---------------- PARADAS RUTA 51 ---------------- */

                val paradasIda = listOf(
                    Parada("Terminal Santa Ana Norte", LatLng(14.02736474096095, -89.52718495631545), SentidoRuta.IDA),
                    Parada("Salida Santa Ana Norte", LatLng(14.030543634187007, -89.52468041128574), SentidoRuta.IDA),
                    Parada("YAZAKI", LatLng(14.030381917237783, -89.52692108265983), SentidoRuta.IDA),
                    Parada("Fábrica", LatLng(14.016341492628879, -89.53841396724538), SentidoRuta.IDA),
                    Parada("Amigos de Israel", LatLng(14.005659, -89.541973), SentidoRuta.IDA),
                    Parada("ECO", LatLng(13.989870767026106, -89.54266554600451), SentidoRuta.IDA),
                    Parada("UNICAES", LatLng(13.98522532110648, -89.54963314229927), SentidoRuta.IDA),
                    Parada("Metrocentro", LatLng(13.977066500780914, -89.55981901215415), SentidoRuta.IDA),
                    Parada("INSA", LatLng(13.98028207380041, -89.56247393554986), SentidoRuta.IDA),
                    Parada("Despensa Don Juan", LatLng(13.981440769733128, -89.56722619595763), SentidoRuta.IDA),
                    Parada("Mercado Colón", LatLng(13.987444024802489, -89.56539464107297), SentidoRuta.IDA),
                    Parada("Parque Colón", LatLng(13.990523264520299, -89.56273138943544), SentidoRuta.IDA),
                    Parada("Santa Lucía", LatLng(13.993588, -89.563934), SentidoRuta.IDA)
                )

                val paradasRegreso = listOf(
                    Parada("Mercado Colón", LatLng(13.98783499271678, -89.56551830080276), SentidoRuta.REGRESO),
                    Parada("Despensa Don Juan", LatLng(13.981240448046888, -89.56686723349203), SentidoRuta.REGRESO),
                    Parada("INSA", LatLng(13.980358699910726, -89.56335719481638), SentidoRuta.REGRESO),
                    Parada("Metrocentro", LatLng(13.977706739262722, -89.5606726811944), SentidoRuta.REGRESO),
                    Parada("La Zarzamora", LatLng(13.980777867598908, -89.55448239661806), SentidoRuta.REGRESO),
                    Parada("UNICAES", LatLng(13.98482157290623, -89.54872705675095), SentidoRuta.REGRESO),
                    Parada("ECO", LatLng(13.98961921868727, -89.54264506310803), SentidoRuta.REGRESO),
                    Parada("Lamatepec", LatLng(14.002773884163636, -89.54177548549517), SentidoRuta.REGRESO),
                    Parada("El Sauce", LatLng(14.01312948711237, -89.54134022703983), SentidoRuta.REGRESO),
                    Parada("Fábrica", LatLng(14.015843010117338, -89.5383094073527), SentidoRuta.REGRESO),
                    Parada("El Milagro", LatLng(14.02373061314584, -89.53443898816838), SentidoRuta.REGRESO),
                    Parada("Res. Florencia", LatLng(14.026052718883529, -89.5303460520351), SentidoRuta.REGRESO),
                    Parada("YAZAKI", LatLng(14.0303488508429, -89.52690357669617), SentidoRuta.REGRESO),
                    Parada("Terminal Santa Ana Norte", LatLng(14.02739315981173, -89.52718057726315), SentidoRuta.REGRESO)
                )

                /* ---------------- MODELO DE RUTA ---------------- */

                val rutasDisponibles = listOf(
                    RutaBus(
                        id = "51",
                        nombre = "Ruta 51 · Santa Ana Norte",
                        paradasIda = paradasIda,
                        paradasRegreso = paradasRegreso
                    )
                )

                var rutaSeleccionada by remember {
                    mutableStateOf(rutasDisponibles.first())
                }

                val rutaIda = rutaSeleccionada.paradasIda.map { it.posicion }
                val rutaRegreso = rutaSeleccionada.paradasRegreso.map { it.posicion }

                /* ---------------- MAPA ---------------- */

                val inicioMapa = rutaIda.first()
                val cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(inicioMapa, 14.5f)
                }

                var posicionBus by remember { mutableStateOf(rutaIda.first()) }

                /* ---------------- SIMULACIÓN GPS ---------------- */

                LaunchedEffect(Unit) {
                    val pasos = 25
                    val delayMs = 120L

                    while (true) {
                        val rutaActual =
                            if (sentidoActual == SentidoRuta.IDA) rutaIda else rutaRegreso

                        for (i in 0 until rutaActual.size - 1) {
                            val inicio = rutaActual[i]
                            val fin = rutaActual[i + 1]

                            for (p in 0..pasos) {
                                val t = p / pasos.toFloat()
                                posicionBus = interpolar(inicio, fin, t)
                                delay(delayMs)
                            }
                        }

                        sentidoActual =
                            if (sentidoActual == SentidoRuta.IDA)
                                SentidoRuta.REGRESO
                            else
                                SentidoRuta.IDA
                    }
                }

                /* ---------------- UI ---------------- */

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("YaLlega") },
                            actions = {
                                Box {
                                    TextButton(onClick = { menuExpandido = true }) {
                                        Text(rutaSeleccionada.nombre, color = Color.White)
                                    }
                                    DropdownMenu(
                                        expanded = menuExpandido,
                                        onDismissRequest = { menuExpandido = false }
                                    ) {
                                        rutasDisponibles.forEach { ruta ->
                                            DropdownMenuItem(
                                                text = { Text(ruta.nombre) },
                                                onClick = {
                                                    rutaSeleccionada = ruta
                                                    menuExpandido = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        )
                    }
                ) { padding ->

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {

                        GoogleMap(
                            modifier = Modifier.fillMaxSize(),
                            cameraPositionState = cameraPositionState
                        ) {

                            if (mostrarIda)
                                Polyline(
                                    points = rutaIda,
                                    color = Color(0xFF1976D2),
                                    width = 8f
                                )

                            if (mostrarRegreso)
                                Polyline(
                                    points = rutaRegreso,
                                    color = Color(0xFF2E7D32),
                                    width = 8f
                                )

                            // BUS
                            Marker(
                                state = MarkerState(posicionBus),
                                title = "Bus Ruta ${rutaSeleccionada.id}",
                                snippet = "Sentido: ${sentidoActual.name}"
                            )

                            val paradasActuales =
                                if (sentidoActual == SentidoRuta.IDA)
                                    rutaSeleccionada.paradasIda
                                else
                                    rutaSeleccionada.paradasRegreso

                            val rutaActual =
                                if (sentidoActual == SentidoRuta.IDA) rutaIda else rutaRegreso

                            paradasActuales.forEach { parada ->
                                val distancia = distanciaRutaDesdeBus(
                                    posicionBus,
                                    rutaActual,
                                    parada.posicion
                                )

                                val etaSegundos = (distancia / VELOCIDAD_BUS_MS).toInt()

                                Marker(
                                    state = MarkerState(parada.posicion),
                                    title = parada.nombre,
                                    snippet = "ETA: ${formatearETA(etaSegundos)}"
                                )
                            }
                        }

                        // FILTROS
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(16.dp)
                                .background(
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                                    RoundedCornerShape(24.dp)
                                )
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = mostrarIda,
                                onClick = { mostrarIda = !mostrarIda },
                                label = { Text("IDA") }
                            )
                            FilterChip(
                                selected = mostrarRegreso,
                                onClick = { mostrarRegreso = !mostrarRegreso },
                                label = { Text("REGRESO") }
                            )
                        }
                    }
                }
            }
        }
    }
}

/* ---------------- MODELOS ---------------- */

data class Parada(
    val nombre: String,
    val posicion: LatLng,
    val sentido: SentidoRuta
)

data class RutaBus(
    val id: String,
    val nombre: String,
    val paradasIda: List<Parada>,
    val paradasRegreso: List<Parada>
)

enum class SentidoRuta { IDA, REGRESO }

/* ---------------- UTILIDADES ---------------- */

const val VELOCIDAD_BUS_KMH = 15.0
const val VELOCIDAD_BUS_MS = VELOCIDAD_BUS_KMH / 3.6

fun interpolar(a: LatLng, b: LatLng, t: Float): LatLng =
    LatLng(
        a.latitude + (b.latitude - a.latitude) * t,
        a.longitude + (b.longitude - a.longitude) * t
    )

fun distanciaMetros(a: LatLng, b: LatLng): Double {
    val r = 6371000.0
    val dLat = Math.toRadians(b.latitude - a.latitude)
    val dLng = Math.toRadians(b.longitude - a.longitude)
    val lat1 = Math.toRadians(a.latitude)
    val lat2 = Math.toRadians(b.latitude)

    val h = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(lat1) * Math.cos(lat2) *
            Math.sin(dLng / 2) * Math.sin(dLng / 2)

    return 2 * r * Math.atan2(Math.sqrt(h), Math.sqrt(1 - h))
}

fun distanciaRutaDesdeBus(
    posicionBus: LatLng,
    ruta: List<LatLng>,
    destino: LatLng
): Double {

    val indiceInicio = ruta.indices.minByOrNull {
        distanciaMetros(posicionBus, ruta[it])
    } ?: 0

    val indiceDestino = ruta.indexOf(destino)
    if (indiceDestino == -1 || indiceDestino <= indiceInicio) return 0.0

    var total = 0.0
    for (i in indiceInicio until indiceDestino) {
        total += distanciaMetros(ruta[i], ruta[i + 1])
    }
    return total
}

fun formatearETA(segundos: Int): String =
    if (segundos < 60) "Llegando" else "${segundos / 60} min"
