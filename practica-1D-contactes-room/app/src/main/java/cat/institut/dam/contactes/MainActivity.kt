package cat.institut.dam.contactes

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

/**
 * MainActivity — la llista de contactes.
 *
 * Aquesta classe és l'esquelet de la Pràctica 1D: la interfície ja està
 * connectada, però la part de les dades (Room + ViewModel) i l'alta d'un
 * contacte les has de fer tu. Busca els TODO.
 *
 * La resta de peces ja les tens al projecte:
 * - `Contacte.kt` — el model (entitat de Room)
 * - `ContactesService.kt` — lectura de contactes de la xarxa i del fitxer local
 * - `ContacteAdapter.kt` — l'adapter del RecyclerView
 */
class MainActivity : AppCompatActivity() {

    companion object {
        /** Codi de la petició de permís de notificacions. */
        private const val REQUEST_NOTIFICACIONS = 100
    }

    private lateinit var etCerca: EditText
    private lateinit var btnActualitza: Button
    private lateinit var btnAfegir: Button
    private lateinit var pbCarga: ProgressBar
    private lateinit var txtBuit: TextView
    private lateinit var rvContactes: RecyclerView
    private lateinit var adapter: ContacteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Finestres.aplica(this, findViewById(R.id.arrel))

        etCerca = findViewById(R.id.etCerca)
        btnActualitza = findViewById(R.id.btnActualitza)
        btnAfegir = findViewById(R.id.btnAfegir)
        pbCarga = findViewById(R.id.pbCarga)
        txtBuit = findViewById(R.id.txtBuit)
        rvContactes = findViewById(R.id.rvContactes)

        // TODO 1: crea el ContacteAdapter, assigna'l al RecyclerView i posa-li
        //         un LinearLayoutManager.
        //
        //         rvContactes.layoutManager = LinearLayoutManager(this)
        //         rvContactes.adapter = adapter

        // TODO 2: crea el ContactesViewModel amb ViewModelProvider i observa
        //         `contactes`, `carregant` i `contactesCarregats`.
        //         - `contactes` omple l'adapter.
        //         - `carregant` controla `pbCarga` i amaga `txtBuit` mentre es
        //           carrega.
        //         - `contactesCarregats` només arriba després d'una importació
        //           correcta; és quan s'ha de mostrar la notificació.
        //         Crida `viewModel.carregaInicial()` abans de registrar els
        //         observadors.
        //
        //         viewModel = ViewModelProvider(this)[ContactesViewModel::class.java]
        //         viewModel.carregaInicial()
        //         viewModel.contactes.observe(this) { contactes -> ... }

        // TODO 3: el cercador ha de canviar el filtre del ViewModel a cada tecla.
        //
        //         etCerca.doAfterTextChanged { text -> viewModel.cerca(...) }

        // TODO 4: el botó «Actualitza» importa de nou les dades de prova.
        //         El botó «Afegeix» obre AfegirContacteActivity.

        demanaPermisNotificacions()
    }

    /**
     * A partir d'Android 13 (API 33) cal demanar permís en temps d'execució
     * per poder mostrar notificacions. En versions anteriors el permis no
     * existeix i no cal demanar-lo.
     */
    private fun demanaPermisNotificacions() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val permissio = Manifest.permission.POST_NOTIFICATIONS
        if (ContextCompat.checkSelfPermission(this, permissio) == PackageManager.PERMISSION_GRANTED) {
            return
        }
        requestPermissions(arrayOf(permissio), REQUEST_NOTIFICACIONS)
    }

    /**
     * Resposta de l'usuari a la petició de permís: si el concedeix, mostra la
     * notificació amb el recompte actual; si el denega, avisa'l amb un Toast.
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_NOTIFICACIONS) {
            val concedit = grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            if (concedit) {
                // TODO 5a: mostra la notificació amb el total de l'última
                //          importació correcta (no el nombre filtrat per la
                //          cerca). Si encara no ha arribat cap event, pots
                //          fer servir `adapter.itemCount`.
            } else {
                // TODO 5b: avisa l'usuari que no es mostraran notificacions.
            }
        }
    }
}
