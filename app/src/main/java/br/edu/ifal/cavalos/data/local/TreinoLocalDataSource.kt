package br.edu.ifal.cavalos.data.local

import br.edu.ifal.cavalos.db.TreinoDao
import br.edu.ifal.cavalos.domain.Treino

/** Faz a ponte entre o repositório e o banco Room. */
class TreinoLocalDataSource(private val dao: TreinoDao) {
    suspend fun listar(): List<Treino> = dao.listarTreinos()

    // Substitui a coleção local pela fotografia mais recente recebida da API.
    suspend fun substituir(treinos: List<Treino>) = dao.substituirTodos(treinos)
}
