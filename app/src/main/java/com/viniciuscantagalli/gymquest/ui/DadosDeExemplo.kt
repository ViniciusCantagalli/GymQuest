package com.viniciuscantagalli.gymquest.ui

import com.viniciuscantagalli.gymquest.model.Categoria
import com.viniciuscantagalli.gymquest.model.Conquista
import com.viniciuscantagalli.gymquest.model.DadosDoJogo
import com.viniciuscantagalli.gymquest.model.Dificuldade
import com.viniciuscantagalli.gymquest.model.Missao

/** Dados pequenos usados apenas nos @Preview do Android Studio. */
object DadosDeExemplo {
    val dados = DadosDoJogo(
        missoes = listOf(
            Missao(
                id = "frequentador",
                icone = "🏋️",
                titulo = "Frequentador",
                descricao = "Vá à academia 4 vezes nesta semana.",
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
                id = "dia_de_perna",
                icone = "🦵",
                titulo = "Dia de perna",
                descricao = "Faça 3 treinos de perna nesta semana.",
                categoria = Categoria.MUSCULACAO,
                dificuldade = Dificuldade.DIFICIL,
                meta = 3,
                unidade = "treinos",
                progresso = 3,
                recompensaXp = 200,
                prazo = "Termina domingo"
            )
        ),
        conquistas = listOf(
            Conquista("nivel_5", "⚡", "Guerreiro", "Alcance o nível 5.", "25/09/2026"),
            Conquista("nivel_6", "🚀", "Subindo de nível", "Alcance o nível 6.")
        )
    )
}
