package com.viniciuscantagalli.gymquest.ui.conquistas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.viniciuscantagalli.gymquest.R
import com.viniciuscantagalli.gymquest.data.DadosMock
import com.viniciuscantagalli.gymquest.databinding.FragmentConquistasBinding

/** Lista de todas as conquistas, com filtro por desbloqueadas/bloqueadas. */
class ConquistasFragment : Fragment() {

    private enum class Filtro { TODAS, DESBLOQUEADAS, BLOQUEADAS }

    companion object {
        private const val ESTADO_FILTRO = "filtro"
    }

    // O binding só existe enquanto a View do fragment existe (entre onCreateView e onDestroyView)
    private var _binding: FragmentConquistasBinding? = null
    private val binding get() = _binding!!

    private val adapter = ConquistasAdapter()
    private var filtro = Filtro.TODAS

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConquistasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Recupera o filtro escolhido antes de girar a tela (se houver)
        filtro = savedInstanceState?.getString(ESTADO_FILTRO)?.let { Filtro.valueOf(it) } ?: Filtro.TODAS

        binding.listaConquistas.layoutManager = LinearLayoutManager(requireContext())
        binding.listaConquistas.adapter = adapter

        val conquistas = DadosMock.conquistas
        binding.resumo.text = getString(
            R.string.conquistas_resumo,
            conquistas.count { it.desbloqueada },
            conquistas.size
        )

        binding.filtros.check(
            when (filtro) {
                Filtro.TODAS -> R.id.filtro_todas
                Filtro.DESBLOQUEADAS -> R.id.filtro_desbloqueadas
                Filtro.BLOQUEADAS -> R.id.filtro_bloqueadas
            }
        )
        binding.filtros.setOnCheckedStateChangeListener { _, idsMarcados ->
            filtro = when (idsMarcados.firstOrNull()) {
                R.id.filtro_desbloqueadas -> Filtro.DESBLOQUEADAS
                R.id.filtro_bloqueadas -> Filtro.BLOQUEADAS
                else -> Filtro.TODAS
            }
            aplicarFiltro()
        }

        aplicarFiltro()
    }

    private fun aplicarFiltro() {
        val filtradas = DadosMock.conquistas.filter {
            when (filtro) {
                Filtro.TODAS -> true
                Filtro.DESBLOQUEADAS -> it.desbloqueada
                Filtro.BLOQUEADAS -> !it.desbloqueada
            }
        }
        adapter.atualizar(filtradas)
        binding.vazio.isVisible = filtradas.isEmpty()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(ESTADO_FILTRO, filtro.name)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Libera a referência à View para evitar vazamento de memória
        _binding = null
    }
}
