package cat.institut.dam.contactes

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/**
 * Notificacions — crea el canal i mostra l'avís de "contactes carregats".
 *
 * A partir d'Android 8 (API 26) tota notificació ha de pertànyer a un canal.
 * El canal es crea una sola vegada i el sistema en conserva la configuració.
 */
object Notificacions {

    /** Identificador del canal de notificacions de l'aplicació. */
    const val CANAL = "contactes_carregats"

    /**
     * Mostra la notificació. L'has de cridar només si l'usuari ha concedit el
     * permís `POST_NOTIFICATIONS` (a partir d'Android 13).
     */
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun mostra(context: Context, quantitat: Int) {
        creaCanal(context)

        val notificacio = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(R.drawable.ic_notificacio)
            .setContentTitle(context.getString(R.string.notificacio_titol))
            .setContentText(
                context.resources.getQuantityString(R.plurals.notificacio_text, quantitat, quantitat)
            )
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(1, notificacio)
    }

    /**
     * Crea el canal de notificacions (només fa falta a partir d'API 26).
     */
    private fun creaCanal(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val canal = NotificationChannel(
            CANAL,
            context.getString(R.string.canal_notificacions),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val gestor = context.getSystemService(NotificationManager::class.java)
        gestor.createNotificationChannel(canal)
    }
}
