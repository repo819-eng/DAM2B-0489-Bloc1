package cat.institut.dam.contactes

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

/**
 * ContactesService — obtenir les dades i les imatges.
 *
 * Hi ha dues maneres d'arribar als contactes:
 *
 * 1. [desDeXarxa]: petició HTTP a un servidor que respon JSON.
 * 2. [desDeRecurs]: el mateix JSON desat dins `assets/contactes.json`, per
 *    quan no hi ha xarxa (o per quan el servidor està caigut).
 *
 * Les dues retornen el mateix format, però no les mateixes persones: la xarxa
 * dona usuaris de jsonplaceholder i el fitxer local conté deu contactes en català.
 */
object ContactesService {

    /** Adreça del servidor de dades de prova. */
    const val URL_CONTACTES = "https://jsonplaceholder.typicode.com/users"

    /** Fitxer de recurs amb la còpia local dels contactes. */
    const val RECURS_LOCAL = "contactes.json"

    /**
     * Descarga la llista de contactes del servidor.
     *
     * @throws Exception si la connexió falla o el servidor no respon 200.
     */
    fun desDeXarxa(): List<Contacte> {
        val connexio = URL(URL_CONTACTES).openConnection() as HttpURLConnection
        try {
            connexio.requestMethod = "GET"
            connexio.connectTimeout = 8000
            connexio.readTimeout = 8000
            connexio.setRequestProperty("Accept", "application/json")

            val codi = connexio.responseCode
            if (codi != HttpURLConnection.HTTP_OK) {
                throw IllegalStateException("El servidor ha respost amb el codi $codi")
            }

            val contingut = connexio.inputStream.bufferedReader().use { it.readText() }
            return parseja(contingut)
        } finally {
            connexio.disconnect()
        }
    }

    /**
     * Llegeix la llista de contactes del fitxer local `assets/contactes.json`.
     */
    fun desDeRecurs(context: Context): List<Contacte> {
        val contingut = context.assets.open(RECURS_LOCAL).bufferedReader().use { it.readText() }
        return parseja(contingut)
    }

    /**
     * Converteix el text JSON en una llista de [Contacte].
     *
     * El JSON és un array d'objectes: `[ { ... }, { ... } ]`.
     */
    fun parseja(text: String): List<Contacte> {
        val array = JSONArray(text)
        val contactes = mutableListOf<Contacte>()
        for (i in 0 until array.length()) {
            contactes.add(Contacte.desDeJson(array.getJSONObject(i)))
        }
        return contactes
    }

    /**
     * Descarrega una imatge i la converteix en [Bitmap].
     *
     * Retorna `null` si la URL no és vàlida, si la imatge no es pot
     * descarregar o si no es pot descodificar: així l'aplicació continua
     * funcionant encara que la xarxa o l'adreça fallin.
     */
    fun baixaImatge(url: String): Bitmap? {
        return try {
            val connexio = URL(url).openConnection() as HttpURLConnection
            try {
                connexio.connectTimeout = 8000
                connexio.readTimeout = 8000
                if (connexio.responseCode != HttpURLConnection.HTTP_OK) {
                    null
                } else {
                    BitmapFactory.decodeStream(connexio.inputStream)
                }
            } finally {
                connexio.disconnect()
            }
        } catch (e: Exception) {
            null
        }
    }
}
