package com.example.proyectointegrador.data

import kotlinx.coroutines.flow.Flow

class UsuarioRepository(private val dao: UsuarioDao, private val bitacoraDao: BitacoraDao) {
    val usuarios: Flow<List<Usuario>> = dao.obtenerTodos()

    suspend fun obtenerPorId(id: Int) = dao.obtenerPorId(id)

    // La primera vez que se abre la app se crea la administradora inicial
    suspend fun asegurarAdministradora() {
        if (dao.contar() > 0) return
        val sal = Cifrado.nuevaSal()
        dao.insertar(
            Usuario(
                usuario = "admin",
                nombre = "Administradora",
                hash = Cifrado.hash("admin123", sal),
                sal = sal,
                rol = Rol.ADMINISTRADORA.texto
            )
        )
    }

    // Regresa el usuario si la contraseña coincide, o null
    suspend fun login(usuario: String, contrasena: String): Usuario? {
        val u = dao.buscar(usuario.trim().lowercase()) ?: return null
        if (!u.activo) return null
        return if (Cifrado.hash(contrasena, u.sal) == u.hash) u else null
    }

    // Guarda un usuario nuevo o editado. Si contrasena viene vacía al editar, se conserva la anterior.
    suspend fun guardar(usuario: Usuario, contrasena: String): String? {
        val limpio = usuario.copy(usuario = usuario.usuario.trim().lowercase(), nombre = usuario.nombre.trim())
        val otro = dao.buscar(limpio.usuario)
        if (otro != null && otro.id != limpio.id) return "Ese usuario ya existe"
        val conContrasena = if (contrasena.isNotBlank()) {
            val sal = Cifrado.nuevaSal()
            limpio.copy(hash = Cifrado.hash(contrasena, sal), sal = sal)
        } else limpio
        if (conContrasena.id == 0) {
            dao.insertar(conContrasena)
            bitacoraDao.insertar(Bitacora.de(TipoMovimiento.CAMBIO_USUARIO, "Alta de ${limpio.usuario} (${limpio.rol})"))
        } else {
            dao.actualizar(conContrasena)
            bitacoraDao.insertar(Bitacora.de(TipoMovimiento.CAMBIO_USUARIO, "Cambios en ${limpio.usuario} (${limpio.rol})"))
        }
        return null
    }
}
