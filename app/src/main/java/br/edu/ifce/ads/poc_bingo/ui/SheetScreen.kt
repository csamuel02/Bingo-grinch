package br.edu.ifce.ads.poc_bingo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

private const val RESP = """
{
    "B": [7, 8, 10, 13, 14],
    "G": [47, 52, 53, 54, 57],
    "I": [16, 21, 26, 27, 28],
    "N": [36, 43, 0, 44, 45],
    "O": [61, 65, 68, 69, 74]
}
"""

// Verifica se o número sorteado pertence à cartela.
fun isNumberOnSheet(number: Int): Boolean {
    val json = JSONObject(RESP)
    val letters = listOf("B", "I", "N", "G", "O")

    return letters.any { letter ->
        val column = json.getJSONArray(letter)

        (0 until column.length()).any { index ->
            val value = column.getInt(index)
            value != 0 && value == number
        }
    }
}

// Verifica a vitória por coluna ou cartela cheia.
fun hasBingo(
    numbers: Set<Int>,
    fullCard: Boolean = false
): Boolean {

    val json = JSONObject(RESP)
    val letters = listOf("B", "I", "N", "G", "O")

    val columns = letters.map { letter ->
        val column = json.getJSONArray(letter)

        List(column.length()) { index ->
            column.getInt(index)
        }
    }

    // A célula LIVRE é considerada preenchida.
    fun isMarked(number: Int): Boolean {
        return number == 0 || number in numbers
    }

    // Verifica se alguma coluna vertical está completa.
    val columnWin = columns.any { column ->
        column.all { isMarked(it) }
    }

    // Verifica se todos os números da cartela foram marcados.
    val fullCardWin = columns.all { column ->
        column.all { isMarked(it) }
    }

    return if (fullCard) {
        fullCardWin
    } else {
        columnWin
    }
}

// Identidade visual Bingo do Grinch
private val Forest = Color(0xFF142B21)
private val CardBackground = Color(0xFFF3EEDC)
private val CellBackground = Color(0xFFFFFDF5)
private val Lime = Color(0xFFB8E34B)
private val LimeDark = Color(0xFF557B28)
private val Burgundy = Color(0xFF702E39)
private val Gold = Color(0xFFD5AE62)
private val Ink = Color(0xFF26372C)
private val Muted = Color(0xFF829080)

@Composable
fun SheetScreen(numbers: Set<Int>) {

    val json = remember { JSONObject(RESP) }
    val letters = listOf("B", "I", "N", "G", "O")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Forest)
            .padding(horizontal = 12.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // Identificação da cartela
        Text(
            text = "SUA CARTELA",
            color = Gold,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 3.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Área principal da cartela
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(CardBackground)
                .border(
                    width = 1.dp,
                    color = Gold,
                    shape = RoundedCornerShape(22.dp)
                )
                .padding(9.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Cabeçalho das letras
            Row(modifier = Modifier.fillMaxWidth()) {
                letters.forEach { letter ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(3.dp)
                            .height(39.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = letter,
                            color = Burgundy,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // Linhas e células da cartela
            repeat(5) { index ->

                Row(modifier = Modifier.fillMaxWidth()) {

                    letters.forEach { letter ->

                        val number = json
                            .getJSONArray(letter)
                            .getInt(index)

                        val isFree = number == 0
                        val isDrawn = number in numbers

                        BingoCell(
                            value = number,
                            isFree = isFree,
                            isDrawn = isDrawn
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(9.dp))

            // Legenda inferior
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 5.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(
                    modifier = Modifier.padding(horizontal = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
private fun RowScope.BingoCell(
    value: Int,
    isFree: Boolean,
    isDrawn: Boolean
) {
    val shape = RoundedCornerShape(11.dp)

    val background = when {
        isFree -> Burgundy
        isDrawn -> Lime
        else -> CellBackground
    }

    val foreground = when {
        isFree -> Color.White
        isDrawn -> Forest
        else -> Ink
    }

    Box(
        modifier = Modifier
            .weight(1f)
            .aspectRatio(1f)
            .padding(3.dp)
            .clip(shape)
            .background(background)
            .border(
                width = if (isDrawn || isFree) 1.5.dp else 0.7.dp,
                color = when {
                    isFree -> Gold
                    isDrawn -> LimeDark
                    else -> Color(0xFFE0D9C6)
                },
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {

        if (isFree) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "★",
                    color = Gold,
                    fontSize = 19.sp
                )

                Text(
                    text = "LIVRE",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
            }
        } else {
            Text(
                text = value.toString(),
                color = foreground,
                fontSize = 19.sp,
                fontWeight = if (isDrawn) {
                    FontWeight.Black
                } else {
                    FontWeight.SemiBold
                }
            )
        }
    }
}