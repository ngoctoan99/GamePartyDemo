package com.example.gamemultiplayerdemo.presentation.imposter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamemultiplayerdemo.data.PlayerType

@Composable
fun GameOverScreen(
    winner: PlayerType?,
    onPlayAgain: () -> Unit
) {
    val resultText = when (winner) {
        PlayerType.NORMAL -> "All Impostors have been eliminated!\nPLAYER NORMAL WIN!"
        PlayerType.IMPOSTOR -> "The Impostors have taken over!\nIMPOSTORS WIN!"
        else -> "The game ended in a draw?"
    }


    val textColor = when (winner) {
        PlayerType.NORMAL -> Color.White
        PlayerType.IMPOSTOR -> Color.White
        else -> Color.White
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("GAME OVER", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = textColor)
        Spacer(modifier = Modifier.height(24.dp))
        Text(resultText, fontSize = 22.sp, textAlign = TextAlign.Center, color = textColor, lineHeight = 30.sp)
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = onPlayAgain,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
        ) {
            Text("Play Again", fontSize = 20.sp , color = textColor)
        }
    }
}


