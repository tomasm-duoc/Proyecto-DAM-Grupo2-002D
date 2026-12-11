package com.duoc.AgroDuocApp.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.AgroDuocApp.model.OfertaDto
import com.duoc.AgroDuocApp.repository.UserRepository
import com.duoc.AgroDuocApp.ui.theme.CremaFondo
import com.duoc.AgroDuocApp.ui.theme.VerdeOscuro
import com.duoc.AgroDuocApp.ui.theme.VerdePrincipal
import com.duoc.AgroDuocApp.viewmodel.OfertaViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun OfertasScreen(
    onLogout: () -> Unit,
    onNavigateToHome: () -> Unit = {},
    onNavigateToPerfil: () -> Unit,
    onNavigateToInfo: () -> Unit,
    onNavigateToCrearOferta: () -> Unit,
    ofertaViewModel: OfertaViewModel = viewModel()
) {
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }

    val ofertas by ofertaViewModel.ofertas.collectAsState()
    val cargando by ofertaViewModel.cargando.collectAsState()
    val error by ofertaViewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        ofertaViewModel.cargarOfertas()
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Cerrar Sesión") },
            text = { Text("¿Deseas cerrar tu sesión actual en TecMundo Connect?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        val userRepository = UserRepository(context)
                        userRepository.cerrarSesion()
                        Toast.makeText(context, "Sesión cerrada con éxito", Toast.LENGTH_SHORT).show()
                        onLogout()
                    }
                ) {
                    Text("Cerrar Sesión", color = VerdePrincipal)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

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
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Eco,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "TecMundo Connect",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "Mercado y Servicios Agrícolas",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        },
        bottomBar = {
            BottomNavigationBar(
                currentRoute = "ofertas",
                onNavigateToHome = onNavigateToHome,
                onNavigateToPerfil = onNavigateToPerfil,
                onNavigateToInfo = onNavigateToInfo,
                onLogoutClick = { showLogoutDialog = true }
            )
        },
        floatingActionButton = {
            Button(
                onClick = onNavigateToCrearOferta,
                modifier = Modifier.height(50.dp),
                shape = RoundedCornerShape(14.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdePrincipal,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Crear Oferta"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Nueva Oferta",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Título de la sección con icono vectorial
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Work,
                    contentDescription = null,
                    tint = VerdePrincipal,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Ofertas",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerdeOscuro
                )
            }

            // Lista Deslizable con espacio inferior suficiente para que el FAB no tape tarjetas
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (cargando) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = VerdePrincipal)
                        }
                    }
                } else if (error != null) {
                    item {
                        Text(
                            text = "Error: $error",
                            color = Color.Red,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else if (ofertas.isEmpty()) {
                    item {
                        Text(
                            text = "No hay ofertas registradas en Xano aún.",
                            color = Color.DarkGray,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    items(ofertas, key = { it.id }) { ofertaDto ->
                        OfertaDtoItem(oferta = ofertaDto)
                    }
                }
            }
        }
    }
}

@Composable
fun OfertaDtoItem(
    oferta: OfertaDto
) {
    val formatoClp = remember { NumberFormat.getNumberInstance(Locale("es", "CL")) }
    val precioHaFormateado = formatoClp.format(oferta.precio_por_ha)
    val precioTotalFormateado = formatoClp.format(oferta.precio_total_iva)

    // Colores semánticos según el estado de la oferta
    val (estadoBgColor, estadoTextColor) = when (oferta.estado.lowercase().trim()) {
        "aceptada", "aprobada" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        "rechazada", "cancelada" -> Color(0xFFFFEBEE) to Color(0xFFC62828)
        else -> Color(0xFFFFF8E1) to Color(0xFFEF6C00) // pendiente u otros
    }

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
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalOffer,
                        contentDescription = null,
                        tint = VerdePrincipal,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Solicitud #${oferta.solicitud_id}",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeOscuro
                    )
                }

                Surface(
                    color = estadoBgColor,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = oferta.estado.replaceFirstChar { it.uppercase() },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = estadoTextColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "Aplicador #${oferta.aplicador_id}",
                fontSize = 13.sp,
                color = Color.DarkGray
            )
            Text(
                text = "Precio por ha: $precioHaFormateado CLP",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = VerdePrincipal
            )
            Text(
                text = "Total con IVA: $precioTotalFormateado CLP",
                fontSize = 13.sp,
                color = Color.DarkGray
            )
        }
    }
}