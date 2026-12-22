package cat.institut.dam.contactes

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * MainActivity — la llista de contactes.
 *
 * No carrega dades ni filtra: connecta les vistes, crida el ViewModel i
 * observa els seus LiveData. Quan la base de dades canvia, la llista arriba sola.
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
    private lateinit var viewModel: ContactesViewModel

    /** Total de l'última importació, per a la notificació. */
    private var totalCarregats = 0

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

        viewModel = ViewModelProvider(this)[ContactesViewModel::class.java]

        adapter = ContacteAdapter(
            onContacteClick = { contacte -> obreDetall(contacte) },
            onFavoritClick = { contacte ->
                viewModel.desa(contacte.copy(favorit = !contacte.favorit))
            }
        )
        rvContactes.layoutManager = LinearLayoutManager(this)
        rvContactes.adapter = adapter

        etCerca.doAfterTextChanged { text -> viewModel.cerca(text?.toString().orEmpty()) }
        btnActualitza.setOnClickListener { viewModel.recarrega() }
        btnAfegir.setOnClickListener { obreAfegir() }

        viewModel.carregaInicial()
        observaViewModel()

        // Només en obrir l'app: en girar el mòbil el diàleg pot continuar obert.
        if (savedInstanceState == null) demanaPermisNotificacions()
    }

    private fun observaViewModel() {
        viewModel.contactes.observe(this) { contactes ->
            adapter.actualitza(contactes)
            actualitzaTextBuit(contactes)
        }
        viewModel.carregant.observe(this) { carregant ->
            pbCarga.visibility = if (carregant) View.VISIBLE else View.GONE
            actualitzaTextBuit(viewModel.contactes.value)
        }
        viewModel.contactesCarregats.observe(this) { quantitat ->
            if (quantitat != null) {
                totalCarregats = quantitat
                notificaCarrega(quantitat)
                viewModel.contactesCarregatsMostrats()
            }
        }
        viewModel.error.observe(this) { hiHaError ->
            if (hiHaError) {
                Toast.makeText(this, R.string.error_carrega, Toast.LENGTH_LONG).show()
                viewModel.errorMostrat()
            }
        }
    }

    /**
     * Mostra el text de llista buida. Mentre es carrega (o si la consulta encara
     * no ha acabat, contactes == null) no se sap si és buida: queda amagat.
     */
    private fun actualitzaTextBuit(contactes: List<Contacte>?) {
        val esBuida = viewModel.carregant.value != true && contactes?.isEmpty() == true
        txtBuit.visibility = if (esBuida) View.VISIBLE else View.GONE
        txtBuit.setText(
            if (etCerca.text.isBlank()) R.string.txt_buit else R.string.txt_buit_cerca
        )
    }

    /** L'Intent explícit només porta l'id; la fitxa busca la resta a la base de dades. */
    private fun obreDetall(contacte: Contacte) {
        val intent = Intent(this, ContacteDetallActivity::class.java)
        intent.putExtra(ContacteDetallActivity.EXTRA_ID, contacte.id)
        startActivity(intent)
    }

    private fun obreAfegir() {
        startActivity(Intent(this, AfegirContacteActivity::class.java))
    }

    /** Sense permís no fa res: l'app continua funcionant sense notificacions. */
    private fun notificaCarrega(quantitat: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        if (quantitat > 0) Notificacions.mostra(this, quantitat)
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
            // Resultat buit: la petició s'ha interromput, l'usuari no ha respost.
            if (grantResults.isEmpty()) return
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // El total importat, no el nombre de files filtrades per la cerca.
                notificaCarrega(if (totalCarregats > 0) totalCarregats else adapter.itemCount)
            } else {
                Toast.makeText(this, R.string.permis_denegada, Toast.LENGTH_LONG).show()
            }
        }
    }
}
