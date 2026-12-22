package cat.institut.dam.contactes

import org.json.JSONObject

/**
 * Contacte — model de dades d'un contacte de l'agenda.
 *
 * És una data class: el compilador genera el constructor, equals(), hashCode(),
 * toString() i copy(). Els noms de les propietats són en català; la funció
 * desDeJson() fa la correspondència amb els camps en anglès del servidor.
 */
data class Contacte(
    val id: Int,
    val nom: String,
    val username: String,
    val email: String,
    val telefon: String,
    val web: String,
    val carrer: String,
    val ciutat: String,
    val codiPostal: String,
    val latitud: Double,
    val longitud: Double
) {

    /** Inicials de fins a dues paraules del nom ("Marta Ferrer" → "MF"). */
    val inicials: String
        get() = nom.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }

    /** Carrer, ciutat i codi postal en una sola línia. */
    val adreçaCompleta: String
        get() = listOf(carrer, ciutat, codiPostal)
            .filter { it.isNotBlank() }
            .joinToString(", ")

    /** Adreça de la imatge (avatar) del contacte. */
    val urlAvatar: String
        get() = "https://i.pravatar.cc/300?u=$username"

    companion object {
        /**
         * Converteix un JSONObject (amb l'esquema de jsonplaceholder) en un Contacte.
         * getDouble() accepta tant números com textos ("41.3874") i els converteix.
         */
        fun desDeJson(json: JSONObject): Contacte {
            val adreça = json.getJSONObject("address")
            val geo = adreça.getJSONObject("geo")
            return Contacte(
                id = json.getInt("id"),
                nom = json.getString("name"),
                username = json.getString("username"),
                email = json.getString("email"),
                telefon = json.getString("phone"),
                web = json.getString("website"),
                carrer = adreça.getString("street"),
                ciutat = adreça.getString("city"),
                codiPostal = adreça.getString("zipcode"),
                latitud = geo.getDouble("lat"),
                longitud = geo.getDouble("lng")
            )
        }
    }
}
