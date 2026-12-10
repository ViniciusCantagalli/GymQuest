package com.viniciuscantagalli.gymquest.ui.perfil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viniciuscantagalli.gymquest.R
import com.viniciuscantagalli.gymquest.model.DadosDoJogo
import com.viniciuscantagalli.gymquest.ui.BarraDoTopo
import com.viniciuscantagalli.gymquest.ui.BarraXp
import com.viniciuscantagalli.gymquest.ui.CardConquista
import com.viniciuscantagalli.gymquest.ui.CardGymQuest
import com.viniciuscantagalli.gymquest.ui.ConteudoPorEstado
import com.viniciuscantagalli.gymquest.ui.DadosDeExemplo
import com.viniciuscantagalli.gymquest.ui.GymQuestUiState
import com.viniciuscantagalli.gymquest.ui.IconeCircular
import com.viniciuscantagalli.gymquest.ui.MensagemVazia
import com.viniciuscantagalli.gymquest.ui.formatado
import com.viniciuscantagalli.gymquest.ui.theme.GymQuestTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Perfil do jogador: nível, estatísticas e últimas conquistas. */
@Composable
fun PerfilScreen(
    uiState: GymQuestUiState,
    onVerConquistas: () -> Unit,
    onRestaurar: () -> Unit,
    onVoltar: () -> Unit,
    onTentarDeNovo: () -> Unit
) {
    Scaffold(
        topBar = { BarraDoTopo(stringResource(R.string.perfil_titulo), onVoltar = onVoltar) }
    ) { innerPadding ->
        ConteudoPorEstado(
            uiState = uiState,
            onTentarDeNovo = onTentarDeNovo,
            onRestaurar = onRestaurar,
            modifier = Modifier.padding(innerPadding)
        ) { sucesso ->
            ConteudoDoPerfil(
                dados = sucesso.dados,
                onVerConquistas = onVerConquistas,
                onRestaurar = onRestaurar,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun ConteudoDoPerfil(
    dados: DadosDoJogo,
    onVerConquistas: () -> Unit,
    onRestaurar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val jogador = dados.jogador()
    // rememberSaveable: a janela de confirmação continua aberta se a tela girar
    var confirmandoRestauracao by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconeCircular(jogador.avatar, tamanho = 96.dp)
        Text(jogador.nome, fontSize = 26.sp, fontWeight = FontWeight.Bold)

        CardGymQuest {
            BarraXp(jogador)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Estatistica(
                titulo = stringResource(R.string.sequencia),
                valor = stringResource(R.string.sequencia_valor, jogador.sequenciaSemanas),
                modifier = Modifier.weight(1f)
            )
            Estatistica(
                titulo = stringResource(R.string.missoes_concluidas),
                valor = stringResource(R.string.missoes_concluidas_valor, jogador.missoesConcluidas),
                modifier = Modifier.weight(1f)
            )
            Estatistica(
                titulo = stringResource(R.string.xp_total),
                valor = stringResource(R.string.xp_total_valor, jogador.xpTotal.formatado()),
                modifier = Modifier.weight(1f)
            )
        }

        CardGymQuest(titulo = stringResource(R.string.ultimas_conquistas)) {
            val ultimas = ultimasConquistas(dados)
            if (ultimas.isEmpty()) {
                MensagemVazia(stringResource(R.string.conquistas_vazio))
            }
            ultimas.forEach { conquista ->
                CardConquista(conquista)
            }
        }

        Button(
            onClick = onVerConquistas,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(stringResource(R.string.ver_todas_conquistas), fontSize = 16.sp)
        }

        TextButton(onClick = { confirmandoRestauracao = true }) {
            Text(stringResource(R.string.restaurar_dados))
        }
    }

    if (confirmandoRestauracao) {
        AlertDialog(
            onDismissRequest = { confirmandoRestauracao = false },
            title = { Text(stringResource(R.string.restaurar_dados)) },
            text = { Text(stringResource(R.string.restaurar_dados_mensagem)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmandoRestauracao = false
                    onRestaurar()
                }) {
                    Text(stringResource(R.string.restaurar))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmandoRestauracao = false }) {
                    Text(stringResource(R.string.cancelar))
                }
            }
        )
    }
}

@Composable
private fun Estatistica(titulo: String, valor: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(valor, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(titulo, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** As 3 conquistas desbloqueadas mais recentes. */
private fun ultimasConquistas(dados: DadosDoJogo) = dados.conquistas
    .filter { it.desbloqueada }
    .sortedByDescending { conquista ->
        conquista.dataDesbloqueio?.let { LocalDate.parse(it, DateTimeFormatter.ofPattern("dd/MM/yyyy")) }
    }
    .take(3)

@Preview
@Composable
private fun PerfilScreenPreview() {
    GymQuestTheme {
        PerfilScreen(
            uiState = GymQuestUiState.Sucesso(DadosDeExemplo.dados),
            onVerConquistas = {},
            onRestaurar = {},
            onVoltar = {},
            onTentarDeNovo = {}
        )
    }
}
