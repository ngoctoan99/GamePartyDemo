package com.example.gamemultiplayerdemo.presentation.imposter

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamemultiplayerdemo.component.PlayerCardImpostorGame
import com.example.gamemultiplayerdemo.data.PlayerImpostorGameData
import kotlinx.coroutines.delay

@SuppressLint("DefaultLocale")
@Composable
fun DiscussionScreen(
    players: List<PlayerImpostorGameData>,
    onVote: (votedPlayer: PlayerImpostorGameData) -> Unit,
    timeDiscussion : Int
) {
    var timer by remember { mutableIntStateOf(timeDiscussion) }
    var resetTime by remember { mutableStateOf(false)}
    LaunchedEffect(key1 = resetTime) {
        while (timer > 0) {
            delay(1000L)
            timer--
        }
    }

    Column(
        modifier = Modifier
            .navigationBarsPadding()
            .fillMaxSize()
            .padding(top =  50.dp , start = 16.dp , end = 16.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        Text("DISCUSSION", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(
            String.format("%02d:%02d", timer / 60, timer % 60),
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = if (timer > 10) Color.White else Color.Red
        )
        Text(
            if (timer > 0) "Discuss and find the Impostor!" else "Time's up! Vote to kick someone!",
            fontSize = 16.sp,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))


        Text(
            "Who is the Impostor?",
            fontSize = 22.sp,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(120.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(players) { player ->
                PlayerCardImpostorGame(
                    player = player,
                    onClick = {
                        onVote(player)
                    }
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if(timer == 0){
                    resetTime = true
                    timer = timeDiscussion
                }
            },
            modifier = Modifier,
            colors = ButtonDefaults.buttonColors(containerColor = if(timer == 0) Color.Black else Color.LightGray)
        ) {
            Text(
                "Skip",
                fontSize = 20.sp,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

