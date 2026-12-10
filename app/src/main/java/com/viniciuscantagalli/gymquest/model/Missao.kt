package com.viniciuscantagalli.gymquest.model

import kotlinx.serialization.Serializable

@Serializable
enum class Categoria(val rotulo: String) {
    MUSCULACAO("Musculação"),
    CARDIO("Cardio"),
    FLEXIBILIDADE("Flexibilidade"),
    SAUDE("Saúde")
}

/** A cor de cada dificuldade fica na interface (ui/Componentes.kt). */
@Serializable
enum class Dificuldade(val rotulo: String) {
    FACIL("Fácil"),
    MEDIA("Média"),
    DIFICIL("Difícil")
}

/**
 * Uma missão do jogador. É imutável: avançar ou voltar o progresso
 * gera uma nova cópia (via copy) em vez de alterar o objeto atual.
 *
 * @Serializable permite converter a missão de/para JSON com kotlinx.serialization.
 */
@Serializable
data class Missao(
    val id: String,
    val icone: String,
    val titulo: String,
    val descricao: String,
    val categoria: Categoria,
    val dificuldade: Dificuldade,
    val meta: Int,
    val unidade: String,
    val progresso: Int = 0,
    /** Quanto cada toque no botão + ou − altera o progresso. */
    val passo: Int = 1,
    val recompensaXp: Int,
    val prazo: String,
    /** Nem toda missão tem dica, por isso o valor é opcional. */
    val dica: String? = null
) {
    init {
        require(meta > 0) { "meta deve ser maior que zero" }
        require(passo > 0) { "passo deve ser maior que zero" }
        require(progresso in 0..meta) { "progresso deve estar entre 0 e meta" }
    }

    val concluida: Boolean
        get() = progresso >= meta

    val porcentagem: Int
        get() = progresso * 100 / meta

    /** Retorna a missão com o progresso avançado, ou null se já estiver concluída. */
    fun avancar(): Missao? {
        return if (!concluida) {
            copy(progresso = minOf(progresso + passo, meta))
        } else {
            null
        }
    }

    /** Retorna a missão com o progresso reduzido, ou null se não houver o que voltar. */
    fun voltar(): Missao? {
        return if (progresso > 0 && !concluida) {
            copy(progresso = maxOf(progresso - passo, 0))
        } else {
            null
        }
    }
}
