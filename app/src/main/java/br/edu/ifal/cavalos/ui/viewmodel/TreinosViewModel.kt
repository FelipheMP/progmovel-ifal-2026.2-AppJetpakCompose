package br.edu.ifal.cavalos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifal.cavalos.data.repository.ResultadoTreinos
import br.edu.ifal.cavalos.data.repository.TreinoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface EstadoTreinos {
    data object Carregando : EstadoTreinos
    data class Sucesso(val resultado: ResultadoTreinos) : EstadoTreinos
    data object Erro : EstadoTreinos
}

class TreinosViewModel(private val repositorio: TreinoRepository) : ViewModel() {
    private val _estado = MutableStateFlow<EstadoTreinos>(EstadoTreinos.Carregando)
    val estado = _estado.asStateFlow()

    // A consulta começa na criação do ViewModel, e não dentro da função de interface.
    init {
        carregar()
    }

    fun tentarNovamente() {
        carregar()
    }

    private fun carregar() {
        // O Repository escolhe a API ou o cache Room sem bloquear a interface.
        _estado.value = EstadoTreinos.Carregando
        viewModelScope.launch {
            try {
                val resultado = repositorio.listar()
                _estado.value = EstadoTreinos.Sucesso(resultado)
            } catch (erro: CancellationException) {
                throw erro
            } catch (_: Exception) {
                _estado.value = EstadoTreinos.Erro
            }
        }
    }
}
