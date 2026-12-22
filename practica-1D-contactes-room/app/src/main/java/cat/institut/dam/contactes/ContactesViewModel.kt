package cat.institut.dam.contactes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

/**
 * ContactesViewModel — l'estat de les pantalles; sobreviu al gir del mòbil.
 *
 * Cada Activity té la seva instància: el que comparteixen és la base de dades.
 */
class ContactesViewModel(application: Application) : AndroidViewModel(application) {

    private val repositori = ContactesRepository(application)

    private val textCerca = MutableLiveData("")

    /** Cada canvi de textCerca deixa la consulta anterior i observa la nova. */
    val contactes: LiveData<List<Contacte>> = textCerca.switchMap { text ->
        if (text.isBlank()) repositori.tots() else repositori.cerca(text)
    }

    private val _carregant = MutableLiveData(false)
    val carregant: LiveData<Boolean> get() = _carregant

    private val _error = MutableLiveData(false)
    val error: LiveData<Boolean> get() = _error

    /** Esdeveniment d'un sol ús: total de contactes després d'una importació correcta. */
    private val _contactesCarregats = MutableLiveData<Int?>()
    val contactesCarregats: LiveData<Int?> get() = _contactesCarregats

    private var carregaInicialFeta = false

    /** La crida MainActivity; el flag evita repetir-la en girar la pantalla. */
    fun carregaInicial() {
        if (carregaInicialFeta) return
        carregaInicialFeta = true
        importa { repositori.ompleSiEsBuida(getApplication()) }
    }

    fun recarrega() {
        importa { repositori.importaDeProva(getApplication()) }
    }

    /** Part comuna de les dues càrregues: barra de progrés, resultat i error. */
    private fun importa(operacio: suspend () -> Int?) {
        viewModelScope.launch {
            _carregant.value = true
            try {
                val total = operacio()
                if (total != null) _contactesCarregats.value = total
            } catch (e: Exception) {
                _error.value = true
            } finally {
                _carregant.value = false
            }
        }
    }

    fun cerca(text: String) {
        textCerca.value = text.trim()
    }

    suspend fun contacte(id: Int): Contacte? = repositori.contacte(id)

    fun desa(contacte: Contacte) {
        viewModelScope.launch {
            repositori.desa(contacte)
        }
    }

    /** Versió suspend: qui la crida espera que s'hagi desat abans de tancar. */
    suspend fun desaNouEspera(contacte: Contacte): Int = repositori.desaNou(contacte)

    /** Versió suspend: qui la crida espera que s'hagi esborrat abans de tancar. */
    suspend fun esborraEspera(contacte: Contacte) = repositori.esborra(contacte)

    fun errorMostrat() {
        _error.value = false
    }

    fun contactesCarregatsMostrats() {
        _contactesCarregats.value = null
    }
}
