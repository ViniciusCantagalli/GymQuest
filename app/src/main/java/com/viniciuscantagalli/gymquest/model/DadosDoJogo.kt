package com.viniciuscantagalli.gymquest.model

import kotlinx.serialization.Serializable

/**
 * Tudo o que o app guarda: as missões da semana e as conquistas.
 * É este objeto que vira JSON (e volta a ser objeto) com kotlinx.serialization.
 */
@Serializable
data class DadosDoJogo(
    val missoes: List<Missao>,
    val conquistas: List<Conquista>
) {
    /** Retorna a missão com esse ID, ou null se ela não existir. */
    fun buscarMissao(id: String): Missao? {
        return missoes.find { it.id == id }
    }

    /** O jogador é calculado a partir das missões: concluir uma missão soma o XP dela. */
    fun jogador(): Jogador = RegrasDoJogo.calcularJogador(missoes)
}
