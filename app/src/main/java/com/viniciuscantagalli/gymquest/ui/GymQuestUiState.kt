package com.viniciuscantagalli.gymquest.ui

import com.viniciuscantagalli.gymquest.model.Conquista
import com.viniciuscantagalli.gymquest.model.DadosDoJogo

/** Os possíveis estados da tela enquanto os dados são carregados. */
sealed interface GymQuestUiState {
    data object Carregando : GymQuestUiState
    data object Erro : GymQuestUiState
    data class Sucesso(val dados: DadosDoJogo) : GymQuestUiState
}

/** Resumo do que o jogador ganhou ao concluir uma missão (mostrado em uma janela). */
data class Comemoracao(
    val xpGanho: Int,
    /** Novo nível, ou null se o jogador não subiu de nível. */
    val novoNivel: Int?,
    val tituloDoNivel: String,
    val conquistas: List<Conquista>
)
