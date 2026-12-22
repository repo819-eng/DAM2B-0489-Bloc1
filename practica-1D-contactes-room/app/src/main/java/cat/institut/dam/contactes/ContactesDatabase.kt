package cat.institut.dam.contactes

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * ContactesDatabase — la base de dades `contactes.db`, amb una sola instància
 * per a tota l'aplicació.
 */
@Database(
    entities = [Contacte::class],
    version = 1,
    exportSchema = false
)
abstract class ContactesDatabase : RoomDatabase() {

    abstract fun contacteDao(): ContacteDao

    companion object {
        private const val NOM_BASE_DE_DADES = "contactes.db"

        @Volatile
        private var instancia: ContactesDatabase? = null

        fun get(context: Context): ContactesDatabase {
            return instancia ?: synchronized(this) {
                // applicationContext: aquest objecte viu més que cap Activity.
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    ContactesDatabase::class.java,
                    NOM_BASE_DE_DADES
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instancia = it }
            }
        }
    }
}
