package com.viniciuscantagalli.gymquest

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.viniciuscantagalli.gymquest.ui.GymQuestApp
import com.viniciuscantagalli.gymquest.ui.theme.GymQuestTheme

/** A única Activity do app. As telas são trocadas pelo Navigation 3 (veja ui/Navegacao.kt). */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Ícones claros nas barras do sistema, já que o tema do app é sempre escuro
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            GymQuestTheme {
                GymQuestApp()
            }
        }
    }
}
