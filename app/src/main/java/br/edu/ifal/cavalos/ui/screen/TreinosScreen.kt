package br.edu.ifal.cavalos.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ifal.cavalos.data.repository.TreinoRepository
import br.edu.ifal.cavalos.data.repository.OrigemTreinos
import br.edu.ifal.cavalos.domain.Treino
import br.edu.ifal.cavalos.ui.components.CardTreino
import br.edu.ifal.cavalos.ui.theme.CavalosTheme
import br.edu.ifal.cavalos.ui.viewmodel.EstadoTreinos
import br.edu.ifal.cavalos.ui.viewmodel.TreinosViewModel

@Composable
fun TreinosScreen(repositorio: TreinoRepository) {
    // O ViewModel recebe o Repository e não precisa conhecer Room ou Retrofit.
    val modelo: TreinosViewModel = viewModel(
        initializer = { TreinosViewModel(repositorio) }
    )
    // by permite ler o valor observado como uma variável comum; o Compose reage às mudanças.
    val estado by modelo.estado.collectAsStateWithLifecycle()
    when (val atual = estado) {
        EstadoTreinos.Carregando -> AvisoCentral { CircularProgressIndicator() }
        EstadoTreinos.Erro -> AvisoCentral {
            Text("Não foi possível carregar treinos da API nem do cache local.")
            Button(onClick = modelo::tentarNovamente) { Text("Tentar novamente") }
        }
        is EstadoTreinos.Sucesso -> ListaTreinos(
            treinos = atual.resultado.treinos,
            origem = atual.resultado.origem,
            aoAtualizar = modelo::tentarNovamente
        )
    }
}

@Composable
private fun ListaTreinos(
    treinos: List<Treino>,
    origem: OrigemTreinos,
    aoAtualizar: () -> Unit
) {
    // LazyColumn monta os itens conforme ficam visíveis, sem criar toda a lista de uma vez.
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Treinos do dia", style = MaterialTheme.typography.headlineMedium)
                Text(
                    when (origem) {
                        OrigemTreinos.FAKE_API -> "Fonte: Fake API (sincronizado com Room)"
                        OrigemTreinos.ROOM -> "Fonte: cache local do Room (offline)"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                // Permite buscar novamente a Fake API depois de uma edição dos dados remotos.
                Button(onClick = aoAtualizar) { Text("Atualizar treinos") }
            }
        }
        if (treinos.isEmpty()) {
            item { Text("Nenhum treino disponível.") }
        }
        // A chave identifica cada treino mesmo se a posição dele mudar.
        items(treinos, key = { it.id }) { treino ->
            CardTreino(treino)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TreinosPreview() {
    CavalosTheme {
        val treinosParaVisualizacao = listOf(
            Treino(1, "Passo guiado", 10, "Aquecimento"),
            Treino(2, "Círculos ao trote", 15, "Equilíbrio e ritmo"),
            Treino(3, "Passo livre", 5, "Volta à calma")
        )
        ListaTreinos(treinosParaVisualizacao, OrigemTreinos.FAKE_API, aoAtualizar = {})
    }
}
