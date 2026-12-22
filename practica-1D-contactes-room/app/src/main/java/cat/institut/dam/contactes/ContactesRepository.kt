package cat.institut.dam.contactes

import android.content.Context
import androidx.lifecycle.LiveData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * ContactesRepository — l'única classe que parla amb el DAO.
 *
 * La resta de l'app no sap si les dades vénen de Room, de la xarxa o del
 * fitxer local.
 */
class ContactesRepository(context: Context) {

    private val dao = ContactesDatabase.get(context).contacteDao()

    fun tots(): LiveData<List<Contacte>> = dao.tots()

    fun cerca(text: String): LiveData<List<Contacte>> = dao.cerca(text)

    suspend fun contacte(id: Int): Contacte? = dao.perId(id)

    suspend fun desa(contacte: Contacte) = withContext(Dispatchers.IO) {
        dao.insereix(contacte)
    }

    /** Desa un contacte creat per l'usuari i retorna l'id que li ha tocat. */
    suspend fun desaNou(contacte: Contacte): Int = withContext(Dispatchers.IO) {
        dao.insereixAmbIdNou(contacte)
    }

    suspend fun esborra(contacte: Contacte) = withContext(Dispatchers.IO) {
        dao.esborra(contacte)
    }

    /**
     * Importa les dades de prova només si la taula és buida, per no trepitjar
     * el que ha fet l'usuari. Retorna el total si ha importat, o null si no calia.
     */
    suspend fun ompleSiEsBuida(context: Context): Int? = withContext(Dispatchers.IO) {
        if (dao.quantitat() == 0) {
            dao.insereixTots(obteContactesDeProva(context))
            dao.quantitat()
        } else {
            null
        }
    }

    /** Importació explícita del botó «Actualitza». Retorna el total de contactes. */
    suspend fun importaDeProva(context: Context): Int = withContext(Dispatchers.IO) {
        dao.insereixTots(obteContactesDeProva(context))
        dao.quantitat()
    }

    /** Primer prova la xarxa; si falla, llegeix assets/contactes.json. */
    private fun obteContactesDeProva(context: Context): List<Contacte> {
        return try {
            ContactesService.desDeXarxa()
        } catch (e: Exception) {
            ContactesService.desDeRecurs(context)
        }
    }
}
