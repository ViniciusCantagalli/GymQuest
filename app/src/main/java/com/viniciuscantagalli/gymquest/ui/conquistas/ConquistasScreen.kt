package com.viniciuscantagalli.gymquest.ui.conquistas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.annotation.StringRes
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.viniciuscantagalli.gymquest.R
import com.viniciuscantagalli.gymquest.model.Conquista
import com.viniciuscantagalli.gymquest.ui.BarraDoTopo
import com.viniciuscantagalli.gymquest.ui.CardConquista
import com.viniciuscantagalli.gymquest.ui.ConteudoPorEstado
import com.viniciuscantagalli.gymquest.ui.DadosDeExemplo
import com.viniciuscantagalli.gymquest.ui.GymQuestUiState
import com.viniciuscantagalli.gymquest.ui.MensagemVazia
import com.viniciuscantagalli.gymquest.ui.theme.GymQuestTheme
import com.viniciuscantagalli.gymquest.ui.theme.NaPrimaria
import com.viniciuscantagalli.gymquest.ui.theme.Primaria

private enum class Filtro { TODAS, DESBLOQUEADAS, BLOQUEADAS }

/** Lista de todas as conquistas, com filtro por desbloqueadas/bloqueadas. */
@Composable
fun ConquistasScreen(
    uiState: GymQuestUiState,
    onVoltar: () -> Unit,
    onTentarDeNovo: () -> Unit,
    onRestaurar: () -> Unit
) {
    Scaffold(
        topBar = { BarraDoTopo(stringResource(R.string.conquistas_titulo), onVoltar = onVoltar) }
    ) { innerPadding ->
        ConteudoPorEstado(
            uiState = uiState,
            onTentarDeNovo = onTentarDeNovo,
            onRestaurar = onRestaurar,
            modifier = Modifier.padding(innerPadding)
        ) { sucesso ->
            ListaDeConquistas(sucesso.dados.conquistas, innerPadding)
        }
    }
}

@Composable
private fun ListaDeConquistas(conquistas: List<Conquista>, innerPadding: PaddingValues) {
    // rememberSaveable: o filtro escolhido continua o mesmo ao girar a tela
    var filtro by rememberSaveable { mutableStateOf(Filtro.TODAS) }

    val filtradas = conquistas.filter {
        when (filtro) {
            Filtro.TODAS -> true
            Filtro.DESBLOQUEADAS -> it.desbloqueada
            Filtro.BLOQUEADAS -> !it.desbloqueada
        }
    }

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
            Text(
                stringResource(R.string.conquistas_resumo, conquistas.count { it.desbloqueada }, conquistas.size),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChipDeFiltro(R.string.filtro_todas, filtro == Filtro.TODAS) { filtro = Filtro.TODAS }
                ChipDeFiltro(R.string.filtro_desbloqueadas, filtro == Filtro.DESBLOQUEADAS) {
                    filtro = Filtro.DESBLOQUEADAS
                }
                ChipDeFiltro(R.string.filtro_bloqueadas, filtro == Filtro.BLOQUEADAS) {
                    filtro = Filtro.BLOQUEADAS
                }
            }
        }
        if (filtradas.isEmpty()) {
            item {
                MensagemVazia(stringResource(R.string.conquistas_vazio))
            }
        }
        items(filtradas, key = { it.id }) { conquista ->
            CardConquista(conquista)
        }
    }
}

@Composable
private fun ChipDeFiltro(@StringRes texto: Int, selecionado: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selecionado,
        onClick = onClick,
        label = { Text(stringResource(texto)) },
        // Selecionado fica verde, com a cor principal do app
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Primaria,
            selectedLabelColor = NaPrimaria
        )
    )
}

@Preview
@Composable
private fun ConquistasScreenPreview() {
    GymQuestTheme {
        ConquistasScreen(
            uiState = GymQuestUiState.Sucesso(DadosDeExemplo.dados),
            onVoltar = {},
            onTentarDeNovo = {},
            onRestaurar = {}
        )
    }
}
