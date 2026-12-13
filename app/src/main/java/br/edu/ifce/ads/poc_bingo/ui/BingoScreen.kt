package br.edu.ifce.ads.poc_bingo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifce.ads.poc_bingo.infra.gateways.network.BingoApiClient
import br.edu.ifce.ads.poc_bingo.infra.gateways.network.BingoSseClient
import br.edu.ifce.ads.poc_bingo.ui.components.BingoHeader
import br.edu.ifce.ads.poc_bingo.ui.components.DrawInfoPanel
import br.edu.ifce.ads.poc_bingo.ui.components.GrinchReaction
import br.edu.ifce.ads.poc_bingo.ui.components.VictoryDialog
import br.edu.ifce.ads.poc_bingo.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import org.json.JSONObject

@Composable
fun BingoScreen(modifier: Modifier = Modifier) {

    var gameId by remember {
        mutableStateOf<String?>(null)
    }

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

    // Controle de novas partidas.
    var gameRound by remember {
        mutableStateOf(0)
    }

    // Controle da comemoração da quina.
    var showQuina by remember {
        mutableStateOf(false)
    }

    var quinaAchieved by remember {
        mutableStateOf(false)
    }

    // Controle da vitória final.
    var showVictory by remember {
        mutableStateOf(false)
    }

    // Verifica se alguma coluna vertical foi completada.
    val hasQuina = remember(numbers) {
        hasBingo(numbers)
    }

    // A vitória final exige a cartela inteira.
    val hasWon = remember(numbers) {
        hasBingo(numbers, fullCard = true)
    }

    // Comemora a primeira quina sem encerrar a partida.
    LaunchedEffect(hasQuina, hasWon) {
        if (hasQuina && !quinaAchieved) {
            quinaAchieved = true

            if (!hasWon) {
                showQuina = true
            }
        }
    }

    // Exibe a vitória quando a cartela estiver completa.
    LaunchedEffect(hasWon) {
        if (hasWon) {
            showQuina = false
            showVictory = true
        }
    }

    // Cria uma nova partida e reinicia os estados.
    LaunchedEffect(gameRound) {
        try {
            isCreatingGame = true
            errorMessage = null
            gameId = null
            numbers = emptySet()
            history.clear()
            lastNumber = null
            showVictory = false
            showQuina = false
            quinaAchieved = false
            requestDraw = null
            isDrawing = false

            connectionMessage = "Preparando partida..."

            gameId = BingoApiClient.createGame()

            connectionMessage =
                "Partida criada. Aguardando sorteios."

        } catch (exception: CancellationException) {
            throw exception

        } catch (exception: Exception) {
            errorMessage = exception.message
                ?: "Não foi possível iniciar a partida."

            connectionMessage =
                "Não foi possível conectar ao servidor."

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
                if (gameId == currentGameId) {
                    connectionMessage = exception.message
                        ?: "A conexão com o servidor foi interrompida."
                }
            }
            .collect { response ->

                // Ignora eventos de partidas anteriores.
                if (gameId != currentGameId) {
                    return@collect
                }

                try {
                    val event = JSONObject(response)

                    val drawnNumber = event.getInt("number")
                    val drawnNumbers = event.getJSONArray("numbers")

                    numbers = (0 until drawnNumbers.length())
                        .map { index ->
                            drawnNumbers.getInt(index)
                        }
                        .toSet()

                    lastNumber = drawnNumber

                    // Preserva a ordem dos sorteios.
                    if (drawnNumber !in history) {
                        history.add(drawnNumber)
                    }

                    connectionMessage = "Partida conectada"
                    errorMessage = null

                } catch (exception: Exception) {
                    errorMessage =
                        "Não foi possível interpretar o sorteio recebido."
                }
            }
    }

    // Janela de comemoração da quina.
    if (showQuina && !hasWon) {
        AlertDialog(
            onDismissRequest = {
                showQuina = false
            },
            containerColor = ForestGreen,

            title = {
                Text(
                    text = "★ QUINA! ★",
                    color = ChristmasGold,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },

            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "🎉",
                        fontSize = 56.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "VOCÊ BATEU UMA QUINA!",
                        color = GrinchGreen,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Uma coluna completa! O Grinch já está ficando preocupado...",
                        color = Cream,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Continue jogando para completar toda a cartela!",
                        color = ChristmasGold,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            },

            confirmButton = {
                Button(
                    onClick = {
                        showQuina = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GrinchGreen,
                        contentColor = DarkGreen
                    )
                ) {
                    Text(
                        text = "CONTINUAR JOGANDO",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    // Janela de comemoração da vitória final.
    if (showVictory) {
        VictoryDialog(
            onDismiss = {
                showVictory = false
            }
        )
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

        Spacer(modifier = Modifier.height(12.dp))

        GrinchReaction(
            lastNumber = lastNumber,
            isHit = lastNumber?.let {
                isNumberOnSheet(it)
            } ?: false
        )

        Spacer(modifier = Modifier.height(20.dp))

        SheetScreen(
            numbers = numbers
        )

        // Mantém a conquista da quina visível.
        if (quinaAchieved && !hasWon && !isCreatingGame) {

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "★ QUINA CONQUISTADA!",
                color = ChristmasGold,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Agora falta completar a cartela!",
                color = Cream,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (isCreatingGame) {

            CircularProgressIndicator()

            Spacer(modifier = Modifier.height(8.dp))

            Text("Criando partida...")

        } else if (hasWon) {

            // Vitória final por cartela cheia.
            Text(
                text = "🎉 BINGO! VOCÊ GANHOU!",
                color = GrinchGreen,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Você completou toda a cartela!",
                color = ChristmasGold,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Você conseguiu vencer o Grinch!",
                color = Cream,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    isCreatingGame = true
                    gameId = null
                    gameRound++
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = GrinchGreen,
                    contentColor = DarkGreen
                )
            ) {
                Text(
                    text = "Jogar novamente",
                    fontWeight = FontWeight.Bold
                )
            }

        } else {

            Button(
                onClick = {
                    val currentGameId = gameId ?: return@Button

                    // A quina não impede novos sorteios.
                    // Apenas a cartela cheia encerra a partida.
                    if (!isDrawing &&
                        numbers.size < 75 &&
                        !hasWon &&
                        !showQuina
                    ) {
                        isDrawing = true
                        errorMessage = null
                        requestDraw = currentGameId
                    }
                },

                enabled = gameId != null &&
                        !isDrawing &&
                        numbers.size < 75 &&
                        !hasWon &&
                        !showQuina,

                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {

                if (isDrawing) {

                    CircularProgressIndicator(
                        modifier = Modifier.height(18.dp),
                        strokeWidth = 2.dp
                    )

                    Text("  Sorteando...")

                } else {
                    Text("Sortear número")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = when {
                hasWon && !isCreatingGame ->
                    "Partida finalizada com vitória!"

                quinaAchieved && !isCreatingGame ->
                    "Quina conquistada. Continue jogando!"

                else -> connectionMessage
            },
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

    // Executa a solicitação de sorteio.
    LaunchedEffect(requestDraw) {
        val currentGameId = requestDraw ?: return@LaunchedEffect

        try {
            BingoApiClient.drawNumber(currentGameId)

        } catch (exception: CancellationException) {
            throw exception

        } catch (exception: Exception) {
            if (gameId == currentGameId) {
                errorMessage = exception.message
                    ?: "Não foi possível solicitar o sorteio."
            }

        } finally {
            if (gameId == currentGameId) {
                isDrawing = false
                requestDraw = null
            }
        }
    }
}