package com.example.equipo5cuidados.ui.directorio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.equipo5cuidados.R
import com.example.equipo5cuidados.data.directorio.entity.AreaEntity
import com.example.equipo5cuidados.data.directorio.entity.ContactoEntity
import com.example.equipo5cuidados.data.directorio.entity.RolEntity
import com.example.equipo5cuidados.data.directorio.entity.UsuarioRolEntity
import com.example.equipo5cuidados.data.directorio.model.UsuarioConDetalles

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DirectorioScreen(
    modifier: Modifier = Modifier,
    viewModel: DirectorioViewModel = viewModel(factory = DirectorioViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var mostrarDialogoNuevoUsuario by remember { mutableStateOf(false) }

    val pestanas = listOf(
        "Usuarios (${uiState.totalUsuarios})",
        "Áreas (${uiState.totalAreas})",
        "Contactos (${uiState.totalContactos})",
        "Roles (${uiState.totalRoles})",
        "Asignaciones"
    )

    uiState.mensajeExito?.let { mensaje ->
        LaunchedEffect(mensaje) {
            snackbarHostState.showSnackbar(mensaje)
            viewModel.limpiarMensaje()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Directorio de Usuarios",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Room SQLite Database • 5 Tablas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostrarDialogoNuevoUsuario = true },
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("+ Nuevo Usuario", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Tarjetas de Resumen
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ResumenMetricaCard("Usuarios", "${uiState.totalUsuarios}", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                Spacer(Modifier.width(4.dp))
                ResumenMetricaCard("Áreas", "${uiState.totalAreas}", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                Spacer(Modifier.width(4.dp))
                ResumenMetricaCard("Contactos", "${uiState.totalContactos}", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                Spacer(Modifier.width(4.dp))
                ResumenMetricaCard("Roles", "${uiState.totalRoles}", MaterialTheme.colorScheme.outline, Modifier.weight(1f))
            }

            // Pestañas de navegación
            PrimaryTabRow(
                selectedTabIndex = uiState.pestanaSeleccionada
            ) {
                pestanas.forEachIndexed { index, title ->
                    Tab(
                        selected = uiState.pestanaSeleccionada == index,
                        onClick = { viewModel.onPestanaSeleccionada(index) },
                        text = { Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            // Barra de Búsqueda (solo activa en la pestaña de Usuarios)
            if (uiState.pestanaSeleccionada == 0) {
                OutlinedTextField(
                    value = uiState.query,
                    onValueChange = viewModel::onQueryChanged,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    placeholder = { Text("Buscar por nombre, email, usuario o cargo...") },
                    leadingIcon = {
                        Icon(painterResource(R.drawable.ic_buscar), contentDescription = "Buscar")
                    },
                    trailingIcon = {
                        if (uiState.query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onQueryChanged("") }) {
                                Icon(painterResource(R.drawable.ic_cerrar), contentDescription = "Limpiar")
                            }
                        }
                    },
                    singleLine = true
                )
            }

            // Contenido principal según la pestaña elegida
            when (uiState.pestanaSeleccionada) {
                0 -> VistaUsuarios(uiState.usuarios)
                1 -> VistaAreas(uiState.areas)
                2 -> VistaContactos(uiState.contactos)
                3 -> VistaRoles(uiState.roles)
                4 -> VistaUsuarioRoles(uiState.usuarioRoles)
            }
        }
    }

    if (mostrarDialogoNuevoUsuario) {
        DialogoNuevoUsuario(
            areas = uiState.areas,
            onDismiss = { mostrarDialogoNuevoUsuario = false },
            onGuardar = { username, email, nombres, apellidos, cargo, areaId ->
                viewModel.agregarUsuarioPrueba(username, email, nombres, apellidos, cargo, areaId)
                mostrarDialogoNuevoUsuario = false
            }
        )
    }
}

@Composable
fun ResumenMetricaCard(titulo: String, valor: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(valor, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
            Text(titulo, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VistaUsuarios(usuarios: List<UsuarioConDetalles>) {
    if (usuarios.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No se encontraron usuarios en la base de datos.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(usuarios, key = { it.usuario.id }) { item ->
                UsuarioCard(item)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UsuarioCard(item: UsuarioConDetalles) {
    val u = item.usuario
    val areaNombre = item.area?.nombre ?: "Sin área"
    val jefeNombre = item.jefe?.let { "${it.nombres} ${it.apellidos}" } ?: "Ninguno (Top Level)"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "#${u.id}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 12.sp
                        )
                    }
                    Column {
                        Text(
                            text = "${u.nombres} ${u.apellidos}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "@${u.username} • ${u.email}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                EstadoBadge(u.estado)
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(8.dp))

            Text(
                text = "Cargo: ${u.cargo ?: "No especificado"}",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            )
            Text(
                text = "Área: $areaNombre (${item.area?.codigo ?: "N/A"})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Jefe Directo: $jefeNombre",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (u.fechaIngreso != null) {
                Text(
                    text = "Fecha de Ingreso: ${u.fechaIngreso}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Contactos
            if (item.contactos.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Contactos (${item.contactos.size}):",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    item.contactos.forEach { c ->
                        AssistChip(
                            onClick = {},
                            label = {
                                Text(
                                    text = "${c.tipo}: ${c.valor}",
                                    fontSize = 11.sp
                                )
                            }
                        )
                    }
                }
            }

            // Roles
            if (item.roles.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Roles asignados:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    item.roles.forEach { r ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.tertiaryContainer)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = r.nombre,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EstadoBadge(estado: String) {
    val (colorFondo, colorTexto) = when (estado.uppercase()) {
        "ACTIVO" -> Pair(Color(0xFFE8F5E9), Color(0xFF2E7D32))
        "VACACIONES" -> Pair(Color(0xFFE3F2FD), Color(0xFF1565C0))
        "LICENCIA" -> Pair(Color(0xFFFFF3E0), Color(0xFFE65100))
        "INACTIVO" -> Pair(Color(0xFFFFEBEE), Color(0xFFC62828))
        else -> Pair(Color.LightGray, Color.Black)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colorFondo)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = estado,
            color = colorTexto,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun VistaAreas(areas: List<AreaEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(areas, key = { it.id }) { a ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "[${a.codigo}] ${a.nombre}",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (a.activo == 1) "ACTIVO" else "INACTIVO",
                            color = if (a.activo == 1) Color(0xFF2E7D32) else Color.Red,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(text = "Ubicación: ${a.ubicacion ?: "No registrada"}", fontSize = 12.sp)
                    Text(text = "ID: ${a.id} • Área Padre ID: ${a.areaPadreId ?: "Ninguna (Raíz)"}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun VistaContactos(contactos: List<ContactoEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(contactos, key = { it.id }) { c ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "${c.tipo}: ${c.valor}", fontWeight = FontWeight.Bold)
                        Text(text = "Usuario ID: ${c.usuarioId}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        if (c.esPrincipal == 1) {
                            Text(text = "Principal", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = if (c.visible == 1) "Visible" else "Oculto",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VistaRoles(roles: List<RolEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(roles, key = { it.id }) { r ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "${r.nombre} (${r.codigo})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(text = r.descripcion ?: "Sin descripción", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun VistaUsuarioRoles(usuarioRoles: List<UsuarioRolEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(usuarioRoles) { ur ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Usuario ID: ${ur.usuarioId} ➔ Rol ID: ${ur.rolId}", fontWeight = FontWeight.Bold)
                        Text(text = "Asignado por usuario ID: ${ur.asignadoPor ?: "Sistema"}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(text = ur.asignadoEn, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoNuevoUsuario(
    areas: List<AreaEntity>,
    onDismiss: () -> Unit,
    onGuardar: (username: String, email: String, nombres: String, apellidos: String, cargo: String, areaId: Int?) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var nombres by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var cargo by remember { mutableStateOf("") }
    var areaSeleccionada by remember { mutableStateOf<AreaEntity?>(null) }
    var expandedArea by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo Usuario en Room") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo Electrónico") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nombres,
                    onValueChange = { nombres = it },
                    label = { Text("Nombres") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = apellidos,
                    onValueChange = { apellidos = it },
                    label = { Text("Apellidos") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = cargo,
                    onValueChange = { cargo = it },
                    label = { Text("Cargo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = expandedArea,
                    onExpandedChange = { expandedArea = it }
                ) {
                    OutlinedTextField(
                        value = areaSeleccionada?.nombre ?: "Seleccionar área...",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Área") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedArea) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedArea,
                        onDismissRequest = { expandedArea = false }
                    ) {
                        areas.forEach { area ->
                            DropdownMenuItem(
                                text = { Text("${area.codigo} - ${area.nombre}") },
                                onClick = {
                                    areaSeleccionada = area
                                    expandedArea = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (username.isNotBlank() && email.isNotBlank() && nombres.isNotBlank() && apellidos.isNotBlank()) {
                        onGuardar(username, email, nombres, apellidos, cargo, areaSeleccionada?.id)
                    }
                }
            ) {
                Text("Guardar en Room")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
