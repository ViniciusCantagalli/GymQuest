package com.viniciuscantagalli.gymquest.model

import kotlinx.serialization.Serializable

@Serializable
data class Conquista(
    val id: String,
    val icone: String,
    val titulo: String,
    val descricao: String,
    /** Data em que foi desbloqueada, ou null se ainda estiver bloqueada. */
    val dataDesbloqueio: String? = null
) {
    val desbloqueada: Boolean
        get() = dataDesbloqueio != null
}
