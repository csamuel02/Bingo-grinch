package br.edu.ifce.ads.poc_bingo.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifce.ads.poc_bingo.ui.theme.*

@Composable
fun BingoHeader() {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "❄ EDIÇÃO ESPECIAL DE NATAL ❄",
            color = ChristmasGold,
            fontSize = 10.sp,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "BINGO DO",
            style = MaterialTheme.typography.headlineLarge,
            color = Cream,
            letterSpacing = 4.sp
        )

        Text(
            text = "GRINCH",
            color = GrinchGreen,
            fontSize = 46.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 3.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        HorizontalDivider(
            modifier = Modifier.width(180.dp),
            color = ChristmasGold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Será que ele vai deixar você ganhar?",
            color = ChristmasGold,
            fontStyle = FontStyle.Italic,
            fontSize = 13.sp
        )
    }
}