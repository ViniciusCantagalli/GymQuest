package com.viniciuscantagalli.gymquest.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.viniciuscantagalli.gymquest.data.RepositorioGymQuest
import com.viniciuscantagalli.gymquest.model.DadosDoJogo
import com.viniciuscantagalli.gymquest.model.Missao
import com.viniciuscantagalli.gymquest.model.RegrasDoJogo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Guarda o estado de todas as telas e responde às ações do usuário.
 * Como o ViewModel sobrevive à rotação da tela, nada se perde ao girar o celular.
 */
class GymQuestViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = RepositorioGymQuest(application)

    private val _uiState = MutableStateFlow<GymQuestUiState>(GymQuestUiState.Carregando)
    val uiState: StateFlow<GymQuestUiState> = _uiState.asStateFlow()

    /** Janela de comemoração aberta no momento, ou null se não houver nenhuma. */
    private val _comemoracao = MutableStateFlow<Comemoracao?>(null)
    val comemoracao: StateFlow<Comemoracao?> = _comemoracao.asStateFlow()

    /** Fica true quando não foi possível salvar o progresso. */
    private val _erroAoSalvar = MutableStateFlow(false)
    val erroAoSalvar: StateFlow<Boolean> = _erroAoSalvar.asStateFlow()

    init {
        carregar()
    }

    fun carregar() {
        _uiState.value = GymQuestUiState.Carregando
        viewModelScope.launch {
            _uiState.value = try {
                GymQuestUiState.Sucesso(repositorio.carregar())
            } catch (e: IOException) {
                // Não foi possível ler o arquivo
                GymQuestUiState.Erro
            } catch (e: IllegalArgumentException) {
                // JSON inválido (SerializationException também é um IllegalArgumentException)
                GymQuestUiState.Erro
            }
        }
    }

    /** Apaga o progresso salvo e carrega de novo os dados iniciais. */
    fun restaurarDadosIniciais() {
        _uiState.value = GymQuestUiState.Carregando
        viewModelScope.launch {
            repositorio.apagarProgresso()
            carregar()
        }
    }

    fun avancar(idMissao: String) = atualizarMissao(idMissao) { it.avancar() }

    fun voltar(idMissao: String) = atualizarMissao(idMissao) { it.voltar() }

    fun fecharComemoracao() {
        _comemoracao.value = null
    }

    fun avisoDeErroMostrado() {
        _erroAoSalvar.value = false
    }

    /**
     * Aplica a mudança na missão, desbloqueia conquistas, abre a comemoração
     * (se a missão acabou de ser concluída) e salva tudo em segundo plano.
     */
    private fun atualizarMissao(idMissao: String, mudanca: (Missao) -> Missao?) {
        val estado = _uiState.value as? GymQuestUiState.Sucesso ?: return
        val missao = estado.dados.buscarMissao(idMissao) ?: return
        // avancar() e voltar() retornam null quando não há o que mudar
        val missaoAtualizada = mudanca(missao) ?: return

        val nivelAntes = estado.dados.jogador().nivel
        val comMissaoNova = estado.dados.copy(
            missoes = estado.dados.missoes.map { if (it.id == idMissao) missaoAtualizada else it }
        )

        val desbloqueadasAgora = RegrasDoJogo.conquistasParaDesbloquear(comMissaoNova)
        val idsDesbloqueados = desbloqueadasAgora.map { it.id }
        val hoje = LocalDate.now().format(FORMATO_DATA)
        val novosDados = comMissaoNova.copy(
            conquistas = comMissaoNova.conquistas.map {
                if (it.id in idsDesbloqueados) it.copy(dataDesbloqueio = hoje) else it
            }
        )
        _uiState.value = GymQuestUiState.Sucesso(novosDados)

        if (!missao.concluida && missaoAtualizada.concluida) {
            val jogador = novosDados.jogador()
            _comemoracao.value = Comemoracao(
                xpGanho = missaoAtualizada.recompensaXp,
                novoNivel = if (jogador.nivel > nivelAntes) jogador.nivel else null,
                tituloDoNivel = jogador.titulo,
                conquistas = desbloqueadasAgora
            )
        }

        salvar(novosDados)
    }

    private fun salvar(dados: DadosDoJogo) {
        viewModelScope.launch {
            try {
                repositorio.salvar(dados)
            } catch (e: IOException) {
                _erroAoSalvar.value = true
            }
        }
    }

    companion object {
        private val FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    }
}
