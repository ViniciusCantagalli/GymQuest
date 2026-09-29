package com.viniciuscantagalli.gymquest.ui.missoes

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.viniciuscantagalli.gymquest.R
import com.viniciuscantagalli.gymquest.databinding.ItemMissaoBinding
import com.viniciuscantagalli.gymquest.model.Missao
import com.viniciuscantagalli.gymquest.ui.formatado
import com.viniciuscantagalli.gymquest.ui.mostrarBadgesDaMissao

class MissoesAdapter(
    private val onMissaoClicada: (Missao) -> Unit
) : RecyclerView.Adapter<MissoesAdapter.ViewHolder>() {

    private var missoes: List<Missao> = emptyList()

    class ViewHolder(val binding: ItemMissaoBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun atualizar(novasMissoes: List<Missao>) {
        missoes = novasMissoes
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMissaoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val missao = missoes[position]
        val binding = holder.binding
        val contexto = binding.root.context

        binding.icone.text = missao.icone
        binding.titulo.text = missao.titulo
        binding.recompensa.text = contexto.getString(R.string.xp_recompensa, missao.recompensaXp)
        binding.linhaBadges.mostrarBadgesDaMissao(missao)
        binding.barraProgresso.progress = missao.porcentagem
        binding.progressoTexto.text = contexto.getString(
            R.string.progresso_valor,
            missao.progresso.formatado(),
            missao.meta.formatado(),
            missao.unidade
        )

        binding.root.setOnClickListener { onMissaoClicada(missao) }
    }

    override fun getItemCount(): Int = missoes.size
}
