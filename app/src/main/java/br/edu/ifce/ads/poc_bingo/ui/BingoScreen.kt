package br.edu.ifce.ads.poc_bingo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.ifce.ads.poc_bingo.infra.gateways.network.BingoApiClient
import br.edu.ifce.ads.poc_bingo.infra.gateways.network.BingoSseClient
import br.edu.ifce.ads.poc_bingo.ui.components.BingoHeader
import br.edu.ifce.ads.poc_bingo.ui.components.DrawInfoPanel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import org.json.JSONObject

@Composable
fun BingoScreen(modifier: Modifier = Modifier) {

    var gameId by remember { mutableStateOf<String?>(null) }

    var numbers by remember {
        mutableStateOf<Set<Int>>(emptySet())
    }

    val history = remember {
        mutableStateListOf<Int>()
    }

    var lastNumber by remember {
        mutableStateOf<Int?>(null)
    }

    var isCreatingGame by remember {
        mutableStateOf(true)
    }

    var isDrawing by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var requestDraw by remember {
        mutableStateOf<String?>(null)
    }

    var connectionMessage by remember {
        mutableStateOf("Preparando partida...")
    }

    // Cria uma nova partida quando a tela é aberta.
    LaunchedEffect(Unit) {
        try {
            isCreatingGame = true
            errorMessage = null

            gameId = BingoApiClient.createGame()
            connectionMessage = "Partida criada. Aguardando sorteios."
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            errorMessage = exception.message
                ?: "Não foi possível iniciar a partida."
            connectionMessage = "Não foi possível conectar ao servidor."
        } finally {
            isCreatingGame = false
        }
    }

    // Conecta ao SSE da partida criada.
    LaunchedEffect(gameId) {
        val currentGameId = gameId ?: return@LaunchedEffect

        BingoSseClient
            .observer(BingoApiClient.eventsUrl(currentGameId))
            .catch { exception ->
                connectionMessage = exception.message
                    ?: "A conexão com o servidor foi interrompida."
            }
            .collect { response ->
                try {
                    val event = JSONObject(response)

                    val drawnNumber = event.getInt("number")
                    val drawnNumbers = event.getJSONArray("numbers")

                    numbers = (0 until drawnNumbers.length())
                        .map { index -> drawnNumbers.getInt(index) }
                        .toSet()

                    lastNumber = drawnNumber

                    // O histórico preserva a ordem dos eventos recebidos.
                    if (drawnNumber !in history) {
                        history.add(drawnNumber)
                    }

                    connectionMessage = "Partida conectada"
                    errorMessage = null

                } catch (exception: Exception) {
                    errorMessage = "Não foi possível interpretar o sorteio recebido."
                }
            }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        BingoHeader()

        Spacer(modifier = Modifier.height(20.dp))

        DrawInfoPanel(
            lastNumber = lastNumber,
            totalDrawn = numbers.size,
            history = history.toList()
        )

        Spacer(modifier = Modifier.height(20.dp))

        SheetScreen(
            numbers = numbers
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (isCreatingGame) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(8.dp))
            Text("Criando partida...")
        } else {
            Button(
                onClick = {
                    val currentGameId = gameId ?: return@Button

                    // A chamada é iniciada em uma coroutine vinculada à tela.
                    // O estado impede solicitações simultâneas pelo botão.
                    if (!isDrawing && numbers.size < 75) {
                        isDrawing = true
                        errorMessage = null

                        // A coroutine é iniciada pelo efeito abaixo.
                        requestDraw = currentGameId
                    }
                },
                enabled = gameId != null && !isDrawing && numbers.size < 75,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                if (isDrawing) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(18.dp),
                        strokeWidth = 2.dp
                    )
                    Text(
                        text = "  Sorteando..."
                    )
                } else {
                    Text("Sortear número")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = connectionMessage,
            style = MaterialTheme.typography.bodySmall
        )

        errorMessage?.let { message ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

    // Executa a solicitação de sorteio fora do callback de composição.
    LaunchedEffect(requestDraw) {
        val currentGameId = requestDraw ?: return@LaunchedEffect

        try {
            BingoApiClient.drawNumber(currentGameId)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            errorMessage = exception.message
                ?: "Não foi possível solicitar o sorteio."
        } finally {
            isDrawing = false
            requestDraw = null
        }
    }
}