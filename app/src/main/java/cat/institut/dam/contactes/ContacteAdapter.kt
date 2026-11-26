package cat.institut.dam.contactes

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * ContacteAdapter — connecta la llista de contactes amb el RecyclerView.
 *
 * L'adapter no decideix què passa en prémer: avisa la Activity amb dos
 * callbacks (onContacteClick i onFavoritClick).
 */
class ContacteAdapter(
    private val onContacteClick: (Contacte) -> Unit,
    private val onFavoritClick: (Contacte) -> Unit
) : RecyclerView.Adapter<ContacteAdapter.ContacteViewHolder>() {

    private var contactes: List<Contacte> = emptyList()

    /** Canvia les dades que es mostren (per exemple, després de filtrar). */
    fun mostra(novs: List<Contacte>) {
        contactes = novs
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContacteViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contacte, parent, false)
        return ContacteViewHolder(vista)
    }

    override fun onBindViewHolder(holder: ContacteViewHolder, position: Int) {
        holder.vincula(contactes[position])
    }

    override fun getItemCount(): Int = contactes.size

    /** Guarda les referències a les vistes d'una fila per no buscar-les cada cop. */
    inner class ContacteViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {
        private val tvInicials: TextView = vista.findViewById(R.id.tvInicials)
        private val tvNom: TextView = vista.findViewById(R.id.tvNom)
        private val tvCiutat: TextView = vista.findViewById(R.id.tvCiutat)
        private val tvCorreu: TextView = vista.findViewById(R.id.tvCorreu)
        private val chkFavorit: CheckBox = vista.findViewById(R.id.chkFavorit)

        fun vincula(contacte: Contacte) {
            tvInicials.text = contacte.inicials
            tvNom.text = contacte.nom
            tvCiutat.text = contacte.ciutat
            tvCorreu.text = contacte.email

            // Les files es reutilitzen: primer traiem el listener antic perquè
            // posar isChecked no dispari el callback d'un altre contacte.
            chkFavorit.setOnCheckedChangeListener(null)
            chkFavorit.isChecked = ContactesRepository.esFavorit(contacte.id)
            chkFavorit.setOnCheckedChangeListener { _, _ -> onFavoritClick(contacte) }

            itemView.setOnClickListener { onContacteClick(contacte) }
        }
    }
}
