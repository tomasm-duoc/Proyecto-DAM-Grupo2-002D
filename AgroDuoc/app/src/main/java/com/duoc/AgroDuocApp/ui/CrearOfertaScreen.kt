package com.duoc.AgroDuocApp.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.AgroDuocApp.model.SolicitudDto
import com.duoc.AgroDuocApp.ui.theme.CremaFondo
import com.duoc.AgroDuocApp.ui.theme.VerdeMentaTexto
import com.duoc.AgroDuocApp.ui.theme.VerdeOscuro
import com.duoc.AgroDuocApp.ui.theme.VerdePrincipal
import com.duoc.AgroDuocApp.ui.theme.VerdeSuave
import com.duoc.AgroDuocApp.viewmodel.OfertaViewModel
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun CrearOfertaScreen(
    onBackClick: () -> Unit,
    onOfertaCreada: () -> Unit,
    ofertaViewModel: OfertaViewModel = viewModel()
) {
    val context = LocalContext.current
    val formatoClp = remember { NumberFormat.getNumberInstance(Locale("es", "CL")) }

    val solicitudesDisponibles by ofertaViewModel.solicitudesDisponibles.collectAsState()
    val cargando by ofertaViewModel.cargando.collectAsState()
    val error by ofertaViewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        ofertaViewModel.cargarSolicitudesParaOfertar()
    }

    var menuExpandido by remember { mutableStateOf(false) }
    var solicitudSeleccionada by remember { mutableStateOf<SolicitudDto?>(null) }
    var precioPorHaTexto by remember { mutableStateOf("") }

    LaunchedEffect(solicitudesDisponibles) {
        if (solicitudSeleccionada == null && solicitudesDisponibles.isNotEmpty()) {
            solicitudSeleccionada = solicitudesDisponibles.first()
        }
    }

    val precioPorHa = precioPorHaTexto.toIntOrNull() ?: 0
    val superficieHa = solicitudSeleccionada?.superficie_ha ?: 0.0
    val subtotalNeto = (precioPorHa * superficieHa).roundToInt()
    val totalConIva = (subtotalNeto * 1.19).roundToInt()

    Scaffold(
        containerColor = CremaFondo,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(VerdePrincipal, VerdeOscuro)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Nueva Oferta",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Selecciona una solicitud y cotiza tu servicio",
                            fontSize = 13.sp,
                            color = VerdeMentaTexto
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Selector desplegable de solicitudes de Xano
            Text(
                text = "Seleccionar Solicitud",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = VerdeOscuro
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { menuExpandido = true },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8DF)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = VerdeOscuro
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = solicitudSeleccionada?.let {
                                "Solicitud #${it.id} · ${it.tipo_producto.replaceFirstChar { c -> c.uppercase() }} (${it.superficie_ha} ha)"
                            } ?: "Seleccionar solicitud...",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Desplegar solicitudes",
                            tint = VerdePrincipal
                        )
                    }
                }

                DropdownMenu(
                    expanded = menuExpandido,
                    onDismissRequest = { menuExpandido = false }
                ) {
                    if (solicitudesDisponibles.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No hay solicitudes disponibles en Xano") },
                            onClick = { menuExpandido = false }
                        )
                    } else {
                        solicitudesDisponibles.forEach { solicitud ->
                            DropdownMenuItem(
                                text = {
                                    Text("#${solicitud.id} - ${solicitud.tipo_producto.replaceFirstChar { c -> c.uppercase() }} (${solicitud.superficie_ha} ha)")
                                },
                                onClick = {
                                    solicitudSeleccionada = solicitud
                                    menuExpandido = false
                                }
                            )
                        }
                    }
                }
            }

            // Tarjeta resumen de la solicitud elegida
            solicitudSeleccionada?.let { sol ->
                Text(
                    text = "Detalle de solicitud",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerdeOscuro
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8DF)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(VerdeSuave),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Agriculture,
                                    contentDescription = "Solicitud",
                                    tint = VerdePrincipal,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Producto: ${sol.tipo_producto.replaceFirstChar { c -> c.uppercase() }}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VerdeOscuro
                                )
                                Text(
                                    text = "Superficie: ${sol.superficie_ha} ha",
                                    fontSize = 13.sp,
                                    color = Color.DarkGray
                                )
                                Text(
                                    text = "Aplicación: ${sol.tipo_aplicacion}",
                                    fontSize = 13.sp,
                                    color = Color.DarkGray
                                )
                            }

                            Surface(
                                color = Color(0xFFFFF8E1),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = sol.estado.replace("_", " ").replaceFirstChar { c -> c.uppercase() },
                                    color = Color(0xFFEF6C00),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        if (!sol.comentarios.isNullOrBlank()) {
                            HorizontalDivider(color = Color(0xFFE2E8DF))
                            Text(
                                text = "Más información y comentarios",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = VerdeOscuro
                            )
                            Text(
                                text = sol.comentarios,
                                fontSize = 13.sp,
                                color = Color.DarkGray,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // Campo para ingresar precio por hectárea y cálculo automático + IVA
            Text(
                text = "Cotización",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = VerdeOscuro
            )

            OutlinedTextField(
                value = precioPorHaTexto,
                onValueChange = { nuevoValor ->
                    if (nuevoValor.all { it.isDigit() }) {
                        precioPorHaTexto = nuevoValor
                    }
                },
                label = { Text("Ingresar Precio por Ha (CLP)") },
                placeholder = { Text("Ej: 18000") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = VerdePrincipal,
                    unfocusedBorderColor = Color(0xFFE2E8DF)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Resumen dinámico de precio neto y precio total con IVA
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, VerdePrincipal.copy(alpha = 0.25f)),
                colors = CardDefaults.cardColors(containerColor = VerdeSuave)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Subtotal neto ($superficieHa ha): $${formatoClp.format(subtotalNeto)} CLP",
                        fontSize = 13.sp,
                        color = VerdeOscuro
                    )
                    Text(
                        text = "El precio total de la aplicación será de $${formatoClp.format(totalConIva)} CLP (IVA incluido)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdePrincipal,
                        lineHeight = 20.sp
                    )
                }
            }

            if (error != null) {    // <--- En caso de que ocurra un error lo notifica en la pantalla
                Text(
                    text = "Error: $error",
                    color = Color.Red,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Botón principal para enviar y guardar la oferta en Xano
            Button(
                onClick = {
                    val sol = solicitudSeleccionada
                    if (sol == null) {
                        Toast.makeText(context, "Selecciona una solicitud primero", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (precioPorHa <= 0) {
                        Toast.makeText(context, "Ingresa un precio por hectárea válido", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    ofertaViewModel.crearOferta(
                        solicitudId = sol.id,
                        precioPorHa = precioPorHa,
                        precioTotalIva = totalConIva,
                        onExito = {
                            Toast.makeText(context, "¡Oferta enviada con éxito!", Toast.LENGTH_SHORT).show()
                            onOfertaCreada()
                        }
                    )
                },
                enabled = !cargando && solicitudSeleccionada != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdePrincipal,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (cargando) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = "Enviar Oferta",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}