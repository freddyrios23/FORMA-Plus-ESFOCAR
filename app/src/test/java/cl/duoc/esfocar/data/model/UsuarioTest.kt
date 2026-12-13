package cl.duoc.esfocar.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

// Pruebas unitarias para el modelo de datos Usuario.
class UsuarioTest {

    @Test
    fun crearUsuario_conValoresPorDefecto_asignaIdCeroYRolEstudiante() {
        // Arrange (Preparación): Creamos un usuario solo con los datos obligatorios.
        val usuario = Usuario(
            nombre = "Juan Pérez",
            correo = "juan@duocuc.cl",
            password = "123"
        )

        // Assert (Comprobación): Verificamos los valores asignados por defecto.
        assertEquals(0, usuario.id)
        assertEquals("Juan Pérez", usuario.nombre)
        assertEquals("juan@duocuc.cl", usuario.correo)
        assertEquals("123", usuario.password)
        assertEquals("ESTUDIANTE", usuario.rol)
    }

    @Test
    fun crearUsuario_conRolPersonalizado_asignaRolCorrecto() {
        // Arrange & Act: Creamos un usuario especificando el rol de PROFESOR.
        val usuario = Usuario(
            id = 1,
            nombre = "Profesor Gomez",
            correo = "gomez@duocuc.cl",
            password = "admin",
            rol = "PROFESOR"
        )

        // Assert: Comprobamos que el rol ingresado sea PROFESOR.
        assertEquals(1, usuario.id)
        assertEquals("PROFESOR", usuario.rol)
    }

    @Test
    fun crearUsuario_copiarConModificacion_cambiaPropiedadesCorrectamente() {
        // Arrange: Creamos un usuario inicial.
        val usuarioOriginal = Usuario(
            id = 2,
            nombre = "Maria Lopez",
            correo = "maria@duocuc.cl",
            password = "abc"
        )

        // Act: Modificamos el correo utilizando la función copy.
        val usuarioModificado = usuarioOriginal.copy(correo = "maria.nuevo@duocuc.cl")

        // Assert: Comprobamos que la copia tenga el nuevo correo y mantenga el resto de datos.
        assertEquals(2, usuarioModificado.id)
        assertEquals("maria.nuevo@duocuc.cl", usuarioModificado.correo)
        assertEquals("Maria Lopez", usuarioModificado.nombre)
    }
}
