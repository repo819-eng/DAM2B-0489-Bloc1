package cat.institut.dam.practica1

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // Etiqueta que utilitzarem per filtrar els missatges al Logcat
    private val ETIQUETA = "CicleVida"

    // Referència opcional al TextView on mostrarem l'estat actual
    private lateinit var textEstat: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // TODO: Inicialitzar textEstat amb findViewById si l'utilitzeu
        // TODO: Registrar amb Log.d que s'ha cridat onCreate()
    }

    override fun onStart() {
        super.onStart()
        // TODO: Registrar amb Log.d que s'ha cridat onStart()
    }

    override fun onResume() {
        super.onResume()
        // TODO: Registrar amb Log.d que s'ha cridat onResume()
    }

    override fun onPause() {
        super.onPause()
        // TODO: Registrar amb Log.d que s'ha cridat onPause()
    }

    override fun onStop() {
        super.onStop()
        // TODO: Registrar amb Log.d que s'ha cridat onStop()
    }

    override fun onDestroy() {
        super.onDestroy()
        // TODO: Registrar amb Log.d que s'ha cridat onDestroy()
    }
}
