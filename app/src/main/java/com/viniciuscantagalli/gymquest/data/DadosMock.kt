package com.viniciuscantagalli.gymquest.data

import com.viniciuscantagalli.gymquest.model.Categoria
import com.viniciuscantagalli.gymquest.model.Conquista
import com.viniciuscantagalli.gymquest.model.Dificuldade
import com.viniciuscantagalli.gymquest.model.Jogador
import com.viniciuscantagalli.gymquest.model.Missao
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Dados simulados do app. Nesta etapa não há banco de dados nem API:
 * tudo fica em memória e volta ao estado inicial quando o app é fechado.
 */
object DadosMock {

    /** XP e missões conquistados em semanas anteriores (antes das missões atuais). */
    private const val XP_ANTERIOR = 2100
    private const val MISSOES_ANTERIORES = 11

    var missoes: List<Missao> = listOf(
        Missao(
            id = "frequentador",
            icone = "🏋️",
            titulo = "Frequentador",
            descricao = "Vá à academia 4 vezes nesta semana. Constância vale mais que intensidade!",
            categoria = Categoria.MUSCULACAO,
            dificuldade = Dificuldade.MEDIA,
            meta = 4,
            unidade = "treinos",
            progresso = 2,
            recompensaXp = 100,
            prazo = "Termina domingo",
            dica = "Deixe a mochila da academia pronta na noite anterior."
        ),
        Missao(
            id = "maratonista",
            icone = "🏃",
            titulo = "Maratonista",
            descricao = "Corra 10 km ao longo da semana, em quantas corridas quiser.",
            categoria = Categoria.CARDIO,
            dificuldade = Dificuldade.MEDIA,
            meta = 10,
            unidade = "km",
            progresso = 7,
            recompensaXp = 150,
            prazo = "Termina domingo",
            dica = "Comece com corridas curtas de 2 km e aumente aos poucos."
        ),
        Missao(
            id = "dia_de_perna",
            icone = "🦵",
            titulo = "Dia de perna",
            descricao = "Faça 3 treinos de perna nesta semana. Nada de pular o dia de perna!",
            categoria = Categoria.MUSCULACAO,
            dificuldade = Dificuldade.DIFICIL,
            meta = 3,
            unidade = "treinos",
            progresso = 3,
            recompensaXp = 200,
            prazo = "Termina domingo"
        ),
        Missao(
            id = "rumo_a_meta",
            icone = "⚖️",
            titulo = "Rumo à meta",
            descricao = "Perca 4 kg neste mês combinando treino e alimentação equilibrada. Registre a cada 500 g perdidos.",
            categoria = Categoria.SAUDE,
            dificuldade = Dificuldade.DIFICIL,
            meta = 4000,
            unidade = "g",
            progresso = 1500,
            passo = 500,
            recompensaXp = 300,
            prazo = "Termina no fim do mês",
            dica = "Perder de 0,5 a 1 kg por semana é considerado um ritmo saudável."
        ),
        Missao(
            id = "hidratado",
            icone = "💧",
            titulo = "Hidratado",
            descricao = "Beba pelo menos 2 litros de água em 5 dias da semana.",
            categoria = Categoria.SAUDE,
            dificuldade = Dificuldade.FACIL,
            meta = 5,
            unidade = "dias",
            progresso = 0,
            recompensaXp = 50,
            prazo = "Termina domingo",
            dica = "Tenha sempre uma garrafa de água por perto."
        ),
        Missao(
            id = "flexivel",
            icone = "🧘",
            titulo = "Flexível",
            descricao = "Faça 3 sessões de alongamento de pelo menos 10 minutos.",
            categoria = Categoria.FLEXIBILIDADE,
            dificuldade = Dificuldade.FACIL,
            meta = 3,
            unidade = "sessões",
            progresso = 1,
            recompensaXp = 60,
            prazo = "Termina domingo"
        ),
        Missao(
            id = "passo_a_passo",
            icone = "🚶",
            titulo = "Passo a passo",
            descricao = "Acumule 50.000 passos durante a semana.",
            categoria = Categoria.CARDIO,
            dificuldade = Dificuldade.MEDIA,
            meta = 50000,
            unidade = "passos",
            progresso = 32000,
            passo = 1000,
            recompensaXp = 120,
            prazo = "Termina domingo",
            dica = "Prefira as escadas ao elevador."
        ),
        Missao(
            id = "recuperacao",
            icone = "😴",
            titulo = "Recuperação",
            descricao = "Durma pelo menos 8 horas em 4 noites da semana. O músculo cresce no descanso!",
            categoria = Categoria.SAUDE,
            dificuldade = Dificuldade.FACIL,
            meta = 4,
            unidade = "noites",
            progresso = 0,
            recompensaXp = 50,
            prazo = "Termina domingo"
        )
    )
        private set

