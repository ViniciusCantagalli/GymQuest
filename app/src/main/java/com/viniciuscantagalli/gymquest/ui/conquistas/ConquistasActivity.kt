package com.viniciuscantagalli.gymquest.ui.conquistas

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.viniciuscantagalli.gymquest.R
import com.viniciuscantagalli.gymquest.databinding.ActivityConquistasBinding
import com.viniciuscantagalli.gymquest.ui.aplicarInsetsDoSistema
import com.viniciuscantagalli.gymquest.ui.ativarEdgeToEdge

/** Tela que hospeda o ConquistasFragment. */
class ConquistasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityConquistasBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ativarEdgeToEdge()
        binding = ActivityConquistasBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.aplicarInsetsDoSistema()
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Só adiciona o fragment na primeira criação. Ao girar a tela,
        // o próprio Android recria o fragment que já estava aqui.
        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                setReorderingAllowed(true)
                replace(R.id.fragment_container, ConquistasFragment())
            }
        }
    }
}
