package com.viniciuscantagalli.gymquest.ui

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.viniciuscantagalli.gymquest.R
import com.viniciuscantagalli.gymquest.ui.conquistas.ConquistasScreen
import com.viniciuscantagalli.gymquest.ui.detalhe.DetalheMissaoScreen
import com.viniciuscantagalli.gymquest.ui.missoes.MissoesScreen
import com.viniciuscantagalli.gymquest.ui.perfil.PerfilScreen
import kotlinx.serialization.Serializable

// Rotas do app. Cada tela é uma rota; a do detalhe leva o ID da missão como argumento.
// @Serializable deixa o Navigation 3 salvar a pilha de telas (back stack) ao girar a tela.
@Serializable
data object RotaMissoes : NavKey

@Serializable
data class RotaDetalhe(val missaoId: String) : NavKey

@Serializable
data object RotaPerfil : NavKey

@Serializable
data object RotaConquistas : NavKey

/** Ponto de entrada da interface: liga as rotas às telas e todas as telas ao ViewModel. */
@Composable
fun GymQuestApp(viewModel: GymQuestViewModel = viewModel()) {
    // Pilha de telas: começa só com a tela de missões
    val backStack = rememberNavBackStack(RotaMissoes)

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val comemoracao by viewModel.comemoracao.collectAsStateWithLifecycle()
    val erroAoSalvar by viewModel.erroAoSalvar.collectAsStateWithLifecycle()

    // Avisa o usuário se o progresso não pôde ser salvo
    val context = LocalContext.current
    LaunchedEffect(erroAoSalvar) {
        if (erroAoSalvar) {
            Toast.makeText(context, R.string.erro_ao_salvar, Toast.LENGTH_LONG).show()
            viewModel.avisoDeErroMostrado()
        }
    }

    val voltar: () -> Unit = { backStack.removeLastOrNull() }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<RotaMissoes> {
                MissoesScreen(
                    uiState = uiState,
                    onMissaoClicada = { id -> backStack.add(RotaDetalhe(id)) },
                    onAbrirPerfil = { backStack.add(RotaPerfil) },
                    onTentarDeNovo = viewModel::carregar,
                    onRestaurar = viewModel::restaurarDadosIniciais
                )
            }
            entry<RotaDetalhe> { rota ->
                DetalheMissaoScreen(
                    missaoId = rota.missaoId,
                    uiState = uiState,
                    comemoracao = comemoracao,
                    onAvancar = { viewModel.avancar(rota.missaoId) },
                    onVoltarProgresso = { viewModel.voltar(rota.missaoId) },
                    onFecharComemoracao = viewModel::fecharComemoracao,
                    onVoltar = voltar,
                    onTentarDeNovo = viewModel::carregar,
                    onRestaurar = viewModel::restaurarDadosIniciais
                )
            }
            entry<RotaPerfil> {
                PerfilScreen(
                    uiState = uiState,
                    onVerConquistas = { backStack.add(RotaConquistas) },
                    onRestaurar = viewModel::restaurarDadosIniciais,
                    onVoltar = voltar,
                    onTentarDeNovo = viewModel::carregar
                )
            }
            entry<RotaConquistas> {
                ConquistasScreen(
                    uiState = uiState,
                    onVoltar = voltar,
                    onTentarDeNovo = viewModel::carregar,
                    onRestaurar = viewModel::restaurarDadosIniciais
                )
            }
        }
    )
}
