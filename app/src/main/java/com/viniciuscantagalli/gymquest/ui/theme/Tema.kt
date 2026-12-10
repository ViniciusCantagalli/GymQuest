package com.viniciuscantagalli.gymquest.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Mesmas cores da Etapa 1 (antes ficavam em colors.xml)
val Fundo = Color(0xFF0F0F14)
val Superficie = Color(0xFF1B1B24)
val SuperficieVariante = Color(0xFF2A2A36)
val TextoPrincipal = Color(0xFFF4F4F7)
val TextoSecundario = Color(0xFFB4B4C2)

/** Cor principal (verde "energia") e cor do XP (dourado). */
val Primaria = Color(0xFF4ADE80)
val NaPrimaria = Color(0xFF0B1A10)
val CorXp = Color(0xFFFACC15)

/** Cores dos badges de dificuldade (texto escuro por cima, bom contraste). */
val DificuldadeFacil = Color(0xFF4ADE80)
val DificuldadeMedia = Color(0xFFFACC15)
val DificuldadeDificil = Color(0xFFF87171)
val TextoBadgeColorido = Color(0xFF111111)

/** Tema escuro com cara de jogo. */
private val CoresEscuras = darkColorScheme(
    primary = Primaria,
    onPrimary = NaPrimaria,
    secondary = CorXp,
    background = Fundo,
    onBackground = TextoPrincipal,
    surface = Fundo,
    onSurface = TextoPrincipal,
    surfaceVariant = SuperficieVariante,
    onSurfaceVariant = TextoSecundario,
    surfaceContainer = Superficie,
    surfaceContainerHighest = Superficie
)

@Composable
fun GymQuestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CoresEscuras,
        content = content
    )
}
