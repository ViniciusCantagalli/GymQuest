package com.viniciuscantagalli.gymquest.ui.missoes

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.viniciuscantagalli.gymquest.R
import com.viniciuscantagalli.gymquest.data.DadosMock
import com.viniciuscantagalli.gymquest.databinding.ActivityMissoesBinding
import com.viniciuscantagalli.gymquest.model.Missao
import com.viniciuscantagalli.gymquest.ui.aplicarInsetsDoSistema
import com.viniciuscantagalli.gymquest.ui.ativarEdgeToEdge
import com.viniciuscantagalli.gymquest.ui.detalhe.DetalheMissaoActivity
import com.viniciuscantagalli.gymquest.ui.perfil.PerfilActivity
import com.viniciuscantagalli.gymquest.ui.preencher

/** Tela inicial: nível do jogador e lista de missões. */
class MissoesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMissoesBinding
    private val adapter = MissoesAdapter(onMissaoClicada = ::abrirDetalhe)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ativarEdgeToEdge()
        binding = ActivityMissoesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.aplicarInsetsDoSistema()

        binding.listaMissoes.layoutManager = LinearLayoutManager(this)
        binding.listaMissoes.adapter = adapter

        binding.botaoPerfil.setOnClickListener {
            startActivity(Intent(this, PerfilActivity::class.java))
        }
    }

    // onResume roda também ao voltar da tela de detalhe,
    // então a lista e o XP aparecem sempre atualizados.
    override fun onResume() {
        super.onResume()
        atualizarTela()
    }

    private fun atualizarTela() {
        val missoes = DadosMock.missoes
        binding.barraXp.preencher(DadosMock.jogador())
        binding.resumo.text = getString(
            R.string.missoes_resumo,
            missoes.count { it.concluida },
            missoes.size
        )
        adapter.atualizar(missoes)
    }

    private fun abrirDetalhe(missao: Missao) {
        val intent = Intent(this, DetalheMissaoActivity::class.java)
        intent.putExtra(DetalheMissaoActivity.EXTRA_MISSAO_ID, missao.id)
        startActivity(intent)
    }
}