    var conquistas: List<Conquista> = listOf(
        Conquista("primeira_missao", "🥇", "Primeiro passo", "Conclua sua primeira missão.", "02/09/2026"),
        Conquista("sequencia_3", "🔥", "Em chamas", "Conclua missões por 3 semanas seguidas.", "21/09/2026"),
        Conquista("nivel_5", "⚡", "Guerreiro", "Alcance o nível 5.", "25/09/2026"),
        Conquista("perna", "🦵", "Pernas de aço", "Conclua a missão Dia de perna.", "26/09/2026"),
        Conquista("madrugador", "🌅", "Madrugador", "Registre um treino antes das 7h.", "15/09/2026"),
        Conquista("nivel_6", "🚀", "Subindo de nível", "Alcance o nível 6."),
        Conquista("maratonista", "🏃", "Corredor de elite", "Conclua a missão Maratonista."),
        Conquista("hidratado", "💧", "Hidratação em dia", "Conclua a missão Hidratado."),
        Conquista("peso", "⚖️", "Meta batida", "Conclua a missão Rumo à meta."),
        Conquista("semana_perfeita", "🌟", "Semana perfeita", "Conclua todas as missões da semana."),
        Conquista("sequencia_10", "🏆", "Imparável", "Conclua missões por 10 semanas seguidas."),
        Conquista("nivel_10", "👑", "Lenda da academia", "Alcance o nível 10.")
    )
        private set

    /**
     * Regras para desbloquear conquistas durante o uso do app.
     * Conquistas sem regra aqui (ex.: sequências de semanas) não mudam nesta etapa.
     */
    private val regrasDeDesbloqueio: Map<String, () -> Boolean> = mapOf(
        "nivel_6" to { jogador().nivel >= 6 },
        "maratonista" to { buscarMissao("maratonista")?.concluida == true },
        "hidratado" to { buscarMissao("hidratado")?.concluida == true },
        "peso" to { buscarMissao("rumo_a_meta")?.concluida == true },
        "semana_perfeita" to { missoes.all { it.concluida } },
        "nivel_10" to { jogador().nivel >= 10 }
    )

    fun buscarMissao(id: String): Missao? {
        return missoes.find { it.id == id }
    }

    /**
     * Salva a nova versão da missão e verifica se alguma conquista foi desbloqueada.
     * Retorna as conquistas desbloqueadas agora (ou uma lista vazia).
     */
    fun atualizarMissao(missaoAtualizada: Missao): List<Conquista> {
        missoes = missoes.map { if (it.id == missaoAtualizada.id) missaoAtualizada else it }
        return verificarConquistas()
    }

    private fun verificarConquistas(): List<Conquista> {
        val hoje = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        val desbloqueadasAgora = conquistas.filter { conquista ->
            !conquista.desbloqueada && regrasDeDesbloqueio[conquista.id]?.invoke() == true
        }
        if (desbloqueadasAgora.isNotEmpty()) {
            val ids = desbloqueadasAgora.map { it.id }
            conquistas = conquistas.map {
                if (it.id in ids) it.copy(dataDesbloqueio = hoje) else it
            }
        }
        return desbloqueadasAgora
    }

    /** O jogador é calculado a partir das missões: concluir uma missão soma o XP dela. */
    fun jogador(): Jogador {
        val concluidas = missoes.filter { it.concluida }
        return Jogador(
            nome = "Vinicius",
            avatar = "🧑",
            xpTotal = XP_ANTERIOR + concluidas.sumOf { it.recompensaXp },
            missoesConcluidas = MISSOES_ANTERIORES + concluidas.size,
            sequenciaSemanas = 3
        )
    }
}
