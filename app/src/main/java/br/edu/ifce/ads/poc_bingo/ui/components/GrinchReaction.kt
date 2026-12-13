package br.edu.ifce.ads.poc_bingo.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifce.ads.poc_bingo.R
import br.edu.ifce.ads.poc_bingo.ui.theme.*

@Composable
fun GrinchReaction(
    lastNumber: Int?,
    isHit: Boolean
) {
    val image = when {
        lastNumber == null -> R.drawable.grinch_neutro
        isHit -> R.drawable.grinch_feliz
        else -> R.drawable.grinch_bravo
    }

    val message = when {
        lastNumber == null ->
            "Vamos acabar logo com isso..."

        isHit ->
            "Argh! Você deu sorte!"

        else ->
            "Ha! Esse número não está na sua cartela!"
    }

    AnimatedContent(
        targetState = Pair(image, message),
        label = "GrinchReaction"
    ) { reaction ->

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = ForestGreen,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(
                    id = reaction.first
                ),
                contentDescription = "Reação do Grinch",
                modifier = Modifier.size(100.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "GRINCH",
                    color = GrinchGreen,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = reaction.second,
                    color = Cream,
                    fontSize = 16.sp
                )
            }
        }
    }
}