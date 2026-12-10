package com.viniciuscantagalli.gymquest.data

import android.content.Context
import com.viniciuscantagalli.gymquest.model.DadosDoJogo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Lê e salva os dados do jogo em arquivos JSON, usando kotlinx.serialization.
 *
 * - Na primeira vez, os dados vêm de assets/dados_iniciais.json.
 * - Depois de cada mudança, o progresso é salvo em progresso.json (na memória interna do app),
 *   então nada se perde ao fechar o app.
 *
 * Ler e gravar arquivos é lento, por isso as funções são "suspend" e rodam em Dispatchers.IO
 * (fora da thread principal, para não travar a tela).
 */
class RepositorioGymQuest(private val context: Context) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    private val arquivoDeProgresso = File(context.filesDir, "progresso.json")

    // Garante que só uma leitura/gravação acontece por vez no arquivo
    private val trava = Mutex()

    suspend fun carregar(): DadosDoJogo = withContext(Dispatchers.IO) {
        // Pequena espera só para dar tempo de ver a tela de "carregando"
        delay(800)
        trava.withLock {
            val texto = if (arquivoDeProgresso.exists()) {
                arquivoDeProgresso.readText()
            } else {
                context.assets.open(ARQUIVO_INICIAL).bufferedReader().use { it.readText() }
            }
            // Desserialização: texto JSON -> objeto Kotlin
            json.decodeFromString<DadosDoJogo>(texto)
        }
    }

    suspend fun salvar(dados: DadosDoJogo) = withContext(Dispatchers.IO) {
        trava.withLock {
            // Serialização: objeto Kotlin -> texto JSON
            arquivoDeProgresso.writeText(json.encodeToString(dados))
        }
    }

    /** Apaga o progresso salvo; na próxima leitura os dados iniciais voltam. */
    suspend fun apagarProgresso() = withContext(Dispatchers.IO) {
        trava.withLock {
            arquivoDeProgresso.delete()
        }
    }

    companion object {
        const val ARQUIVO_INICIAL = "dados_iniciais.json"
    }
}
