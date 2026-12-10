package com.viniciuscantagalli.gymquest.model

/** Regras de XP e de desbloqueio de conquistas (antes ficavam no DadosMock da Etapa 1). */
object RegrasDoJogo {

    /** XP e missões conquistados em semanas anteriores (antes das missões atuais). */
    private const val XP_ANTERIOR = 2100
    private const val MISSOES_ANTERIORES = 11

    fun calcularJogador(missoes: List<Missao>): Jogador {
        val concluidas = missoes.filter { it.concluida }
        return Jogador(
            nome = "Vinicius",
            avatar = "🧑",
            xpTotal = XP_ANTERIOR + concluidas.sumOf { it.recompensaXp },
            missoesConcluidas = MISSOES_ANTERIORES + concluidas.size,
            sequenciaSemanas = 3
        )
    }

    /**
     * Retorna as conquistas que ainda estão bloqueadas mas já cumpriram a regra.
     * Conquistas sem regra aqui (ex.: sequências de semanas) não mudam pelo app.
     */
    fun conquistasParaDesbloquear(dados: DadosDoJogo): List<Conquista> {
        val nivel = dados.jogador().nivel

        fun concluiu(idMissao: String): Boolean = dados.buscarMissao(idMissao)?.concluida == true

        return dados.conquistas.filter { conquista ->
            val regraCumprida = when (conquista.id) {
                "nivel_6" -> nivel >= 6
                "maratonista" -> concluiu("maratonista")
                "hidratado" -> concluiu("hidratado")
                "peso" -> concluiu("rumo_a_meta")
                "semana_perfeita" -> dados.missoes.all { it.concluida }
                "nivel_10" -> nivel >= 10
                else -> false
            }
            !conquista.desbloqueada && regraCumprida
        }
    }
}
