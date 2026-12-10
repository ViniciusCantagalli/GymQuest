package com.viniciuscantagalli.gymquest.ui.detalhe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viniciuscantagalli.gymquest.R
import com.viniciuscantagalli.gymquest.model.Missao
import com.viniciuscantagalli.gymquest.ui.BadgesDaMissao
import com.viniciuscantagalli.gymquest.ui.BarraDoTopo
import com.viniciuscantagalli.gymquest.ui.CardGymQuest
import com.viniciuscantagalli.gymquest.ui.Comemoracao
import com.viniciuscantagalli.gymquest.ui.ConteudoPorEstado
import com.viniciuscantagalli.gymquest.ui.DadosDeExemplo
import com.viniciuscantagalli.gymquest.ui.GymQuestUiState
import com.viniciuscantagalli.gymquest.ui.IconeCircular
import com.viniciuscantagalli.gymquest.ui.MensagemVazia
import com.viniciuscantagalli.gymquest.ui.formatado
import com.viniciuscantagalli.gymquest.ui.theme.CorXp
import com.viniciuscantagalli.gymquest.ui.theme.NaPrimaria
import com.viniciuscantagalli.gymquest.ui.theme.Primaria
import com.viniciuscantagalli.gymquest.ui.theme.GymQuestTheme
import com.viniciuscantagalli.gymquest.ui.theme.SuperficieVariante

/** Detalhe de uma missão, onde o jogador registra o progresso com os botões + e −. */
@Composable
fun DetalheMissaoScreen(
    missaoId: String,
    uiState: GymQuestUiState,
    comemoracao: Comemoracao?,
    onAvancar: () -> Unit,
    onVoltarProgresso: () -> Unit,
    onFecharComemoracao: () -> Unit,
    onVoltar: () -> Unit,
    onTentarDeNovo: () -> Unit,
    onRestaurar: () -> Unit
) {
    Scaffold(
        topBar = { BarraDoTopo(stringResource(R.string.detalhe_titulo), onVoltar = onVoltar) }
    ) { innerPadding ->
        ConteudoPorEstado(
            uiState = uiState,
            onTentarDeNovo = onTentarDeNovo,
            onRestaurar = onRestaurar,
            modifier = Modifier.padding(innerPadding)
        ) { sucesso ->
            // O ID veio pela rota e pode não existir, por isso a busca retorna Missao?
            val missao = sucesso.dados.buscarMissao(missaoId)
            if (missao == null) {
                MensagemVazia(
                    stringResource(R.string.missao_nao_encontrada),
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
                ConteudoDaMissao(
                    missao = missao,
                    onAvancar = onAvancar,
                    onVoltarProgresso = onVoltarProgresso,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }

    // A comemoração é opcional: só aparece quando não é null
    if (comemoracao != null) {
        DialogoComemoracao(comemoracao, onFechar = onFecharComemoracao)
    }
}

@Composable
private fun ConteudoDaMissao(
    missao: Missao,
    onAvancar: () -> Unit,
    onVoltarProgresso: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconeCircular(missao.icone, tamanho = 72.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(missao.titulo, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                BadgesDaMissao(missao)
            }
        }

        if (missao.concluida) {
            Text(
                text = stringResource(R.string.missao_concluida_banner),
                color = NaPrimaria,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Primaria)
                    .padding(12.dp)
            )
        }

        CardGymQuest(titulo = stringResource(R.string.sobre_a_missao)) {
            Text(missao.descricao, fontSize = 16.sp)
        }

        CardProgresso(missao, onAvancar, onVoltarProgresso)

        CardGymQuest {
            LinhaTituloValor(
                stringResource(R.string.recompensa),
                stringResource(R.string.xp_recompensa, missao.recompensaXp)
            )
            LinhaTituloValor(stringResource(R.string.prazo), missao.prazo)
        }

        // A dica é opcional: se a missão não tiver dica, o card não aparece
        missao.dica?.let { dica ->
            CardGymQuest(titulo = "💡 " + stringResource(R.string.dica)) {
                Text(dica, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun CardProgresso(missao: Missao, onAvancar: () -> Unit, onVoltarProgresso: () -> Unit) {
    // Anima a barra quando o progresso muda
    val progressoAnimado by animateFloatAsState(missao.porcentagem / 100f, label = "progresso")
    val passo = missao.passo.formatado()
    val descricaoAvancar = stringResource(R.string.avancar_descricao, passo, missao.unidade)
    val descricaoVoltar = stringResource(R.string.voltar_progresso_descricao, passo, missao.unidade)

    CardGymQuest(titulo = stringResource(R.string.progresso)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(
                    R.string.progresso_valor,
                    missao.progresso.formatado(),
                    missao.meta.formatado(),
                    missao.unidade
                ),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                stringResource(R.string.porcentagem, missao.porcentagem),
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        LinearProgressIndicator(
            progress = { progressoAnimado },
            trackColor = SuperficieVariante,
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(50))
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onVoltarProgresso,
                enabled = missao.progresso > 0 && !missao.concluida,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .semantics { contentDescription = descricaoVoltar }
            ) {
                Text("−", fontSize = 24.sp)
            }
            Button(
                onClick = onAvancar,
                enabled = !missao.concluida,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .semantics { contentDescription = descricaoAvancar }
            ) {
                Text("+", fontSize = 24.sp)
            }
        }
    }
}

@Composable
private fun LinhaTituloValor(titulo: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(titulo, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 16.sp)
        Text(valor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

/** Janela com o resumo do que o jogador ganhou: XP, novo nível e conquistas. */
@Composable
private fun DialogoComemoracao(comemoracao: Comemoracao, onFechar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text(stringResource(R.string.missao_concluida_banner)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.comemoracao_xp, comemoracao.xpGanho), color = CorXp)
                comemoracao.novoNivel?.let { nivel ->
                    Text(stringResource(R.string.comemoracao_nivel, nivel, comemoracao.tituloDoNivel))
                }
                comemoracao.conquistas.forEach { conquista ->
                    Text(stringResource(R.string.comemoracao_conquista, conquista.icone, conquista.titulo))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onFechar) {
                Text(stringResource(R.string.comemoracao_ok))
            }
        }
    )
}

@Preview
@Composable
private fun DetalheMissaoScreenPreview() {
    GymQuestTheme {
        DetalheMissaoScreen(
            missaoId = "frequentador",
            uiState = GymQuestUiState.Sucesso(DadosDeExemplo.dados),
            comemoracao = null,
            onAvancar = {},
            onVoltarProgresso = {},
            onFecharComemoracao = {},
            onVoltar = {},
            onTentarDeNovo = {},
            onRestaurar = {}
        )
    }
}
