package cat.institut.dam.contactes

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONException
import java.io.IOException

/**
 * MainActivity — la llista de contactes.
 *
 * Carrega els contactes (de la xarxa o, si no n'hi ha, de la còpia local),
 * els desa a ContactesRepository, els mostra en un RecyclerView, els filtra
 * amb el cercador i obre la fitxa de detall en prémer una fila.
 */
class MainActivity : AppCompatActivity() {

    companion object {
        /** Codi de la petició de permís de notificacions. */
        private const val REQUEST_NOTIFICACIONS = 100
    }

    private lateinit var etCerca: EditText
    private lateinit var btnActualitza: Button
    private lateinit var pbCarga: ProgressBar
    private lateinit var txtBuit: TextView
    private lateinit var txtAvis: TextView
    private lateinit var rvContactes: RecyclerView
    private lateinit var adapter: ContacteAdapter

    /** Handler del fil principal: el fil de segon pla hi envia el resultat. */
    private val filPrincipal = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Finestres.aplica(this, findViewById<View>(R.id.arrel))

        etCerca = findViewById(R.id.etCerca)
        btnActualitza = findViewById(R.id.btnActualitza)
        pbCarga = findViewById(R.id.pbCarga)
        txtBuit = findViewById(R.id.txtBuit)
        txtAvis = findViewById(R.id.txtAvis)
        rvContactes = findViewById(R.id.rvContactes)

        // TODO 1: adapter + LinearLayoutManager.
        adapter = ContacteAdapter(
            onContacteClick = { contacte -> obreDetall(contacte) },
            onFavoritClick = { contacte -> ContactesRepository.alternaFavorit(contacte.id) }
        )
        rvContactes.layoutManager = LinearLayoutManager(this)
        rvContactes.adapter = adapter

        // TODO 2: el cercador filtra la llista a cada tecla.
        etCerca.doAfterTextChanged { mostraLlista() }

        // TODO 3: el botó torna a carregar els contactes.
        btnActualitza.setOnClickListener { carrega() }

        // TODO 4: el permís es demana a carrega(), quan les dades ja hi són.
        carrega()
    }

    /**
     * En tornar de la fitxa, el favorit pot haver canviat: refresquem la llista.
     */
    override fun onResume() {
        super.onResume()
        mostraLlista()
    }

    /** Obre la fitxa: l'Intent explícit només porta l'id del contacte. */
    private fun obreDetall(contacte: Contacte) {
        val intent = Intent(this, ContacteDetallActivity::class.java)
        intent.putExtra(ContacteDetallActivity.EXTRA_ID, contacte.id)
        startActivity(intent)
    }

    /**
     * Mostra la llista filtrada pel text del cercador i el missatge
     * corresponent si queda buida.
     */
    private fun mostraLlista() {
        val filtrats = ContactesRepository.cerca(etCerca.text.toString())
        adapter.mostra(filtrats)

        if (filtrats.isEmpty() && pbCarga.visibility != View.VISIBLE) {
            txtBuit.setText(
                if (ContactesRepository.llista.isEmpty()) R.string.txt_buit
                else R.string.txt_buit_cerca
            )
            txtBuit.visibility = View.VISIBLE
        } else {
            txtBuit.visibility = View.GONE
        }
    }

    /**
     * TODO 5: carrega els contactes.
     *
     * La petició HTTP es fa en un fil de segon pla; el resultat torna al fil
     * principal amb el Handler. Si no hi ha xarxa, es carrega la còpia local
     * assets/contactes.json i es mostra l'avís taronja.
     */
    private fun carrega() {
        pbCarga.visibility = View.VISIBLE
        btnActualitza.isEnabled = false
        txtBuit.visibility = View.GONE

        Thread {
            var dadesLocals = false
            val contactes: List<Contacte>? = try {
                ContactesService.desDeXarxa()
            } catch (e: IOException) {
                dadesLocals = true
                llegeixCopiaLocal()
            } catch (e: JSONException) {
                dadesLocals = true
                llegeixCopiaLocal()
            }

            filPrincipal.post {
                if (isFinishing || isDestroyed) return@post
                mostraResultat(contactes, dadesLocals)
            }
        }.start()
    }

    /** Llegeix assets/contactes.json; retorna null si tampoc es pot llegir. */
    private fun llegeixCopiaLocal(): List<Contacte>? = try {
        ContactesService.desDeRecurs(this)
    } catch (e: IOException) {
        null
    } catch (e: JSONException) {
        null
    }

    /** S'executa al fil principal amb el resultat de la càrrega. */
    private fun mostraResultat(contactes: List<Contacte>?, dadesLocals: Boolean) {
        pbCarga.visibility = View.GONE
        btnActualitza.isEnabled = true

        if (contactes == null) {
            Toast.makeText(this, R.string.error_carrega, Toast.LENGTH_LONG).show()
            mostraLlista()
            return
        }

        ContactesRepository.actualitza(contactes)
        if (dadesLocals) {
            txtAvis.setText(R.string.avis_dades_locals)
            txtAvis.visibility = View.VISIBLE
        } else {
            txtAvis.visibility = View.GONE
        }
        mostraLlista()

        // Primer carreguem; després demanem el permís i, si el tenim, notifiquem.
        if (Notificacions.tePermis(this)) {
            Notificacions.contactesCarregats(this, contactes.size)
        } else {
            demanaPermisNotificacions()
        }
    }

    /**
     * A partir d'Android 13 (API 33) cal demanar permís en temps d'execució
     * per poder mostrar notificacions. En versions anteriors el permís no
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
     * Resposta de l'usuari a la petició de permís: si el concedeix, es mostra
     * la notificació; si el denega, se l'avisa amb un Toast i l'app continua.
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
                Notificacions.contactesCarregats(this, ContactesRepository.llista.size)
            } else {
                // TODO 6: avisa l'usuari que no es mostraran notificacions.
                Toast.makeText(this, R.string.permis_denegada, Toast.LENGTH_LONG).show()
            }
        }
    }
}
