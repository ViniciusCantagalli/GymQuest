package com.viniciuscantagalli.gymquest.ui.perfil

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.viniciuscantagalli.gymquest.R
import com.viniciuscantagalli.gymquest.data.DadosMock
import com.viniciuscantagalli.gymquest.databinding.ActivityPerfilBinding
import com.viniciuscantagalli.gymquest.databinding.ItemConquistaBinding
import com.viniciuscantagalli.gymquest.model.Conquista
import com.viniciuscantagalli.gymquest.ui.aplicarInsetsDoSistema
import com.viniciuscantagalli.gymquest.ui.ativarEdgeToEdge
import com.viniciuscantagalli.gymquest.ui.conquistas.ConquistasActivity
import com.viniciuscantagalli.gymquest.ui.formatado
import com.viniciuscantagalli.gymquest.ui.preencher
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Perfil do jogador: nível, estatísticas e últimas conquistas. */
class PerfilActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPerfilBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ativarEdgeToEdge()
        binding = ActivityPerfilBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.aplicarInsetsDoSistema()
        binding.toolbar.setNavigationOnClickListener { finish() }

        val jogador = DadosMock.jogador()
        binding.avatar.text = jogador.avatar
        binding.nome.text = jogador.nome
        binding.barraXp.preencher(jogador)
        binding.sequencia.text = getString(R.string.sequencia_valor, jogador.sequenciaSemanas)
        binding.missoesConcluidas.text = getString(R.string.missoes_concluidas_valor, jogador.missoesConcluidas)
        binding.xpTotal.text = getString(R.string.xp_total_valor, jogador.xpTotal.formatado())

        mostrarUltimasConquistas()

        binding.botaoVerConquistas.setOnClickListener {
            startActivity(Intent(this, ConquistasActivity::class.java))
        }
    }

    /** Infla o componente item_conquista.xml para as 3 conquistas mais recentes. */
    private fun mostrarUltimasConquistas() {
        val formato = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val ultimas = DadosMock.conquistas
            .filter { it.desbloqueada }
            .sortedByDescending { conquista: Conquista ->
                conquista.dataDesbloqueio?.let { LocalDate.parse(it, formato) }
            }
            .take(3)

        ultimas.forEach { conquista ->
            val item = ItemConquistaBinding.inflate(layoutInflater, binding.listaUltimasConquistas, false)
            item.preencher(conquista, expandida = false)
            // Tocar no card mostra/esconde a descrição
            item.root.setOnClickListener {
                item.descricao.isVisible = !item.descricao.isVisible
            }
            binding.listaUltimasConquistas.addView(item.root)
        }
    }
}
