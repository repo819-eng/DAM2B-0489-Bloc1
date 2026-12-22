package cat.institut.dam.contactes

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

/**
 * AfegirContacteActivity — formulari d'alta d'un contacte nou.
 *
 * El nom i el correu són obligatoris. L'id l'assigna el DAO.
 */
class AfegirContacteActivity : AppCompatActivity() {

    private lateinit var etNom: EditText
    private lateinit var etEmail: EditText
    private lateinit var etTelefon: EditText
    private lateinit var etCiutat: EditText
    private lateinit var etWeb: EditText
    private lateinit var btnDesa: Button
    private lateinit var viewModel: ContactesViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_afegir)
        Finestres.aplica(this, findViewById(R.id.arrel))

        etNom = findViewById(R.id.etNom)
        etEmail = findViewById(R.id.etEmail)
        etTelefon = findViewById(R.id.etTelefon)
        etCiutat = findViewById(R.id.etCiutat)
        etWeb = findViewById(R.id.etWeb)
        btnDesa = findViewById(R.id.btnDesa)
        viewModel = ViewModelProvider(this)[ContactesViewModel::class.java]

        btnDesa.setOnClickListener { desa() }
        findViewById<Button>(R.id.btnCancel).setOnClickListener { finish() }
    }

    private fun desa() {
        val nom = etNom.text.toString().trim()
        val email = etEmail.text.toString().trim()
        if (nom.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, R.string.error_camps_obligatoris, Toast.LENGTH_LONG).show()
            return
        }

        val nou = Contacte.buit().copy(
            nom = nom,
            username = email.substringBefore("@"),
            email = email,
            telefon = etTelefon.text.toString().trim(),
            ciutat = etCiutat.text.toString().trim(),
            web = etWeb.text.toString().trim()
        )

        // Desactivat mentre es desa: un doble toc crearia el contacte dues vegades.
        btnDesa.isEnabled = false
        lifecycleScope.launch {
            viewModel.desaNouEspera(nou)
            Toast.makeText(this@AfegirContacteActivity, R.string.contacte_desat, Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
