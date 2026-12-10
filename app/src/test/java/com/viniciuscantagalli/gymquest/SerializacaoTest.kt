package com.viniciuscantagalli.gymquest

import com.viniciuscantagalli.gymquest.model.DadosDoJogo
import com.viniciuscantagalli.gymquest.model.Dificuldade
import com.viniciuscantagalli.gymquest.model.Missao
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

/** Testes da conversão entre JSON e objetos Kotlin (kotlinx.serialization). */
class SerializacaoTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun missaoSemDica_dicaFicaNull() {
        val texto = """
            {
              "id": "flexivel", "icone": "🧘", "titulo": "Flexível",
              "descricao": "Alongar", "categoria": "FLEXIBILIDADE", "dificuldade": "FACIL",
              "meta": 3, "unidade": "sessões", "recompensaXp": 60, "prazo": "Domingo"
            }
        """.trimIndent()

        val missao = json.decodeFromString<Missao>(texto)

        assertNull(missao.dica)
        assertEquals(0, missao.progresso) // valor padrão
        assertEquals(Dificuldade.FACIL, missao.dificuldade)
    }

    @Test
    fun salvarELerDeNovo_voltaOMesmoObjeto() {
        val original = json.decodeFromString<DadosDoJogo>(lerDadosIniciais())
        val avancada = original.missoes.first().avancar()!!
        val alterado = original.copy(missoes = listOf(avancada) + original.missoes.drop(1))

        val textoSalvo = json.encodeToString(alterado)
        val lido = json.decodeFromString<DadosDoJogo>(textoSalvo)

        assertEquals(alterado, lido)
    }

    @Test
    fun dadosIniciais_saoValidos() {
        val dados = json.decodeFromString<DadosDoJogo>(lerDadosIniciais())
        assertEquals(8, dados.missoes.size)
        assertEquals(12, dados.conquistas.size)
        assertEquals(5, dados.jogador().nivel)
    }

    @Test(expected = SerializationException::class)
    fun jsonQuebrado_lancaErro() {
        json.decodeFromString<DadosDoJogo>("{ isto não é json")
    }

    /** Lê o mesmo arquivo que o app usa (os testes rodam a partir da pasta app/). */
    private fun lerDadosIniciais(): String = File("src/main/assets/dados_iniciais.json").readText()
}
