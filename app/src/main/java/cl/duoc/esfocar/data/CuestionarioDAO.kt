package cl.duoc.esfocar.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import cl.duoc.esfocar.data.model.Cuestionario
import cl.duoc.esfocar.data.model.Question

@Dao
interface CuestionarioDAO {

    @Insert
    suspend fun insertarCuestionario(cuestionario: Cuestionario): Long

    @Query("SELECT * FROM cuestionarios ORDER BY id ASC")
    suspend fun obtenerCuestionarios(): List<Cuestionario>

    @Insert
    suspend fun insertarPregunta(pregunta: Question)

    @Query("SELECT * FROM preguntas WHERE cuestionarioId = :cuestionarioId ORDER BY id ASC")
    suspend fun obtenerPreguntas(cuestionarioId: Int): List<Question>

    // Obtener un cuestionario específico.
    @Query("SELECT * FROM cuestionarios WHERE id = :id")
    suspend fun obtenerCuestionarioPorId(id: Int): Cuestionario?

    // Actualizar el título del cuestionario.
    @Update
    suspend fun actualizarCuestionario(cuestionario: Cuestionario)

    // Actualizar una pregunta.
    @Update
    suspend fun actualizarPregunta(pregunta: Question)

    // Eliminar todas las preguntas de un cuestionario.
    @Query("DELETE FROM preguntas WHERE cuestionarioId = :cuestionarioId")
    suspend fun eliminarPreguntas(cuestionarioId: Int)

    // Eliminar el cuestionario.
    @Query("DELETE FROM cuestionarios WHERE id = :cuestionarioId")
    suspend fun eliminarCuestionario(cuestionarioId: Int)
}

