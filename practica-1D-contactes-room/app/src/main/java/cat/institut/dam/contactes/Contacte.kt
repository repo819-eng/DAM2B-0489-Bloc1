package cat.institut.dam.contactes

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONObject

/**
 * Contacte — model de dades d'un contacte de l'agenda.
 *
 * A la Pràctica 1D passem el model a entitat de Room (`@Entity`) per guardar
 * els contactes a una base de dades local. El camp `id` és la clau primària.
 */
@Entity(tableName = "contactes")
data class Contacte(
    @PrimaryKey val id: Int,
    val nom: String,
    val username: String,
    val email: String,
    val telefon: String,
    val web: String,
    val carrer: String,
    val ciutat: String,
    val codiPostal: String,
    val latitud: Double,
    val longitud: Double,
    val favorit: Boolean = false
) {

    /**
     * Inicials del contacte (dues lletres com a molt) per mostrar-les com a
     * "monograma" a la llista, abans de tenir la foto.
     */
    val inicials: String
        get() = nom.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }

    /**
     * Adreça completa en una sola línia.
     */
    val adreçaCompleta: String
        get() = listOf(carrer, ciutat, codiPostal)
            .filter { it.isNotBlank() }
            .joinToString(", ")

    /**
     * URL de la imatge del contacte. El servidor de dades de prova ofereix un
     * avatar a partir del nom d'usuari.
     */
    val urlAvatar: String
        get() = "https://i.pravatar.cc/300?u=$username"

    companion object {
        fun desDeJson(json: JSONObject): Contacte {
            val adreça = json.getJSONObject("address")
            val geo = adreça.getJSONObject("geo")
            return Contacte(
                id = json.getInt("id"),
                nom = json.getString("name"),
                username = json.optString("username"),
                email = json.optString("email"),
                telefon = json.optString("phone"),
                web = json.optString("website"),
                carrer = adreça.optString("street"),
                ciutat = adreça.optString("city"),
                codiPostal = adreça.optString("zipcode"),
                latitud = geo.optDouble("lat", 0.0),
                longitud = geo.optDouble("lng", 0.0)
            )
        }

        /** Contacte buit per al formulari d'alta. */
        fun buit(): Contacte = Contacte(
            id = 0,
            nom = "",
            username = "",
            email = "",
            telefon = "",
            web = "",
            carrer = "",
            ciutat = "",
            codiPostal = "",
            latitud = 0.0,
            longitud = 0.0,
            favorit = false
        )
    }
}
