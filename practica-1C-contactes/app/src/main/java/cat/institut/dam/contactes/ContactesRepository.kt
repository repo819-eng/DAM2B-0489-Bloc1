package cat.institut.dam.contactes

import android.net.Uri

/**
 * ContactesRepository — dades compartides entre les dues pantalles.
 *
 * És un object (patró singleton): només n'hi ha una instància a tota l'app.
 * MainActivity hi desa els contactes carregats i ContacteDetallActivity hi
 * busca el contacte a partir de l'id que rep per l'Intent.
 *
 * Les dades són en memòria: es perden en tancar l'app.
 */
object ContactesRepository {

    private val contactes = mutableListOf<Contacte>()

    /** Ids dels contactes favorits. Un Set no admet duplicats. */
    private val favorits = mutableSetOf<Int>()

    /** Foto triada per l'usuari a la galeria, per id de contacte. */
    private val fotos = mutableMapOf<Int, Uri>()

    /** Llista (només de lectura) dels contactes carregats. */
    val llista: List<Contacte>
        get() = contactes

    /** Substitueix tots els contactes per la llista nova. */
    fun actualitza(novs: List<Contacte>) {
        contactes.clear()
        contactes.addAll(novs)
    }

    /** Busca un contacte pel seu id; retorna null si no hi és. */
    fun contacte(id: Int): Contacte? = contactes.firstOrNull { it.id == id }

    fun esFavorit(id: Int): Boolean = id in favorits

    /** Marca el contacte com a favorit si no ho era, o el desmarca si ho era. */
    fun alternaFavorit(id: Int) {
        if (!favorits.add(id)) favorits.remove(id)
    }

    /**
     * Filtra la llista pel nom, la ciutat o el correu (sense distingir
     * majúscules). Si el text és buit, retorna tota la llista.
     */
    fun cerca(texte: String): List<Contacte> {
        val consulta = texte.trim()
        if (consulta.isEmpty()) return llista
        return contactes.filter {
            it.nom.contains(consulta, ignoreCase = true) ||
                it.ciutat.contains(consulta, ignoreCase = true) ||
                it.email.contains(consulta, ignoreCase = true)
        }
    }

    fun desaFoto(id: Int, uri: Uri) {
        fotos[id] = uri
    }

    fun foto(id: Int): Uri? = fotos[id]
}
