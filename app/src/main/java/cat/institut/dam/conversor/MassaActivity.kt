package cat.institut.dam.conversor

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

/**
 * Conversor de massa: quilogram (kg), lliura (lb) i unça (oz).
 *
 * Els factors es prenen directament de la taula de l'enunciat (apartat 4.6)
 * per a cada parella origen → destí. Passar per la unitat base acumulava
 * error d'arrodoniment.
 */
class MassaActivity : AppCompatActivity() {

    private enum class Unitat(val simbol: String) {
        QUILOGRAM("kg"), LLIURA("lb"), UNCA("oz")
    }

    private lateinit var editValor: EditText
    private lateinit var radioGroupDe: RadioGroup
    private lateinit var radioGroupA: RadioGroup
    private lateinit var textResultat: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_massa)

        editValor = findViewById(R.id.editValor)
        radioGroupDe = findViewById(R.id.radioGroupDe)
        radioGroupA = findViewById(R.id.radioGroupA)
        textResultat = findViewById(R.id.textResultat)

        findViewById<Button>(R.id.botoConvertir).setOnClickListener { convertir() }
    }

    private fun convertir() {
        // 1) Llegir i validar el valor
        val text = editValor.text.toString().trim()
        if (text.isEmpty()) {
            mostrarError(R.string.error_buid)
            return
        }
        val valor = text.toDoubleOrNull()
        if (valor == null) {
            mostrarError(R.string.error_numeric)
            return
        }

        // 2) Llegir les unitats seleccionades (null si no n'hi ha cap)
        val de = unitatOrigen(radioGroupDe.checkedRadioButtonId)
        val a = unitatDesti(radioGroupA.checkedRadioButtonId)
        if (de == null || a == null) {
            mostrarError(R.string.error_generic)
            return
        }
        if (de == a) {
            mostrarError(R.string.error_unitats)
            return
        }

        // 3) Calcular i mostrar el resultat (4 decimals, sempre amb punt)
        try {
            val resultat = valor * factor(de, a)
            textResultat.text = String.format(Locale.US, "%.4f %s", resultat, a.simbol)
        } catch (e: Exception) {
            mostrarError(R.string.error_generic)
        }
    }

    /** Quantes unitats "a" hi ha en 1 unitat "de" (taula de l'enunciat). */
    private fun factor(de: Unitat, a: Unitat): Double = when (de to a) {
        Unitat.QUILOGRAM to Unitat.LLIURA -> 2.20462
        Unitat.QUILOGRAM to Unitat.UNCA -> 35.27396
        Unitat.LLIURA to Unitat.QUILOGRAM -> 0.453592
        Unitat.LLIURA to Unitat.UNCA -> 16.0
        Unitat.UNCA to Unitat.QUILOGRAM -> 0.0283495
        Unitat.UNCA to Unitat.LLIURA -> 0.0625
        else -> throw IllegalArgumentException("Parella d'unitats no vàlida")
    }

    private fun unitatOrigen(id: Int): Unitat? = when (id) {
        R.id.radioQuilogram -> Unitat.QUILOGRAM
        R.id.radioLliura -> Unitat.LLIURA
        R.id.radioUnca -> Unitat.UNCA
        else -> null
    }

    private fun unitatDesti(id: Int): Unitat? = when (id) {
        R.id.radioQuilogramA -> Unitat.QUILOGRAM
        R.id.radioLliuraA -> Unitat.LLIURA
        R.id.radioUncaA -> Unitat.UNCA
        else -> null
    }

    private fun mostrarError(missatge: Int) {
        Toast.makeText(this, missatge, Toast.LENGTH_SHORT).show()
    }
}
