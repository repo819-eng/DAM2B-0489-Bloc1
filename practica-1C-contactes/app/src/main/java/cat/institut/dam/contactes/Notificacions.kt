package cat.institut.dam.contactes

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/**
 * Notificacions — canal i notificació de "contactes carregats".
 */
object Notificacions {

    private const val ID_CANAL = "contactes"
    private const val ID_NOTIFICACIO = 1

    /**
     * Des d'Android 8 (API 26) tota notificació ha d'anar dins d'un canal.
     * Crear-lo diverses vegades no fa res de dolent: si ja existeix, s'ignora.
     */
    private fun creaCanal(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val canal = NotificationChannel(
            ID_CANAL,
            context.getString(R.string.canal_notificacions),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(canal)
    }

    /** Hi ha permís per mostrar notificacions? (abans d'Android 13 sempre sí) */
    fun tePermis(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

    /** Mostra la notificació amb el nombre de contactes. Sense permís, no fa res. */
    fun contactesCarregats(context: Context, total: Int) {
        if (!tePermis(context)) return
        creaCanal(context)
        val notificacio = NotificationCompat.Builder(context, ID_CANAL)
            .setSmallIcon(R.drawable.ic_notificacio)
            .setContentTitle(context.getString(R.string.notificacio_titol))
            .setContentText(context.getString(R.string.notificacio_text, total))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(ID_NOTIFICACIO, notificacio)
        } catch (e: SecurityException) {
            // L'usuari pot haver retirat el permís just ara: simplement no es mostra.
        }
    }
}
