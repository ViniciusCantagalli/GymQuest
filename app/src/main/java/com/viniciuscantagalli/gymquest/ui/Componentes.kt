package com.viniciuscantagalli.gymquest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viniciuscantagalli.gymquest.R
import com.viniciuscantagalli.gymquest.model.Conquista
import com.viniciuscantagalli.gymquest.model.Dificuldade
import com.viniciuscantagalli.gymquest.model.Jogador
import com.viniciuscantagalli.gymquest.model.Missao
import com.viniciuscantagalli.gymquest.ui.theme.CorXp
import com.viniciuscantagalli.gymquest.ui.theme.DificuldadeDificil
import com.viniciuscantagalli.gymquest.ui.theme.DificuldadeFacil
import com.viniciuscantagalli.gymquest.ui.theme.DificuldadeMedia
import com.viniciuscantagalli.gymquest.ui.theme.GymQuestTheme
import com.viniciuscantagalli.gymquest.ui.theme.SuperficieVariante
import com.viniciuscantagalli.gymquest.ui.theme.TextoBadgeColorido
import com.viniciuscantagalli.gymquest.ui.theme.TextoPrincipal
import java.text.NumberFormat
import java.util.Locale

/** Formata números no padrão brasileiro (ex.: 50000 -> "50.000"). */
fun Int.formatado(): String = NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR")).format(this)

/** Cor do badge de cada dificuldade. */
fun Dificuldade.cor(): Color = when (this) {
    Dificuldade.FACIL -> DificuldadeFacil
    Dificuldade.MEDIA -> DificuldadeMedia
    Dificuldade.DIFICIL -> DificuldadeDificil
}

/** Barra do topo. Se onVoltar for null (tela inicial), a seta de voltar não aparece. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraDoTopo(
    titulo: String,
    onVoltar: (() -> Unit)? = null,
    acoes: @Composable () -> Unit = {}
) {
    TopAppBar(
        title = { Text(titulo, fontWeight = FontWeight.Bold) },
        navigationIcon = {
            if (onVoltar != null) {
                IconButton(onClick = onVoltar) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.voltar)
                    )
                }
            }
        },
        actions = { acoes() }
    )
}

/** Card padrão do app, com título opcional (igual ao estilo GymQuest.Card da Etapa 1). */
@Composable
fun CardGymQuest(
    modifier: Modifier = Modifier,
    titulo: String? = null,
    conteudo: @Composable ColumnScope.() -> Unit
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (titulo != null) {
                Text(titulo, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            conteudo()
        }
    }
}

/** Emoji dentro de um círculo (ícone das missões, conquistas e avatar). */
@Composable
fun IconeCircular(emoji: String, tamanho: Dp = 48.dp) {
    Box(
        modifier = Modifier
            .size(tamanho)
            .clip(CircleShape)
            .background(SuperficieVariante),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = (tamanho.value / 2).sp)
    }
}

/** Etiqueta pequena e arredondada (dificuldade, categoria, concluída). */
@Composable
fun Badge(texto: String, corFundo: Color = SuperficieVariante, corTexto: Color = TextoPrincipal) {
    Text(
        text = texto,
        color = corTexto,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(corFundo)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

/** Badges de dificuldade (colorido), categoria e "concluída". */
@Composable
fun BadgesDaMissao(missao: Missao) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Badge(missao.dificuldade.rotulo, missao.dificuldade.cor(), TextoBadgeColorido)
        Badge(missao.categoria.rotulo)
        if (missao.concluida) {
            Badge("✅ " + stringResource(R.string.concluida))
        }
    }
}

/** Nível do jogador e barra de XP. */
@Composable
fun BarraXp(jogador: Jogador) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.nivel_titulo, jogador.nivel, jogador.titulo),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                stringResource(
                    R.string.xp_progresso,
                    jogador.xpNoNivel.formatado(),
                    Jogador.XP_POR_NIVEL.formatado()
                ),
                color = CorXp,
                fontWeight = FontWeight.Bold
            )
        }
        LinearProgressIndicator(
            progress = { jogador.xpNoNivel.toFloat() / Jogador.XP_POR_NIVEL },
            color = CorXp,
            trackColor = SuperficieVariante,
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50))
        )
        Text(
            stringResource(R.string.xp_para_proximo_nivel, jogador.xpParaProximoNivel, jogador.nivel + 1),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Card de conquista. Tocar no card mostra/esconde a descrição. */
@Composable
fun CardConquista(conquista: Conquista) {
    // rememberSaveable: o card continua aberto mesmo se a tela girar
    var expandida by rememberSaveable(conquista.id) { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (conquista.desbloqueada) 1f else 0.7f)
            .clickable { expandida = !expandida }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconeCircular(conquista.icone)
            Column(modifier = Modifier.weight(1f)) {
                Text(conquista.titulo, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                // dataDesbloqueio é opcional: se for null, a conquista ainda está bloqueada
                Text(
                    text = conquista.dataDesbloqueio
                        ?.let { stringResource(R.string.desbloqueada_em, it) }
                        ?: stringResource(R.string.bloqueada),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (expandida) {
                    Text(conquista.descricao, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}

/** Feedback do estado "carregando". */
@Composable
fun TelaCarregando(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.carregando))
    }
}

/** Feedback do estado "erro", com opções para tentar de novo. */
@Composable
fun TelaErro(
    onTentarDeNovo: () -> Unit,
    onRestaurar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("😵", fontSize = 48.sp)
        Text(stringResource(R.string.erro_titulo), fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(
            stringResource(R.string.erro_mensagem),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = onTentarDeNovo) {
            Text(stringResource(R.string.tentar_de_novo))
        }
        OutlinedButton(onClick = onRestaurar) {
            Text(stringResource(R.string.restaurar_dados))
        }
    }
}

/** Feedback de "lista vazia". */
@Composable
fun MensagemVazia(texto: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("📭", fontSize = 40.sp)
        Text(texto, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * Mostra o conteúdo certo para cada estado: carregando, erro ou sucesso.
 * Usado por todas as telas, para não repetir o mesmo "when" em cada uma.
 */
@Composable
fun ConteudoPorEstado(
    uiState: GymQuestUiState,
    onTentarDeNovo: () -> Unit,
    onRestaurar: () -> Unit,
    modifier: Modifier = Modifier,
    sucesso: @Composable (GymQuestUiState.Sucesso) -> Unit
) {
    when (uiState) {
        GymQuestUiState.Carregando -> TelaCarregando(modifier)
        GymQuestUiState.Erro -> TelaErro(onTentarDeNovo, onRestaurar, modifier)
        is GymQuestUiState.Sucesso -> sucesso(uiState)
    }
}

@Preview
@Composable
private fun ComponentesPreview() {
    GymQuestTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CardGymQuest(titulo = "Nível") {
                BarraXp(DadosDeExemplo.dados.jogador())
            }
            BadgesDaMissao(DadosDeExemplo.dados.missoes.first())
            CardConquista(DadosDeExemplo.dados.conquistas.first())
        }
    }
}
