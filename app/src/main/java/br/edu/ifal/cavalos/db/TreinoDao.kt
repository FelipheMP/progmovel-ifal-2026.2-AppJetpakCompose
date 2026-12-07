package br.edu.ifal.cavalos.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import br.edu.ifal.cavalos.domain.Treino

// DAO reúne as consultas SQL; Room gera a implementação desta interface.
@Dao
interface TreinoDao {
    @Query("SELECT * FROM treinos_equestres ORDER BY id")
    suspend fun listarTreinos(): List<Treino>

    // Apaga a cópia anterior para ela refletir exatamente a lista da API.
    @Query("DELETE FROM treinos_equestres")
    suspend fun apagarTodos()

    // Insere os treinos recebidos; @Upsert também atualiza se o id já existir.
    @Upsert
    suspend fun salvarTodos(treinos: List<Treino>)

    // A transação garante que apagar e inserir aconteçam como uma única operação.
    // Se a gravação falhar, o Room desfaz a exclusão e preserva a cópia anterior.
    @Transaction
    suspend fun substituirTodos(treinos: List<Treino>) {
        apagarTodos()
        salvarTodos(treinos)
    }
}
