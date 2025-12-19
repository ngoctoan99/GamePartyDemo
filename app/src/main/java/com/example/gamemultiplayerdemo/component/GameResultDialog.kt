package com.example.gamemultiplayerdemo.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.gamemultiplayerdemo.ui.theme.ColorPlayer1
import com.example.gamemultiplayerdemo.ui.theme.ColorPlayer2

@Composable
fun GameResultDialog(
    player1Score: Int,
    player2Score: Int,
    onReplay: () -> Unit,
    onDismiss: () -> Unit
) {
    val winnerText = when {
        player1Score > player2Score -> "Player 1 Wins!"
        player2Score > player1Score -> "Player 2 Wins!"
        else -> "It's a Draw!"
    }

    val winnerColor = when {
        player1Score > player2Score -> ColorPlayer1
        player2Score > player1Score -> ColorPlayer2
        else -> Color.White
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0F1E35),
        title = {
            Text(
                text = winnerText,
                color = winnerColor,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        },
        text = {
        },
        confirmButton = {
            Button(
                onClick = onReplay,
                colors = ButtonDefaults.buttonColors(containerColor = ColorPlayer1),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Replay", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    )
}
