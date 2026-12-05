import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cafemob.R
import com.example.cafemob.tarjeta
import kotlin.jvm.java

class pedidosadapter(private val lista: List<datos>):
    RecyclerView.Adapter<pedidosadapter.ViewHolderCLass>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolderCLass {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_holder, parent, false)
        return ViewHolderCLass(view)
    }
    override fun onBindViewHolder(holder: ViewHolderCLass, position: Int) {
        val item=lista[position]
        val context=holder.itemView.context
        holder.nombre.text=item.nombre
        holder.size.text=item.size
        holder.nombre.setOnClickListener {

            val tarjeta = Intent(context, tarjeta::class.java)
            tarjeta.putExtra("pos",position)
            context.startActivity(tarjeta)
        }
    }

    override fun getItemCount(): Int=lista.size
    class ViewHolderCLass(view: View) : RecyclerView.ViewHolder(view) {
            val nombre = view.findViewById<TextView>(R.id.txtNombre)
            val size = view.findViewById<TextView>(R.id.txtSize)
        }
}


