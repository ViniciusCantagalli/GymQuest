package com.viniciuscantagalli.gymquest

import com.viniciuscantagalli.gymquest.data.DadosMock
import com.viniciuscantagalli.gymquest.model.Categoria
import com.viniciuscantagalli.gymquest.model.Dificuldade
import com.viniciuscantagalli.gymquest.model.Jogador
import com.viniciuscantagalli.gymquest.model.Missao
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegrasDoJogoTest {

    private fun missao(meta: Int, progresso: Int = 0, passo: Int = 1) = Missao(
        id = "teste",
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
    fun concluirRumoAMeta_desbloqueiaMetaBatidaESobeDeNivel() {
        val nivelAntes = DadosMock.jogador().nivel
        var rumoAMeta = DadosMock.buscarMissao("rumo_a_meta")!!
        val desbloqueadas = mutableListOf<String>()

        while (!rumoAMeta.concluida) {
            rumoAMeta = rumoAMeta.avancar()!!
            desbloqueadas += DadosMock.atualizarMissao(rumoAMeta).map { it.id }
        }

        assertTrue("peso" in desbloqueadas)
        assertTrue("nivel_6" in desbloqueadas)
        assertEquals(nivelAntes + 1, DadosMock.jogador().nivel)
        // Uma conquista só é desbloqueada uma vez
        assertTrue(DadosMock.atualizarMissao(rumoAMeta).isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun missao_comProgressoMaiorQueMetaEhInvalida() {
        missao(meta = 3, progresso = 5)
    }
}
