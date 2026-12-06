package cl.duoc.Bitacora

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesBitacoraTest {

    private fun esCorreoValido(correo: String): Boolean {
        val regex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        return correo.trim().matches(regex)
    }

    private fun esPasswordValida(password: String): Boolean {
        return password.trim().length >= 4
    }

    private fun esEntradaBitacoraValida(titulo: String, contenido: String): Boolean {
        return titulo.trim().isNotEmpty() && contenido.trim().length >= 10
    }

    private fun esAnioCursoValido(anio: Int): Boolean {
        return anio in 2020..2035
    }

    @Test
    fun validarCorreo_retornaTrueConFormatoCorrecto() {
        assertTrue(esCorreoValido("estudiante@duocuc.cl"))
        assertTrue(esCorreoValido("profesor.admin@gmail.com"))
    }

    @Test
    fun validarCorreo_retornaFalseConFormatoInvalido() {
        assertFalse(esCorreoValido(""))
        assertFalse(esCorreoValido("usuario_sin_arroba.cl"))
        assertFalse(esCorreoValido("usuario@sin_dominio"))
    }

    @Test
    fun validarPassword_exigeLongitudMinima() {
        assertFalse(esPasswordValida("123"))
        assertFalse(esPasswordValida("   "))
        assertTrue(esPasswordValida("1234"))
    }

    @Test
    fun validarEntradaBitacora_validaTituloYDescripcion() {
        assertFalse(esEntradaBitacoraValida("", "Descripción válida de prueba"))
        assertFalse(esEntradaBitacoraValida("Avance 1", "Corto"))
        assertTrue(esEntradaBitacoraValida("Avance 1", "Implementación de capa Service y conexión a MySQL"))
    }

    @Test
    fun validarAnioCurso_aceptaRangoValido() {
        assertTrue(esAnioCursoValido(2026))
        assertFalse(esAnioCursoValido(1995))
    }
}