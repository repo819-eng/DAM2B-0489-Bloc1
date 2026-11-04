package cat.institut.dam.conversor

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

/**
 * MainActivity — Pantalla d'inici (menú) del Conversor.
 *
 * Cada botó obre la seva conversora amb un INTENT EXPLÍCIT:
 * indiquem la classe exacta de destí i Android l'apila a sobre del menú.
 * El botó enrere la treu de la pila i tornem aquí.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val botoTemperatura = findViewById<Button>(R.id.botoTemperatura)
        val botoLongitud = findViewById<Button>(R.id.botoLongitud)
        val botoMassa = findViewById<Button>(R.id.botoMassa)

        botoTemperatura.setOnClickListener {
            val intent = Intent(this, TemperaturaActivity::class.java)
            startActivity(intent)
        }

        botoLongitud.setOnClickListener {
            val intent = Intent(this, LongitudActivity::class.java)
            startActivity(intent)
        }

        botoMassa.setOnClickListener {
            val intent = Intent(this, MassaActivity::class.java)
            startActivity(intent)
        }
    }
}
