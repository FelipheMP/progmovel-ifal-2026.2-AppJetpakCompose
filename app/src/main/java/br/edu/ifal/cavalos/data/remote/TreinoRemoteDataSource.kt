package br.edu.ifal.cavalos.data.remote

import br.edu.ifal.cavalos.domain.Treino
import retrofit2.http.GET

/** Declara o endpoint remoto; Retrofit gera a implementação da interface. */
interface TreinoRemoteDataSource {
    @GET("treinos")
    suspend fun listar(): List<Treino>
}
