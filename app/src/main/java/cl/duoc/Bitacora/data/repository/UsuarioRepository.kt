package cl.duoc.Bitacora.data.repository

import cl.duoc.Bitacora.data.remote.BitacoraApiService
import cl.duoc.Bitacora.data.remote.RetrofitClient
import cl.duoc.Bitacora.data.remote.dto.LoginRequestDto
import cl.duoc.Bitacora.data.remote.mapper.toDomain
import cl.duoc.Bitacora.data.remote.mapper.toDto
import cl.duoc.Bitacora.domain.model.RolUsuario
import cl.duoc.Bitacora.domain.model.Usuario
import kotlinx.coroutines.CancellationException

class UsuarioRepository(
    private val apiService: BitacoraApiService = RetrofitClient.apiService
) {

    companion object {
        private val usuariosMemoria = mutableListOf(
            Usuario(
                id = 1,
                nombre = "Sergio Weko",
                correo = "SerWeko@estudiante.cl",
                password = "123456",
                rol = RolUsuario.Estudiante,
                cursoIds = listOf(1)
            ),
            Usuario(
                id = 2,
                nombre = "Oscar Zepela",
                correo = "OscarGey@profesor.cl",
                password = "123456",
                rol = RolUsuario.Profesor,
                cursoIds = listOf(1, 2)
            )
        )

        @Volatile
        private var INSTANCE: UsuarioRepository? = null

        fun obtenerInstancia(apiService: BitacoraApiService = RetrofitClient.apiService): UsuarioRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: UsuarioRepository(apiService).also { INSTANCE = it }
            }
        }
    }

    suspend fun iniciarSesion(correo: String, password: String): Usuario? {
        try {
            val response = apiService.iniciarSesion(LoginRequestDto(correo.trim(), password))
            if (response.isSuccessful && response.body() != null) {
                return response.body()!!.toDomain()
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
        }

        return synchronized(usuariosMemoria) {
            usuariosMemoria.find {
                it.correo.equals(correo.trim(), ignoreCase = true) && it.password == password
            }
        }
    }

    suspend fun registrarUsuario(usuario: Usuario): Result<Usuario> {
        if (usuario.rol == RolUsuario.Estudiante && usuario.cursoIds.isEmpty()) {
            return Result.failure(IllegalArgumentException("El estudiante debe pertenecer a lo menos a un curso."))
        }

        try {
            val response = apiService.registrarUsuario(usuario.toDto())
            if (response.isSuccessful && response.body() != null) {
                val u = response.body()!!.toDomain()
                synchronized(usuariosMemoria) { usuariosMemoria.add(u) }
                return Result.success(u)
            } else {
                val errorStr = response.errorBody()?.string()
                val mensaje = if (!errorStr.isNullOrBlank() && !errorStr.contains("<html>")) {
                    errorStr
                } else if (response.code() == 400) {
                    "El correo ya se encuentra registrado o los datos ingresados no son válidos."
                } else {
                    "Error del servidor (${response.code()}). No se pudo guardar el usuario en la base de datos."
                }
                return Result.failure(Exception(mensaje))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            return Result.failure(Exception("No se pudo conectar con el servidor Spring Boot. Verifica que el backend esté ejecutándose y la red esté configurada."))
        }
    }
}
