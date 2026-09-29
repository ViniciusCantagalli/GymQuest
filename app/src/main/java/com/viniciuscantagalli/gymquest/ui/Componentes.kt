package com.viniciuscantagalli.gymquest.ui

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.viniciuscantagalli.gymquest.R
import com.viniciuscantagalli.gymquest.databinding.ComponenteBadgeBinding
import com.viniciuscantagalli.gymquest.databinding.ComponenteBarraXpBinding
import com.viniciuscantagalli.gymquest.databinding.ItemConquistaBinding
import com.viniciuscantagalli.gymquest.model.Conquista
import com.viniciuscantagalli.gymquest.model.Jogador
import com.viniciuscantagalli.gymquest.model.Missao
import java.text.NumberFormat
import java.util.Locale

/** Formata números no padrão brasileiro (ex.: 50000 -> "50.000"). */
fun Int.formatado(): String = NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR")).format(this)

/**
 * Desenha o app por trás das barras do sistema, com ícones claros (hora, bateria),
 * já que o tema do app é sempre escuro.
 */
fun ComponentActivity.ativarEdgeToEdge() {
    enableEdgeToEdge(
        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
    )
}

/** Evita que o conteúdo fique atrás da barra de status e da barra de navegação. */
fun View.aplicarInsetsDoSistema() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        view.setPadding(barras.left, barras.top, barras.right, barras.bottom)
        insets
    }
}

/** Infla o componente de badge (componente_badge.xml) e adiciona na linha. */
fun LinearLayout.adicionarBadge(
    texto: String,
    @ColorRes corFundo: Int = R.color.superficie_variante,
    @ColorRes corTexto: Int = R.color.texto_principal
) {
    val badge = ComponenteBadgeBinding.inflate(LayoutInflater.from(context), this, false)
    badge.badgeTexto.text = texto
    badge.badgeTexto.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, corFundo))
    badge.badgeTexto.setTextColor(ContextCompat.getColor(context, corTexto))
    addView(badge.root)
}

/** Mostra os badges de dificuldade (colorido) e categoria de uma missão. */
fun LinearLayout.mostrarBadgesDaMissao(missao: Missao) {
    removeAllViews()
    adicionarBadge(missao.dificuldade.rotulo, missao.dificuldade.cor, R.color.texto_badge_colorido)
    adicionarBadge(missao.categoria.rotulo)
    if (missao.concluida) {
        adicionarBadge("✅ " + context.getString(R.string.concluida))
    }
}

/** Preenche o componente de nível e barra de XP (componente_barra_xp.xml). */
fun ComponenteBarraXpBinding.preencher(jogador: Jogador) {
    val contexto = root.context
    nivel.text = contexto.getString(R.string.nivel_titulo, jogador.nivel, jogador.titulo)
    xpTexto.text = contexto.getString(
        R.string.xp_progresso,
        jogador.xpNoNivel.formatado(),
        Jogador.XP_POR_NIVEL.formatado()
    )
    barraXp.max = Jogador.XP_POR_NIVEL
    barraXp.progress = jogador.xpNoNivel
    xpProximoNivel.text = contexto.getString(
        R.string.xp_para_proximo_nivel,
        jogador.xpParaProximoNivel,
        jogador.nivel + 1
    )
}

/** Preenche o card de conquista (item_conquista.xml). */
fun ItemConquistaBinding.preencher(conquista: Conquista, expandida: Boolean) {
    val contexto = root.context
    icone.text = conquista.icone
    titulo.text = conquista.titulo
    descricao.text = conquista.descricao
    descricao.isVisible = expandida

    // dataDesbloqueio é opcional: se for null, a conquista ainda está bloqueada
    status.text = conquista.dataDesbloqueio
        ?.let { contexto.getString(R.string.desbloqueada_em, it) }
        ?: contexto.getString(R.string.bloqueada)

    root.alpha = if (conquista.desbloqueada) 1f else 0.7f
}
