import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cafemob.R

class elimadapter (private val lista2: List<datos>) :
    RecyclerView.Adapter<elimadapter.ViewHolderCLass>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolderCLass {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.elim_holder, parent, false)
        return ViewHolderCLass(view)
    }

    override fun onBindViewHolder(holder: ViewHolderCLass, position: Int) {
        val item = lista2[position]
        holder.nombre.text = item.nombre
        holder.size.text = item.size
        holder.check.isChecked = item.marcado

        holder.check.setOnClickListener {
            item.marcado = holder.check.isChecked
        }
    }

    override fun getItemCount(): Int=lista2.size
    class ViewHolderCLass(view: View) : RecyclerView.ViewHolder(view) {
        val nombre = view.findViewById<TextView>(R.id.txtNombre2)
        val size = view.findViewById<TextView>(R.id.txtSize2)
        val check = view.findViewById<CheckBox>(R.id.checkEmil)
    }
}