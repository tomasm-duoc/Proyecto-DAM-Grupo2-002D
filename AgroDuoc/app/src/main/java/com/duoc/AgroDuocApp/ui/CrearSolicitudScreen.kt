package com.duoc.AgroDuocApp.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.AgroDuocApp.ui.theme.CremaFondo
import com.duoc.AgroDuocApp.ui.theme.GrisClaro
import com.duoc.AgroDuocApp.ui.theme.VerdeOscuro
import com.duoc.AgroDuocApp.ui.theme.VerdePrincipal
import com.duoc.AgroDuocApp.ui.theme.VerdeSuave
import com.duoc.AgroDuocApp.utils.NotificationHelper
import com.duoc.AgroDuocApp.viewmodel.SolicitudViewModel

@Composable
fun CrearSolicitudScreen(
    solicitudViewModel: SolicitudViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onSolicitudGuardada: () -> Unit = {}
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val errorXano by solicitudViewModel.errorXano.collectAsState()

    LaunchedEffect(solicitudViewModel.guardadoExitoso) {
        if (solicitudViewModel.guardadoExitoso) {
            val detalle = if (solicitudViewModel.tipoCultivo.isNotBlank()) {
                "Servicio de ${solicitudViewModel.tipoProducto} en ${solicitudViewModel.tipoCultivo} (${solicitudViewModel.superficie})."
            } else {
                "Tu solicitud agrícola se ha publicado correctamente."
            }

            NotificationHelper.mostrarNotificacion(
                context = context,
                titulo = "🌱 Nueva Solicitud Publicada",
                mensaje = detalle
            )
            solicitudViewModel.quitarEstadoGuardado()
            onSolicitudGuardada()
        }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = VerdePrincipal,
        unfocusedBorderColor = Color(0xFFE2E8DF),
        focusedLabelColor = VerdePrincipal
    )

    Scaffold(
        containerColor = CremaFondo,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(VerdePrincipal, VerdeOscuro)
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
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Nueva Solicitud",
                            color = Color.White,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Registra los datos del servicio agrícola",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 13.sp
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
                .verticalScroll(scrollState)
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8DF)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Ubicación referencial
                    OutlinedTextField(
                        value = solicitudViewModel.ubicacion,
                        onValueChange = { solicitudViewModel.ubicacion = it },
                        label = { Text("Ubicación / Zona referencial") },
                        singleLine = true,
                        colors = textFieldColors,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Tipo de cultivo
                    OutlinedTextField(
                        value = solicitudViewModel.tipoCultivo,
                        onValueChange = { solicitudViewModel.tipoCultivo = it },
                        label = { Text("Tipo de cultivo") },
                        singleLine = true,
                        colors = textFieldColors,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Tipo de producto
                    OutlinedTextField(
                        value = solicitudViewModel.tipoProducto,
                        onValueChange = { solicitudViewModel.tipoProducto = it },
                        label = { Text("Tipo de producto") },
                        singleLine = true,
                        colors = textFieldColors,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Superficie
                    OutlinedTextField(
                        value = solicitudViewModel.superficie,
                        onValueChange = { solicitudViewModel.superficie = it },
                        label = { Text("Superficie (ej: 5 hás)") },
                        singleLine = true,
                        colors = textFieldColors,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Fecha o ventana de disponibilidad
                    OutlinedTextField(
                        value = solicitudViewModel.fechaDisponibilidad,
                        onValueChange = { solicitudViewModel.fechaDisponibilidad = it },
                        label = { Text("Fecha o ventana de disponibilidad") },
                        singleLine = true,
                        colors = textFieldColors,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    // ¿Tiene Agua?
                    Column {
                        Text(
                            text = "¿Tiene Agua?",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = VerdeOscuro
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = solicitudViewModel.tieneAgua,
                                onClick = { solicitudViewModel.tieneAgua = true },
                                colors = RadioButtonDefaults.colors(selectedColor = VerdePrincipal)
                            )
                            Text("Sí", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(24.dp))
                            RadioButton(
                                selected = !solicitudViewModel.tieneAgua,
                                onClick = { solicitudViewModel.tieneAgua = false },
                                colors = RadioButtonDefaults.colors(selectedColor = VerdePrincipal)
                            )
                            Text("No", fontSize = 14.sp)
                        }
                    }

                    // Aplicación (Diurna / Nocturna)
                    Column {
                        Text(
                            text = "Aplicación",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = VerdeOscuro
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = solicitudViewModel.aplicacion == "Diurna",
                                onClick = { solicitudViewModel.aplicacion = "Diurna" },
                                colors = RadioButtonDefaults.colors(selectedColor = VerdePrincipal)
                            )
                            Text("Diurna", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(24.dp))
                            RadioButton(
                                selected = solicitudViewModel.aplicacion == "Nocturna",
                                onClick = { solicitudViewModel.aplicacion = "Nocturna" },
                                colors = RadioButtonDefaults.colors(selectedColor = VerdePrincipal)
                            )
                            Text("Nocturna", fontSize = 14.sp)
                        }
                    }

                    // Obstáculos
                    Column {
                        Text(
                            text = "Obstáculos",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = VerdeOscuro
                        )
                        val obstaculos = listOf(
                            "Antenas",
                            "Cables",
                            "Torres de alta tensión",
                            "Otros"
                        )
                        obstaculos.forEach { obs ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Checkbox(
                                    checked = solicitudViewModel.obstaculosSeleccionados.contains(obs),
                                    onCheckedChange = { solicitudViewModel.toggleObstaculo(obs) },
                                    colors = CheckboxDefaults.colors(checkedColor = VerdePrincipal)
                                )
                                Text(text = obs, fontSize = 14.sp)
                            }
                        }
                    }

                    // Comentarios adicionales
                    OutlinedTextField(
                        value = solicitudViewModel.comentarios,
                        onValueChange = { solicitudViewModel.comentarios = it },
                        label = { Text("Comentarios adicionales") },
                        colors = textFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Espacios visuales de fotos
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Fotografías",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = VerdeOscuro
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                modifier = Modifier.size(68.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = VerdeSuave
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Agregar foto",
                                        tint = VerdePrincipal
                                    )
                                }
                            }
                            repeat(3) {
                                Surface(
                                    modifier = Modifier.size(68.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = GrisClaro
                                ) {}
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    if (!errorXano.isNullOrBlank()) {
                        Text(
                            text = errorXano!!,
                            color = Color.Red,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Botón Publicar Solicitud
                    Button(
                        onClick = { solicitudViewModel.guardarSolicitud() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VerdePrincipal),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "Publicar Solicitud",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}