package com.example.equipo5cuidados.ui.directorio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.equipo5cuidados.data.directorio.DirectorioDatabase
import com.example.equipo5cuidados.data.directorio.DirectorioRepository
import com.example.equipo5cuidados.data.directorio.DirectorioRepositoryImpl
import com.example.equipo5cuidados.data.directorio.entity.AreaEntity
import com.example.equipo5cuidados.data.directorio.entity.ContactoEntity
import com.example.equipo5cuidados.data.directorio.entity.RolEntity
import com.example.equipo5cuidados.data.directorio.entity.UsuarioEntity
import com.example.equipo5cuidados.data.directorio.entity.UsuarioRolEntity
import com.example.equipo5cuidados.data.directorio.model.UsuarioConDetalles
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DirectorioUiState(
    val query: String = "",
    val pestanaSeleccionada: Int = 0, // 0: Vista v_directorio (Usuarios), 1: Áreas, 2: Contactos, 3: Roles
    val usuarios: List<UsuarioConDetalles> = emptyList(),
    val areas: List<AreaEntity> = emptyList(),
    val contactos: List<ContactoEntity> = emptyList(),
    val roles: List<RolEntity> = emptyList(),
    val usuarioRoles: List<UsuarioRolEntity> = emptyList(),
    val totalUsuarios: Int = 0,
    val totalAreas: Int = 0,
    val totalContactos: Int = 0,
    val totalRoles: Int = 0,
    val estaCargando: Boolean = false,
    val mensajeExito: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class DirectorioViewModel(
    private val repository: DirectorioRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _pestanaSeleccionada = MutableStateFlow(0)
    val pestanaSeleccionada: StateFlow<Int> = _pestanaSeleccionada.asStateFlow()

    private val _mensajeExito = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DirectorioUiState> = combine(
        _query.flatMapLatest { q ->
            if (q.isBlank()) repository.obtenerUsuariosConDetalles()
            else repository.buscarUsuarios(q)
        },
        repository.obtenerAreas(),
        repository.obtenerContactos(),
        repository.obtenerRoles(),
        repository.obtenerUsuarioRoles(),
        repository.contarUsuarios(),
        repository.contarAreas(),
        repository.contarContactos(),
        repository.contarRoles(),
        _query,
        _pestanaSeleccionada,
        _mensajeExito
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        DirectorioUiState(
            usuarios = args[0] as List<UsuarioConDetalles>,
            areas = args[1] as List<AreaEntity>,
            contactos = args[2] as List<ContactoEntity>,
            roles = args[3] as List<RolEntity>,
            usuarioRoles = args[4] as List<UsuarioRolEntity>,
            totalUsuarios = args[5] as Int,
            totalAreas = args[6] as Int,
            totalContactos = args[7] as Int,
            totalRoles = args[8] as Int,
            query = args[9] as String,
            pestanaSeleccionada = args[10] as Int,
            mensajeExito = args[11] as String?
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DirectorioUiState(estaCargando = true)
    )

    fun onQueryChanged(nuevoTexto: String) {
        _query.value = nuevoTexto
    }

    fun onPestanaSeleccionada(indice: Int) {
        _pestanaSeleccionada.value = indice
    }

    fun limpiarMensaje() {
        _mensajeExito.value = null
    }

    fun agregarUsuarioPrueba(
        username: String,
        email: String,
        nombres: String,
        apellidos: String,
        cargo: String,
        areaId: Int?
    ) {
        viewModelScope.launch {
            val nuevo = UsuarioEntity(
                username = username,
                email = email,
                nombres = nombres,
                apellidos = apellidos,
                cargo = cargo,
                areaId = areaId
            )
            repository.agregarUsuario(nuevo)
            _mensajeExito.value = "Usuario '$username' agregado exitosamente a la BD Room."
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                val database = DirectorioDatabase.obtener(app)
                val repository = DirectorioRepositoryImpl(database)
                DirectorioViewModel(repository)
            }
        }
    }
}
