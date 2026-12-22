package cat.institut.dam.contactes

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONArray
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * ContactesService — d'on surten les dades: la xarxa o la còpia local.
 *
 * Cap d'aquestes funcions es pot cridar des del fil principal si fa servir la
 * xarxa (desDeXarxa i baixaImatge): bloquejarien la interfície.
 */
object ContactesService {

    const val URL_CONTACTES = "https://jsonplaceholder.typicode.com/users"

    private const val TIMEOUT_MS = 8000

    /**
     * Fa la petició HTTP GET i retorna la llista de contactes.
     * Llança IOException si no hi ha xarxa o el servidor no respon bé.
     */
    @Throws(IOException::class)
    fun desDeXarxa(): List<Contacte> {
        val connexio = URL(URL_CONTACTES).openConnection() as HttpURLConnection
        try {
            connexio.requestMethod = "GET"
            connexio.connectTimeout = TIMEOUT_MS
            connexio.readTimeout = TIMEOUT_MS
            val codi = connexio.responseCode
            if (codi != HttpURLConnection.HTTP_OK) {
                throw IOException("Resposta HTTP $codi")
            }
            val text = connexio.inputStream.bufferedReader().use { it.readText() }
            return parseja(text)
        } finally {
            connexio.disconnect()
        }
    }

    /** Llegeix la còpia local assets/contactes.json. */
    fun desDeRecurs(context: Context): List<Contacte> {
        val text = context.assets.open("contactes.json")
            .bufferedReader()
            .use { it.readText() }
        return parseja(text)
    }

    /** Converteix el text JSON (un array d'usuaris) en una llista de contactes. */
    fun parseja(text: String): List<Contacte> {
        val array = JSONArray(text)
        return (0 until array.length()).map { i ->
            Contacte.desDeJson(array.getJSONObject(i))
        }
    }

    /** Baixa una imatge i la retorna com a Bitmap, o null si falla. */
    fun baixaImatge(url: String): Bitmap? {
        var connexio: HttpURLConnection? = null
        return try {
            connexio = URL(url).openConnection() as HttpURLConnection
            connexio.connectTimeout = TIMEOUT_MS
            connexio.readTimeout = TIMEOUT_MS
            connexio.inputStream.use { BitmapFactory.decodeStream(it) }
        } catch (e: IOException) {
            null
        } finally {
            connexio?.disconnect()
        }
    }
}
