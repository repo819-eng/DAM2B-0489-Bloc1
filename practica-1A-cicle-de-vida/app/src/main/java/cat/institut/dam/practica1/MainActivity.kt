package cat.institut.dam.practica1

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    companion object {
        // Etiqueta única per filtrar al Logcat (tag:CicleVida); declarada un sol cop (DRY)
        private const val ETIQUETA = "CicleVida"

        // El companion object viu mentre viu el procés, no l'Activity:
        // per això sobreviu a la destrucció/recreació en girar la pantalla
        private var comptadorOnCreate = 0
    }

    // Referència al TextView on mostrem l'últim mètode cridat
    private lateinit var textEstat: TextView

    // Referència al TextView del comptador de creacions
    private lateinit var textComptador: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Les vistes només existeixen després de setContentView
        textEstat = findViewById(R.id.textEstat)
        textComptador = findViewById(R.id.textComptador)

        comptadorOnCreate++
        textComptador.text = getString(R.string.text_comptador, comptadorOnCreate)

        registra("onCreate()", "L'activitat s'està creant (crida número $comptadorOnCreate)")
    }

    override fun onStart() {
        super.onStart()
        registra("onStart()", "L'activitat es fa visible per a l'usuari")
    }

    override fun onResume() {
        super.onResume()
        registra("onResume()", "L'activitat passa a primer pla i obté el focus")
    }

    override fun onPause() {
        super.onPause()
        registra("onPause()", "L'activitat perd el focus (encara pot ser parcialment visible)")
    }

    override fun onStop() {
        super.onStop()
        registra("onStop()", "L'activitat deixa de ser visible per a l'usuari")
    }

    override fun onDestroy() {
        super.onDestroy()
        registra("onDestroy()", "L'activitat s'està destruint i s'allibera de memòria")
    }

    /**
     * Els sis mètodes fan el mateix (registrar al Logcat i mostrar l'estat),
     * així que ho centralitzem aquí per no repetir codi.
     */
    private fun registra(metode: String, descripcio: String) {
        Log.d(ETIQUETA, "$metode -> $descripcio")
        textEstat.text = getString(R.string.estat_actual, metode)
    }
}