package br.edu.ifce.ads.poc_bingo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifce.ads.poc_bingo.ui.theme.*

private fun bingoLetter(number: Int): String {
    return when (number) {
        in 1..15 -> "B"
        in 16..30 -> "I"
        in 31..45 -> "N"
        in 46..60 -> "G"
        in 61..75 -> "O"
        else -> ""
    }
}

@Composable
fun DrawInfoPanel(
    lastNumber: Int?,
    totalDrawn: Int,
    history: List<Int>
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                ForestGreen,
                RoundedCornerShape(20.dp)
            )
            .border(
                1.dp,
                ChristmasGold.copy(alpha = 0.5f),
                RoundedCornerShape(20.dp)
            )
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "ÚLTIMO NÚMERO SORTEADO",
            color = ChristmasGold,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .size(110.dp)
                .background(ChristmasRed, CircleShape)
                .border(2.dp, ChristmasGold, CircleShape),
            contentAlignment = Alignment.Center
        ) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = lastNumber?.let {
                        bingoLetter(it)
                    } ?: "?",
                    color = ChristmasGold,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = lastNumber?.toString() ?: "--",
                    color = Cream,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = "Números sorteados",
                color = Cream,
                fontSize = 13.sp
            )

            Text(
                text = "$totalDrawn/75",
                color = ChristmasGold,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = {
                (totalDrawn / 75f).coerceIn(0f, 1f)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = GrinchGreen,
            trackColor = DarkGreen
        )

        Spacer(modifier = Modifier.height(18.dp))

        HorizontalDivider(
            color = ChristmasGold.copy(alpha = 0.25f)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "HISTÓRICO DE SORTEIOS",
            modifier = Modifier.align(Alignment.Start),
            color = ChristmasGold,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (history.isEmpty()) {

            Text(
                text = "Nenhum número sorteado ainda.",
                color = SoftGreen,
                fontSize = 12.sp
            )

        } else {

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                items(history) { number ->

                    val isLast = number == lastNumber

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(
                                if (isLast) ChristmasRed else Cream,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = number.toString(),
                            color = if (isLast) Cream else ForestGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}