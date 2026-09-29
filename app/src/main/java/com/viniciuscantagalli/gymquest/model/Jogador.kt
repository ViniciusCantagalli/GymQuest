package com.viniciuscantagalli.gymquest.model

data class Jogador(
    val nome: String,
    val avatar: String,
    val xpTotal: Int,
    val missoesConcluidas: Int,
    val sequenciaSemanas: Int
) {
    val nivel: Int
        get() = xpTotal / XP_POR_NIVEL + 1

    /** XP acumulado dentro do nível atual (vai de 0 até XP_POR_NIVEL). */
    val xpNoNivel: Int
        get() = xpTotal % XP_POR_NIVEL

    val xpParaProximoNivel: Int
        get() = XP_POR_NIVEL - xpNoNivel

    val titulo: String
        get() = when (nivel) {
            in 1..2 -> "Iniciante"
            in 3..4 -> "Aprendiz"
            in 5..7 -> "Guerreiro"
            in 8..11 -> "Campeão"
            else -> "Lenda"
        }

    companion object {
        const val XP_POR_NIVEL = 500
    }
}
