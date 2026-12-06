package cl.duoc.Bitacora.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import cl.duoc.Bitacora.data.local.entity.EntradaBitacoraEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EntradaBitacoraDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarEntrada(
        entrada: EntradaBitacoraEntity
    ): Long

    @Query(
        "SELECT * FROM entradas_bitacora " +
                "WHERE estudianteId = :estudianteId " +
                "ORDER BY id DESC"
    )
    fun obtenerEntradasPorEstudiante(
        estudianteId: Int
    ): Flow<List<EntradaBitacoraEntity>>

    @Query(
        "SELECT * FROM entradas_bitacora WHERE id = :id LIMIT 1"
    )
    suspend fun obtenerEntradaPorId(
        id: Int
    ): EntradaBitacoraEntity?

    @Update
    suspend fun actualizarEntrada(
        entrada: EntradaBitacoraEntity
    )

    @Query("DELETE FROM entradas_bitacora WHERE id = :id")
    suspend fun eliminarEntradaPorId(id: Int)

    @Query(
        """
    SELECT * FROM entradas_bitacora
    WHERE estado = 'ENVIADA'
    ORDER BY id DESC
    """
    )
    fun obtenerEntradasEnviadas(): Flow<List<EntradaBitacoraEntity>>

}
