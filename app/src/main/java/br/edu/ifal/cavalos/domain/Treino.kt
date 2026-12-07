package br.edu.ifal.cavalos.domain

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

// Cada objeto representa uma linha da tabela; id identifica o registro sem repetição.
// Esta anotação pede ao KSP que gere o adaptador usado pelo Moshi para ler o JSON.
@JsonClass(generateAdapter = true)
@Entity(tableName = "treinos_equestres")
data class Treino(
    @PrimaryKey val id: Int,
    val nome: String,
    val duracaoMinutos: Int,
    val foco: String
)
