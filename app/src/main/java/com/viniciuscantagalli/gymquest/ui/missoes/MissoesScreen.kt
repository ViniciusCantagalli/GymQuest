package com.viniciuscantagalli.gymquest.ui.missoes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.viniciuscantagalli.gymquest.model.DadosDoJogo
import com.viniciuscantagalli.gymquest.model.Missao
import com.viniciuscantagalli.gymquest.ui.BadgesDaMissao
import com.viniciuscantagalli.gymquest.ui.BarraDoTopo
import com.viniciuscantagalli.gymquest.ui.BarraXp
import com.viniciuscantagalli.gymquest.ui.CardGymQuest
import com.viniciuscantagalli.gymquest.ui.ConteudoPorEstado
import com.viniciuscantagalli.gymquest.ui.DadosDeExemplo
import com.viniciuscantagalli.gymquest.ui.GymQuestUiState
import com.viniciuscantagalli.gymquest.ui.IconeCircular
import com.viniciuscantagalli.gymquest.ui.MensagemVazia
import com.viniciuscantagalli.gymquest.ui.formatado
import com.viniciuscantagalli.gymquest.ui.theme.CorXp
import com.viniciuscantagalli.gymquest.ui.theme.GymQuestTheme
import com.viniciuscantagalli.gymquest.ui.theme.SuperficieVariante

/** Tela inicial: nível do jogador e lista de missões. */
@Composable
fun MissoesScreen(
    uiState: GymQuestUiState,
    onMissaoClicada: (String) -> Unit,
    onAbrirPerfil: () -> Unit,
    onTentarDeNovo: () -> Unit,
    onRestaurar: () -> Unit
) {
    Scaffold(
        topBar = {
            val descricaoPerfil = stringResource(R.string.abrir_perfil_descricao)
            BarraDoTopo(
                titulo = stringResource(R.string.missoes_titulo),
                acoes = {
                    TextButton(
                        onClick = onAbrirPerfil,
                        modifier = Modifier.semantics {
                            contentDescription = descricaoPerfil
                        }
                    ) {
                        Text(stringResource(R.string.abrir_perfil), fontSize = 16.sp)
                    }
                }
            )
        }
    ) { innerPadding ->
        ConteudoPorEstado(
            uiState = uiState,
            onTentarDeNovo = onTentarDeNovo,
            onRestaurar = onRestaurar,
            modifier = Modifier.padding(innerPadding)
        ) { sucesso ->
            ListaDeMissoes(sucesso.dados, onMissaoClicada, innerPadding)
        }
    }
}

@Composable
private fun ListaDeMissoes(
    dados: DadosDoJogo,
    onMissaoClicada: (String) -> Unit,
    innerPadding: PaddingValues
) {
    val missoes = dados.missoes

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = innerPadding.calculateTopPadding() + 8.dp,
            bottom = innerPadding.calculateBottomPadding() + 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CardGymQuest {
                BarraXp(dados.jogador())
            }
        }
        item {
            Text(
                stringResource(R.string.missoes_resumo, missoes.count { it.concluida }, missoes.size),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (missoes.isEmpty()) {
            item {
                MensagemVazia(stringResource(R.string.missoes_vazio))
            }
        }
        // key: ajuda o LazyColumn a saber qual item é qual quando a lista muda
        items(missoes, key = { it.id }) { missao ->
            CardMissao(missao, onClick = { onMissaoClicada(missao.id) })
        }
    }
}

@Composable
private fun CardMissao(missao: Missao, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconeCircular(missao.icone)
                Column(modifier = Modifier.weight(1f)) {
                    Text(missao.titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(
                        stringResource(R.string.xp_recompensa, missao.recompensaXp),
                        color = CorXp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            BadgesDaMissao(missao)
            LinearProgressIndicator(
                progress = { missao.porcentagem / 100f },
                trackColor = SuperficieVariante,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            )
            Text(
                stringResource(
                    R.string.progresso_valor,
                    missao.progresso.formatado(),
                    missao.meta.formatado(),
                    missao.unidade
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview
@Composable
private fun MissoesScreenPreview() {
    GymQuestTheme {
        MissoesScreen(
            uiState = GymQuestUiState.Sucesso(DadosDeExemplo.dados),
            onMissaoClicada = {},
            onAbrirPerfil = {},
            onTentarDeNovo = {},
            onRestaurar = {}
        )
    }
}

@Preview
@Composable
private fun MissoesScreenCarregandoPreview() {
    GymQuestTheme {
        MissoesScreen(GymQuestUiState.Carregando, {}, {}, {}, {})
    }
}
