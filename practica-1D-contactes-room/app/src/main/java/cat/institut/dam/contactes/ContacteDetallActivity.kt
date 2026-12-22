package cat.institut.dam.contactes

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * ContacteDetallActivity — la fitxa d'un contacte.
 *
 * A l'esquelet només hi ha la base. Has de fer tu:
 * - recuperar l'identificador del contacte de l'`Intent` (EXTRA_ID),
 * - consultar el contacte a través del ViewModel (mètode `contacte(id)`),
 * - omplir les vistes i connectar els botons d'`Intent` implícit,
 * - desactivar els botons de telèfon, correu, mapa o web si el contacte no
 *   té la dada corresponent,
 * - afegir el botó d'esborrar amb un `AlertDialog` de confirmació.
 */
class ContacteDetallActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "cat.institut.dam.contactes.EXTRA_ID"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detall)
        Finestres.aplica(this, findViewById(R.id.arrel))

        // TODO: implementa la pantalla de detall.
    }
}
