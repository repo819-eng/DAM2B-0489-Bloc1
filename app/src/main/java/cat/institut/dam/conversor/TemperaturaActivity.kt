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
 * Conversor de temperatura: Celsius (°C), Fahrenheit (°F) i Kelvin (K).
 *
 * Estratègia: primer es passa el valor a la unitat base (Celsius)
 * i després de Celsius a la unitat destí. Així només calen
 * 3 fórmules d'entrada i 3 de sortida en lloc de 6 parelles.
 */
class TemperaturaActivity : AppCompatActivity() {

    private enum class Unitat(val simbol: String) {
        CELSIUS("°C"), FAHRENHEIT("°F"), KELVIN("K")
    }

    private lateinit var editValor: EditText
    private lateinit var radioGroupDe: RadioGroup
    private lateinit var radioGroupA: RadioGroup
    private lateinit var textResultat: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_temperatura)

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

        // 3) Calcular i mostrar el resultat (2 decimals, sempre amb punt)
        try {
            val resultat = desDeCelsius(aCelsius(valor, de), a)
            textResultat.text = String.format(Locale.US, "%.2f %s", resultat, a.simbol)
        } catch (e: Exception) {
            mostrarError(R.string.error_generic)
        }
    }

    private fun aCelsius(valor: Double, de: Unitat): Double = when (de) {
        Unitat.CELSIUS -> valor
        Unitat.FAHRENHEIT -> (valor - 32.0) * 5.0 / 9.0
        Unitat.KELVIN -> valor - 273.15
    }

    private fun desDeCelsius(celsius: Double, a: Unitat): Double = when (a) {
        Unitat.CELSIUS -> celsius
        Unitat.FAHRENHEIT -> celsius * 9.0 / 5.0 + 32.0
        Unitat.KELVIN -> celsius + 273.15
    }

    private fun unitatOrigen(id: Int): Unitat? = when (id) {
        R.id.radioCelsius -> Unitat.CELSIUS
        R.id.radioFahrenheit -> Unitat.FAHRENHEIT
        R.id.radioKelvin -> Unitat.KELVIN
        else -> null
    }

    private fun unitatDesti(id: Int): Unitat? = when (id) {
        R.id.radioCelsiusA -> Unitat.CELSIUS
        R.id.radioFahrenheitA -> Unitat.FAHRENHEIT
        R.id.radioKelvinA -> Unitat.KELVIN
        else -> null
    }

    private fun mostrarError(missatge: Int) {
        Toast.makeText(this, missatge, Toast.LENGTH_SHORT).show()
    }
}
