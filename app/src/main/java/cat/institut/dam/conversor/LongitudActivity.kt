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
 * Conversor de longitud: quilòmetre (km), milla (mi) i yarda (yd).
 *
 * Els factors es prenen directament de la taula de l'enunciat (apartat 4.6)
 * per a cada parella origen → destí. Passar per la unitat base acumulava
 * error d'arrodoniment (p. ex. 1 mi → yd donava 1759.9956 en lloc de 1760.0000).
 */
class LongitudActivity : AppCompatActivity() {

    private enum class Unitat(val simbol: String) {
        QUILOMETRE("km"), MILLA("mi"), YARDA("yd")
    }

    private lateinit var editValor: EditText
    private lateinit var radioGroupDe: RadioGroup
    private lateinit var radioGroupA: RadioGroup
    private lateinit var textResultat: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_longitud)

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
        Unitat.QUILOMETRE to Unitat.MILLA -> 0.621371
        Unitat.QUILOMETRE to Unitat.YARDA -> 1093.6133
        Unitat.MILLA to Unitat.QUILOMETRE -> 1.60934
        Unitat.MILLA to Unitat.YARDA -> 1760.0
        Unitat.YARDA to Unitat.QUILOMETRE -> 0.0009144
        Unitat.YARDA to Unitat.MILLA -> 0.000568182
        else -> throw IllegalArgumentException("Parella d'unitats no vàlida")
    }

    private fun unitatOrigen(id: Int): Unitat? = when (id) {
        R.id.radioQuilometre -> Unitat.QUILOMETRE
        R.id.radioMilla -> Unitat.MILLA
        R.id.radioYarda -> Unitat.YARDA
        else -> null
    }

    private fun unitatDesti(id: Int): Unitat? = when (id) {
        R.id.radioQuilometreA -> Unitat.QUILOMETRE
        R.id.radioMillaA -> Unitat.MILLA
        R.id.radioYardaA -> Unitat.YARDA
        else -> null
    }

    private fun mostrarError(missatge: Int) {
        Toast.makeText(this, missatge, Toast.LENGTH_SHORT).show()
    }
}
