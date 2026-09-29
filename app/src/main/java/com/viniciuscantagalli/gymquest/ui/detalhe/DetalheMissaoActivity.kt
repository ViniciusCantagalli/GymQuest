package com.viniciuscantagalli.gymquest.ui.detalhe

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.viniciuscantagalli.gymquest.R
import com.viniciuscantagalli.gymquest.data.DadosMock
import com.viniciuscantagalli.gymquest.databinding.ActivityDetalheMissaoBinding
import com.viniciuscantagalli.gymquest.model.Conquista
import com.viniciuscantagalli.gymquest.model.Missao
import com.viniciuscantagalli.gymquest.ui.aplicarInsetsDoSistema
import com.viniciuscantagalli.gymquest.ui.ativarEdgeToEdge
import com.viniciuscantagalli.gymquest.ui.formatado
import com.viniciuscantagalli.gymquest.ui.mostrarBadgesDaMissao

/** Detalhe de uma missão, onde o jogador registra o progresso com os botões + e −. */
class DetalheMissaoActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_MISSAO_ID = "missao_id"
    }

    private lateinit var binding: ActivityDetalheMissaoBinding
    private lateinit var missao: Missao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ativarEdgeToEdge()
        binding = ActivityDetalheMissaoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.aplicarInsetsDoSistema()
        binding.toolbar.setNavigationOnClickListener { finish() }

        // O ID vem pela Intent e pode faltar (ou não existir), por isso é tratado como opcional
        val missaoEncontrada = intent.getStringExtra(EXTRA_MISSAO_ID)?.let { DadosMock.buscarMissao(it) }
        if (missaoEncontrada == null) {
            Toast.makeText(this, R.string.missao_nao_encontrada, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        missao = missaoEncontrada

        mostrarInformacoes()
        atualizarProgresso()

        binding.botaoAvancar.setOnClickListener {
            missao.avancar()?.let { salvar(it) }
        }
        binding.botaoVoltar.setOnClickListener {
            missao.voltar()?.let { salvar(it) }
        }
    }

    private fun salvar(missaoAtualizada: Missao) {
        val acabouDeConcluir = !missao.concluida && missaoAtualizada.concluida
        val nivelAntes = DadosMock.jogador().nivel

        missao = missaoAtualizada
        val novasConquistas = DadosMock.atualizarMissao(missaoAtualizada)
        atualizarProgresso()

        if (acabouDeConcluir) {
            mostrarComemoracao(nivelAntes, novasConquistas)
        }
    }

    /** Janela com o resumo do que o jogador ganhou: XP, novo nível e conquistas. */
    private fun mostrarComemoracao(nivelAntes: Int, novasConquistas: List<Conquista>) {
        val jogador = DadosMock.jogador()
        val linhas = mutableListOf(getString(R.string.comemoracao_xp, missao.recompensaXp))

        if (jogador.nivel > nivelAntes) {
            linhas += getString(R.string.comemoracao_nivel, jogador.nivel, jogador.titulo)
        }
        novasConquistas.forEach { conquista ->
            linhas += getString(R.string.comemoracao_conquista, conquista.icone, conquista.titulo)
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.missao_concluida_banner)
            .setMessage(linhas.joinToString("\n\n"))
            .setPositiveButton(R.string.comemoracao_ok, null)
            .show()
    }

    /** Informações que não mudam enquanto a tela está aberta. */
    private fun mostrarInformacoes() {
        binding.icone.text = missao.icone
        binding.titulo.text = missao.titulo
        binding.descricao.text = missao.descricao
        binding.recompensa.text = getString(R.string.xp_recompensa, missao.recompensaXp)
        binding.prazo.text = missao.prazo

        // A dica é opcional: se a missão não tiver dica, a seção fica escondida
        binding.secaoDica.isVisible = missao.dica != null
        binding.dica.text = missao.dica

        val passo = missao.passo.formatado()
        binding.botaoAvancar.contentDescription = getString(R.string.avancar_descricao, passo, missao.unidade)
        binding.botaoVoltar.contentDescription = getString(R.string.voltar_progresso_descricao, passo, missao.unidade)
    }

    /** Informações que mudam a cada toque nos botões + e −. */
    private fun atualizarProgresso() {
        binding.progressoTexto.text = getString(
            R.string.progresso_valor,
            missao.progresso.formatado(),
            missao.meta.formatado(),
            missao.unidade
        )
        binding.porcentagem.text = getString(R.string.porcentagem, missao.porcentagem)
        binding.barraProgresso.setProgressCompat(missao.porcentagem, true)
        binding.linhaBadges.mostrarBadgesDaMissao(missao)
        binding.bannerConcluida.isVisible = missao.concluida

        binding.botaoAvancar.isEnabled = !missao.concluida
        binding.botaoVoltar.isEnabled = missao.progresso > 0 && !missao.concluida
    }
}
