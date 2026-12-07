package br.edu.ifal.cavalos.data.repository

import br.edu.ifal.cavalos.api.WikipediaApi
import br.edu.ifal.cavalos.domain.Raca
import br.edu.ifal.cavalos.domain.SecaoArtigo
import br.edu.ifal.cavalos.domain.selecionarSecoes

/** Reúne o acesso remoto da enciclopédia e entrega dados prontos para o ViewModel. */
class RacaRepository(private val remoto: WikipediaApi) {
    // Encaminha a consulta do resumo à fonte remota.
    suspend fun consultarRaca(): Raca = remoto.consultarRaca()

    // Busca o artigo e seleciona as seções que a tela exibe.
    suspend fun consultarDetalhes(): List<SecaoArtigo> {
        val resposta = remoto.consultarArtigo()
        val texto = resposta.query.pages.firstOrNull()?.extract.orEmpty()
        return selecionarSecoes(texto)
    }
}
