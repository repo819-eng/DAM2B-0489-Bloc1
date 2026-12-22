package cat.institut.dam.contactes

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

/**
 * ContacteDao — operacions sobre la taula `contactes`.
 *
 * Les escriptures i les consultes puntuals són `suspend`. Les que retornen
 * LiveData no ho són: Room les torna a executar sola cada cop que canvia la taula.
 */
@Dao
interface ContacteDao {

    /** REPLACE: si l'id ja existeix, substitueix la fila (importar no duplica). */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insereix(contacte: Contacte)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insereixTots(contactes: List<Contacte>)

    @Update
    suspend fun actualitza(contacte: Contacte)

    @Delete
    suspend fun esborra(contacte: Contacte)

    @Query("SELECT * FROM contactes ORDER BY nom")
    fun tots(): LiveData<List<Contacte>>

    @Query("SELECT * FROM contactes WHERE id = :id")
    suspend fun perId(id: Int): Contacte?

    @Query("SELECT COUNT(*) FROM contactes")
    suspend fun quantitat(): Int

    @Query("SELECT COALESCE(MAX(id), 0) + 1 FROM contactes")
    suspend fun seguentId(): Int

    /**
     * Calcula l'id lliure i insereix dins de la mateixa transacció: dues altes
     * seguides no poden rebre el mateix id.
     */
    @Transaction
    suspend fun insereixAmbIdNou(contacte: Contacte): Int {
        val id = seguentId()
        insereix(contacte.copy(id = id))
        return id
    }

    @Query(
        "SELECT * FROM contactes WHERE nom LIKE '%' || :text || '%' " +
            "OR ciutat LIKE '%' || :text || '%' OR email LIKE '%' || :text || '%' " +
            "ORDER BY nom"
    )
    fun cerca(text: String): LiveData<List<Contacte>>
}
