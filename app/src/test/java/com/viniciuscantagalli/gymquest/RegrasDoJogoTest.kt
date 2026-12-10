package com.viniciuscantagalli.gymquest

import com.viniciuscantagalli.gymquest.model.Categoria
import com.viniciuscantagalli.gymquest.model.Conquista
import com.viniciuscantagalli.gymquest.model.DadosDoJogo
import com.viniciuscantagalli.gymquest.model.Dificuldade
import com.viniciuscantagalli.gymquest.model.Jogador
import com.viniciuscantagalli.gymquest.model.Missao
import com.viniciuscantagalli.gymquest.model.RegrasDoJogo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegrasDoJogoTest {

    private fun missao(meta: Int, progresso: Int = 0, passo: Int = 1, id: String = "teste") = Missao(
        id = id,
        icone = "🏋️",
        titulo = "Teste",
        descricao = "Missão de teste",
        categoria = Categoria.MUSCULACAO,
        dificuldade = Dificuldade.FACIL,
        meta = meta,
        unidade = "treinos",
        progresso = progresso,
        passo = passo,
        recompensaXp = 100,
        prazo = "Domingo"
    )

    @Test
    fun avancar_somaOPasso() {
        assertEquals(3, missao(meta = 4, progresso = 2).avancar()?.progresso)
    }

    @Test
    fun avancar_naoPassaDaMeta() {
        val avancada = missao(meta = 1000, progresso = 950, passo = 100).avancar()
        assertEquals(1000, avancada?.progresso)
        assertTrue(avancada!!.concluida)
    }

    @Test
    fun avancar_missaoConcluidaRetornaNull() {
        assertNull(missao(meta = 3, progresso = 3).avancar())
    }

    @Test
    fun voltar_semProgressoRetornaNull() {
        assertNull(missao(meta = 3, progresso = 0).voltar())
    }

    @Test
    fun porcentagem_calculadaCorretamente() {
        assertEquals(70, missao(meta = 10, progresso = 7).porcentagem)
    }

    @Test
    fun jogador_nivelEXpNoNivel() {
        val jogador = Jogador("Teste", "🧑", xpTotal = 2300, missoesConcluidas = 0, sequenciaSemanas = 0)
        assertEquals(5, jogador.nivel)
        assertEquals(300, jogador.xpNoNivel)
        assertEquals(200, jogador.xpParaProximoNivel)
        assertEquals("Guerreiro", jogador.titulo)
    }

    @Test
    fun concluirRumoAMeta_desbloqueiaMetaBatidaENivel6() {
        val conquistas = listOf(
            Conquista("peso", "⚖️", "Meta batida", "Conclua a missão Rumo à meta."),
            Conquista("nivel_6", "🚀", "Subindo de nível", "Alcance o nível 6."),
            Conquista("nivel_10", "👑", "Lenda da academia", "Alcance o nível 10.")
        )
        // Igual aos dados reais: 2.100 XP anteriores + 200 do Dia de perna (já concluída) = 2.300 XP (nível 5)
        val diaDePerna = missao(meta = 3, progresso = 3, id = "dia_de_perna").copy(recompensaXp = 200)
        val antes = DadosDoJogo(listOf(diaDePerna, missao(meta = 2, progresso = 1, id = "rumo_a_meta")), conquistas)
        assertTrue(RegrasDoJogo.conquistasParaDesbloquear(antes).isEmpty())

        // Concluir Rumo à meta soma +300 XP = 2.600 XP (nível 6)
        val rumoAMeta = antes.missoes[1].avancar()!!.copy(recompensaXp = 300)
        val depois = antes.copy(missoes = listOf(diaDePerna, rumoAMeta))
        val desbloqueadas = RegrasDoJogo.conquistasParaDesbloquear(depois).map { it.id }

        assertEquals(6, depois.jogador().nivel)
        assertEquals(listOf("peso", "nivel_6"), desbloqueadas)
    }

    @Test
    fun conquistaJaDesbloqueada_naoEhDesbloqueadaDeNovo() {
        val dados = DadosDoJogo(
            missoes = listOf(missao(meta = 1, progresso = 1, id = "maratonista")),
            conquistas = listOf(Conquista("maratonista", "🏃", "Corredor", "…", "01/12/2026"))
        )
        assertTrue(RegrasDoJogo.conquistasParaDesbloquear(dados).isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun missao_comProgressoMaiorQueMetaEhInvalida() {
        missao(meta = 3, progresso = 5)
    }
}
