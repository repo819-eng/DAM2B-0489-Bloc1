package cat.institut.dam.contactes

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * AfegirContacteActivity — formulari d'alta d'un contacte nou.
 *
 * A l'esquelet només hi ha la base. Has de fer tu:
 * - llegir les dades del formulari (nom, correu, telèfon, ciutat i web),
 * - validar que el nom i el correu no siguin buits,
 * - construir un `Contacte` nou amb `id = 0`,
 * - desar-lo amb el mètode `desaNouEspera(contacte)` del ViewModel: el DAO
 *   assigna el següent `id` lliure dins d'una transacció,
 * - tancar la pantalla amb `finish()`.
 *
 * El layout `activity_afegir.xml` ja està fet i els camps hi són.
 */
class AfegirContacteActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_afegir)
        Finestres.aplica(this, findViewById(R.id.arrel))

        // TODO: implementa el formulari d'alta.
    }
}
