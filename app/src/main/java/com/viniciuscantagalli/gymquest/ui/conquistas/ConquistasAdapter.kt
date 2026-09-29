package com.viniciuscantagalli.gymquest.ui.conquistas

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.viniciuscantagalli.gymquest.databinding.ItemConquistaBinding
import com.viniciuscantagalli.gymquest.model.Conquista
import com.viniciuscantagalli.gymquest.ui.preencher

class ConquistasAdapter : RecyclerView.Adapter<ConquistasAdapter.ViewHolder>() {

    private var conquistas: List<Conquista> = emptyList()

    /** IDs das conquistas com a descrição aberta (o usuário tocou no card). */
    private val expandidas = mutableSetOf<String>()

    class ViewHolder(val binding: ItemConquistaBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun atualizar(novasConquistas: List<Conquista>) {
        conquistas = novasConquistas
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemConquistaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val conquista = conquistas[position]
        holder.binding.preencher(conquista, expandida = conquista.id in expandidas)

        holder.binding.root.setOnClickListener {
            if (!expandidas.remove(conquista.id)) {
                expandidas.add(conquista.id)
            }
            notifyItemChanged(holder.bindingAdapterPosition)
        }
    }

    override fun getItemCount(): Int = conquistas.size
}
