package cat.institut.dam.contactes

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.AlarmClock
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * ContacteDetallActivity — la fitxa d'un contacte.
 *
 * Rep només l'id del contacte per l'Intent (EXTRA_ID) i busca la resta de
 * dades a ContactesRepository. Els sis botons obren altres aplicacions del
 * sistema amb Intents implícits.
 */
class ContacteDetallActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "cat.institut.dam.contactes.EXTRA_ID"
        private const val REQUEST_FOTO = 200
    }

    private lateinit var contacte: Contacte
    private lateinit var ivFoto: ImageView

    private val filPrincipal = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detall)
        Finestres.aplica(this, findViewById(R.id.arrel))

        val id = intent.getIntExtra(EXTRA_ID, -1)
        val trobat = ContactesRepository.contacte(id)
        if (trobat == null) {
            Toast.makeText(this, R.string.error_contacte, Toast.LENGTH_LONG).show()
            finish()
            return
        }
        contacte = trobat

        ivFoto = findViewById(R.id.ivFoto)
        ivFoto.clipToOutline = true  // retalla la foto amb la forma del cercle
        mostraDades()
        mostraFoto()
        configuraBotons()
    }

    private fun mostraDades() {
        findViewById<TextView>(R.id.tvNom).text = contacte.nom
        findViewById<TextView>(R.id.tvEmail).text = contacte.email
        findViewById<TextView>(R.id.tvTelefon).text = contacte.telefon
        findViewById<TextView>(R.id.tvAdreca).text = contacte.adreçaCompleta
        findViewById<TextView>(R.id.tvWeb).text = contacte.web

        val chkFavorit = findViewById<CheckBox>(R.id.chkFavorit)
        chkFavorit.isChecked = ContactesRepository.esFavorit(contacte.id)
        chkFavorit.setOnCheckedChangeListener { _, _ ->
            ContactesRepository.alternaFavorit(contacte.id)
        }
    }

    /**
     * Si l'usuari ha triat una foto a la galeria, es mostra aquesta. Si no, es
     * posa el dibuix per defecte i es baixa l'avatar en un fil de segon pla.
     */
    private fun mostraFoto() {
        val fotoPropia = ContactesRepository.foto(contacte.id)
        if (fotoPropia != null) {
            ivFoto.setImageURI(fotoPropia)
            return
        }
        ivFoto.setImageResource(R.drawable.ic_contacte)
        val url = contacte.urlAvatar
        Thread {
            val bitmap = ContactesService.baixaImatge(url)
            filPrincipal.post {
                // Si l'usuari ha triat una foto mentrestant, no la trepitgem.
                if (bitmap != null && !isDestroyed &&
                    ContactesRepository.foto(contacte.id) == null
                ) {
                    ivFoto.setImageBitmap(bitmap)
                }
            }
        }.start()
    }

    private fun configuraBotons() {
        findViewById<Button>(R.id.btnTrucar).setOnClickListener {
            obre(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contacte.telefon}")))
        }
        findViewById<Button>(R.id.btnCorreu).setOnClickListener {
            obre(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${contacte.email}")))
        }
        findViewById<Button>(R.id.btnMapa).setOnClickListener {
            val etiqueta = Uri.encode(contacte.nom)
            val posicio = "${contacte.latitud},${contacte.longitud}"
            obre(Intent(Intent.ACTION_VIEW, Uri.parse("geo:$posicio?q=$posicio($etiqueta)")))
        }
        findViewById<Button>(R.id.btnWeb).setOnClickListener {
            // El servidor torna l'adreça sense esquema (hildegard.org): l'afegim.
            var web = contacte.web
            if (!web.startsWith("http")) web = "https://$web"
            obre(Intent(Intent.ACTION_VIEW, Uri.parse(web)))
        }
        findViewById<Button>(R.id.btnAlarma).setOnClickListener {
            val alarma = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, 9)
                putExtra(AlarmClock.EXTRA_MINUTES, 0)
                putExtra(AlarmClock.EXTRA_MESSAGE, getString(R.string.alarma_missatge, contacte.nom))
            }
            obre(alarma)
        }
        findViewById<Button>(R.id.btnGaleria).setOnClickListener { triaFoto() }
    }

    /**
     * Llança un Intent implícit. Si cap app el pot atendre, Android llança
     * ActivityNotFoundException: avisem l'usuari en lloc de fer petar l'app.
     */
    private fun obre(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_app_no_disponible, Toast.LENGTH_LONG).show()
        } catch (e: SecurityException) {
            Toast.makeText(this, R.string.error_app_no_disponible, Toast.LENGTH_LONG).show()
        }
    }

    /** Obre el selector de documents del sistema per triar una imatge. */
    @Suppress("DEPRECATION")
    private fun triaFoto() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
            )
        }
        try {
            startActivityForResult(intent, REQUEST_FOTO)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_app_no_disponible, Toast.LENGTH_LONG).show()
        }
    }

    /** El selector torna una URI content://; la desem al repositori i la mostrem. */
    @Deprecated("Fem servir startActivityForResult com a l'enunciat")
    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_FOTO || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        try {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (e: SecurityException) {
            // Alguns selectors no concedeixen un permís persistent: la foto es veu igual.
        }
        ContactesRepository.desaFoto(contacte.id, uri)
        ivFoto.setImageURI(uri)
    }
}
