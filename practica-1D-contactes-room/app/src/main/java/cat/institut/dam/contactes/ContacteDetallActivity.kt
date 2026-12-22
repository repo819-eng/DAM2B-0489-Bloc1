package cat.institut.dam.contactes

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.AlarmClock
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ContacteDetallActivity — la fitxa d'un contacte.
 *
 * Rep l'id per l'Intent (EXTRA_ID) i demana el contacte al ViewModel. Els sis
 * botons de la 1C obren altres apps; «Esborra» demana confirmació.
 */
class ContacteDetallActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "cat.institut.dam.contactes.EXTRA_ID"
        private const val REQUEST_FOTO = 200
        private const val CLAU_FOTO = "foto_triada"
    }

    private lateinit var viewModel: ContactesViewModel
    private lateinit var ivFoto: ImageView

    /** Foto triada a la galeria. No es desa a la base de dades. */
    private var fotoTriada: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detall)
        Finestres.aplica(this, findViewById(R.id.arrel))

        ivFoto = findViewById(R.id.ivFoto)
        ivFoto.clipToOutline = true  // retalla la foto amb la forma del cercle
        fotoTriada = savedInstanceState?.getString(CLAU_FOTO)?.let { Uri.parse(it) }

        viewModel = ViewModelProvider(this)[ContactesViewModel::class.java]
        val id = intent.getIntExtra(EXTRA_ID, -1)
        lifecycleScope.launch {
            val contacte = viewModel.contacte(id)
            if (contacte == null) {
                Toast.makeText(this@ContacteDetallActivity, R.string.error_contacte, Toast.LENGTH_LONG).show()
                finish()
                return@launch
            }
            mostraDades(contacte)
            configuraBotons(contacte)
            mostraFoto(contacte)
        }
    }

    /** La foto triada ha de continuar a la fitxa en girar el mòbil. */
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(CLAU_FOTO, fotoTriada?.toString())
    }

    private fun mostraDades(contacte: Contacte) {
        findViewById<TextView>(R.id.tvNom).text = contacte.nom
        findViewById<TextView>(R.id.tvEmail).text = contacte.email
        findViewById<TextView>(R.id.tvTelefon).text = contacte.telefon
        findViewById<TextView>(R.id.tvAdreca).text = contacte.adreçaCompleta
        findViewById<TextView>(R.id.tvWeb).text = contacte.web

        // Només de lectura: el favorit es canvia des de la llista.
        val chkFavorit = findViewById<CheckBox>(R.id.chkFavorit)
        chkFavorit.isChecked = contacte.favorit
        chkFavorit.isClickable = false
        chkFavorit.isFocusable = false
    }

    /** Mostra la foto triada o, si no n'hi ha, baixa l'avatar en segon pla. */
    private suspend fun mostraFoto(contacte: Contacte) {
        if (fotoTriada == null) {
            val avatar = withContext(Dispatchers.IO) {
                ContactesService.baixaImatge(contacte.urlAvatar)
            }
            // L'usuari pot haver triat una foto mentre es baixava l'avatar.
            if (avatar != null && fotoTriada == null) ivFoto.setImageBitmap(avatar)
        }
        fotoTriada?.let { ivFoto.setImageURI(it) }
    }

    private fun configuraBotons(contacte: Contacte) {
        // Un contacte creat al formulari pot no tenir totes les dades.
        boto(R.id.btnTrucar, contacte.telefon.isNotBlank()) {
            obre(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contacte.telefon}")))
        }
        boto(R.id.btnCorreu, contacte.email.isNotBlank()) {
            obre(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${contacte.email}")))
        }
        boto(R.id.btnMapa, contacte.latitud != 0.0 || contacte.longitud != 0.0) {
            val etiqueta = Uri.encode(contacte.nom)
            val posicio = "${contacte.latitud},${contacte.longitud}"
            obre(Intent(Intent.ACTION_VIEW, Uri.parse("geo:$posicio?q=$posicio($etiqueta)")))
        }
        boto(R.id.btnWeb, contacte.web.isNotBlank()) {
            // El servidor torna l'adreça sense esquema (hildegard.org): l'afegim.
            val web = if (contacte.web.startsWith("http")) contacte.web else "https://${contacte.web}"
            obre(Intent(Intent.ACTION_VIEW, Uri.parse(web)))
        }
        boto(R.id.btnAlarma, true) {
            obre(Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, 9)
                putExtra(AlarmClock.EXTRA_MINUTES, 0)
                putExtra(AlarmClock.EXTRA_MESSAGE, getString(R.string.alarma_missatge, contacte.nom))
            })
        }
        boto(R.id.btnGaleria, true) { triaFoto() }
        boto(R.id.btnEsborrar, true) { confirmaEsborrar(contacte) }
    }

    private fun boto(id: Int, actiu: Boolean, accio: () -> Unit) {
        val boto = findViewById<Button>(id)
        boto.isEnabled = actiu
        // L'estil del botó no canvia de color en desactivar-lo: es fa més clar aquí.
        boto.alpha = if (actiu) 1f else 0.4f
        boto.setOnClickListener { accio() }
    }

    /** Llança un Intent implícit; si cap app el pot atendre, avisa l'usuari. */
    private fun obre(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_app_no_disponible, Toast.LENGTH_LONG).show()
        }
    }

    /** Esborrar no es pot desfer: es demana confirmació. */
    private fun confirmaEsborrar(contacte: Contacte) {
        AlertDialog.Builder(this)
            .setTitle(R.string.esborrar_titol)
            .setMessage(getString(R.string.esborrar_missatge, contacte.nom))
            .setPositiveButton(R.string.btn_esborrar) { _, _ ->
                lifecycleScope.launch {
                    viewModel.esborraEspera(contacte)
                    finish()
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    /** Obre el selector de documents del sistema per triar una imatge. */
    @Suppress("DEPRECATION")
    private fun triaFoto() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
        }
        try {
            startActivityForResult(intent, REQUEST_FOTO)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_app_no_disponible, Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Es fa servir startActivityForResult, com a la 1C")
    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_FOTO || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        fotoTriada = uri
        ivFoto.setImageURI(uri)
    }
}
