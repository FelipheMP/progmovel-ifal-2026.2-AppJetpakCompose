package br.edu.ifal.cavalos.data.repository

import android.util.Log
import br.edu.ifal.cavalos.data.local.TreinoLocalDataSource
import br.edu.ifal.cavalos.data.remote.TreinoRemoteDataSource
import br.edu.ifal.cavalos.domain.Treino
import kotlinx.coroutines.CancellationException

enum class OrigemTreinos {
    FAKE_API,
    ROOM
}

data class ResultadoTreinos(
    val treinos: List<Treino>,
    val origem: OrigemTreinos
)

/** Reúne a origem remota e o cache local e entrega os treinos ao restante do app. */
class TreinoRepository(
    private val local: TreinoLocalDataSource,
    private val remoto: TreinoRemoteDataSource
) {
    suspend fun listar(): ResultadoTreinos {
        val treinosRemotos = try {
            remoto.listar()
        } catch (erro: CancellationException) {
            throw erro
        } catch (erro: Exception) {
            // Registra a causa no Logcat para diferenciar falha de rede, HTTP ou JSON.
            Log.w("TreinoRepository", "Falha ao consultar a Fake API; tentando o Room.", erro)
            // Se a rede falhar, tenta entregar os dados que já foram salvos no Room.
            val salvos = local.listar()
            if (salvos.isNotEmpty()) return ResultadoTreinos(salvos, OrigemTreinos.ROOM)
            throw erro
        }

        // Uma resposta bem-sucedida substitui todo o cache, inclusive quando vem vazia.
        local.substituir(treinosRemotos)
        return ResultadoTreinos(treinosRemotos, OrigemTreinos.FAKE_API)
    }
}
