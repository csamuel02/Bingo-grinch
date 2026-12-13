package br.edu.ifce.ads.poc_bingo.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifce.ads.poc_bingo.ui.theme.*

@Composable
fun VictoryDialog(onDismiss: () -> Unit) {

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ForestGreen,

        title = {
            Text(
                text = "✦ BINGO! ✦",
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
                    fontSize = 64.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "VOCÊ GANHOU!",
                    color = GrinchGreen,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Até o Grinch teve que admitir... você venceu!",
                    color = Cream,
                    textAlign = TextAlign.Center,
                    fontSize = 16.sp
                )
            }
        },

        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GrinchGreen,
                    contentColor = DarkGreen
                )
            ) {
                Text(
                    text = "COMEMORAR!",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}