package com.duoc.AgroDuocApp.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.AgroDuocApp.model.SolicitudDto
import com.duoc.AgroDuocApp.repository.UserRepository
import com.duoc.AgroDuocApp.ui.theme.CremaFondo
import com.duoc.AgroDuocApp.ui.theme.VerdeOscuro
import com.duoc.AgroDuocApp.ui.theme.VerdePrincipal
import com.duoc.AgroDuocApp.viewmodel.SolicitudViewModel

@Composable
fun SolicitudesScreen(
    onLogout: () -> Unit,
    onNavigateToHome: () -> Unit = {},
    onNavigateToPerfil: () -> Unit,
    onNavigateToInfo: () -> Unit,
    onNavigateToCrearSolicitud: () -> Unit,
    onSolicitudClick: (Int) -> Unit = {},
    solicitudViewModel: SolicitudViewModel = viewModel()
) {
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permiso = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (permiso != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val usuarioActual by solicitudViewModel.usuarioActual.collectAsState()
    val solicitudesXano by solicitudViewModel.solicitudesProductorXano.collectAsState()
    val cargandoXano by solicitudViewModel.cargandoXano.collectAsState()

    LaunchedEffect(Unit) {
        solicitudViewModel.cargarDatosProductor()
    }

    val solicitudes by solicitudViewModel.solicitudes.collectAsState()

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
                currentRoute = "solicitudes",
                onNavigateToHome = onNavigateToHome,
                onNavigateToPerfil = onNavigateToPerfil,
                onNavigateToInfo = onNavigateToInfo,
                onLogoutClick = { showLogoutDialog = true }
            )
        },
        floatingActionButton = {
            CrearSolicitud(
                onNavigateToCrearSolicitud = onNavigateToCrearSolicitud
            )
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
                    imageVector = Icons.Default.Assignment,
                    contentDescription = null,
                    tint = VerdePrincipal,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Solicitudes",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerdeOscuro
                )
            }

            // Lista Deslizable con margen inferior extra para no quedar tapada por el FAB
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (cargandoXano) {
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
                } else if (solicitudesXano.isEmpty()) {
                    item {
                        Text(
                            text = if (usuarioActual != null) {
                                "No tienes solicitudes registradas aún."
                            } else {
                                "Cargando solicitudes de tu sesión..."
                            },
                            color = Color.DarkGray,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    items(solicitudesXano, key = { it.id }) { solicitudDto ->
                        SolicitudDtoItem(
                            solicitud = solicitudDto,
                            onClick = { onSolicitudClick(solicitudDto.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CrearSolicitud(
    onNavigateToCrearSolicitud: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = { onNavigateToCrearSolicitud() },
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(14.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = VerdePrincipal,
            contentColor = Color.White
        )
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Crear Solicitud"
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Nueva Solicitud",
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
        )
    }
}

@Composable
fun SolicitudDtoItem(
    solicitud: SolicitudDto,
    onClick: () -> Unit = {}
) {
    // Colores semánticos según el estado de la solicitud
    val (estadoBgColor, estadoTextColor) = when (solicitud.estado.lowercase().trim()) {
        "aceptada", "aprobada", "completada" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        "rechazada", "cancelada" -> Color(0xFFFFEBEE) to Color(0xFFC62828)
        else -> Color(0xFFFFF8E1) to Color(0xFFEF6C00) // pendiente u otros
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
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
                Text(
                    text = solicitud.tipo_producto.replaceFirstChar { it.uppercase() },
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerdeOscuro,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    color = estadoBgColor,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = solicitud.estado.replaceFirstChar { it.uppercase() },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = estadoTextColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "Superficie: ${solicitud.superficie_ha} ha",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = VerdePrincipal
            )

            Text(
                text = "Aplicación: ${solicitud.tipo_aplicacion}",
                fontSize = 13.sp,
                color = Color.DarkGray
            )

            if (!solicitud.comentarios.isNullOrBlank()) {
                Text(
                    text = "Comentarios: ${solicitud.comentarios}",
                    fontSize = 13.sp,
                    color = Color.DarkGray,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
fun BottomNavigationBar(
    currentRoute: String = "home",
    onNavigateToHome: () -> Unit = {},
    onNavigateToPerfil: () -> Unit,
    onNavigateToInfo: () -> Unit,
    onLogoutClick: () -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        contentColor = VerdePrincipal
    ) {
        NavigationBarItem(
            selected = currentRoute == "home",
            onClick = onNavigateToHome,
            icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
            label = { Text("Inicio") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = VerdePrincipal,
                indicatorColor = CremaFondo
            )
        )
        NavigationBarItem(
            selected = currentRoute == "perfil",
            onClick = onNavigateToPerfil,
            icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
            label = { Text("Perfil") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = VerdePrincipal,
                indicatorColor = CremaFondo
            )
        )
        NavigationBarItem(
            selected = currentRoute == "info",
            onClick = onNavigateToInfo,
            icon = { Icon(Icons.Default.Info, contentDescription = "Info") },
            label = { Text("Info") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = VerdePrincipal,
                indicatorColor = CremaFondo
            )
        )
        NavigationBarItem(
            selected = false,
            onClick = onLogoutClick,
            icon = { Icon(Icons.Default.ExitToApp, contentDescription = "Cerrar Sesión") },
            label = { Text("Salir") },
            colors = NavigationBarItemDefaults.colors(selectedIconColor = VerdePrincipal)
        )
    }
}