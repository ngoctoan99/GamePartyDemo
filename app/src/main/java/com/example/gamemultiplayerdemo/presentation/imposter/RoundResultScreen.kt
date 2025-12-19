package com.example.gamemultiplayerdemo.presentation.imposter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import kotlinx.coroutines.delay

@Composable
fun RoundResultScreen(
    votedOutPlayerName: String?,
    wasImpostor: Boolean,
    onContinue: () -> Unit
) {
    var countDownContinue by remember { mutableIntStateOf(3) }
    var showContent by remember { mutableStateOf(false) }
    var countDownShow by remember { mutableIntStateOf(3) }

    LaunchedEffect(showContent) {
        if(showContent){
            while (countDownContinue > 0) {
                delay(1000)
                countDownContinue--
            }
            onContinue()
            showContent = false
        }
    }

    LaunchedEffect(Unit) {
        while (countDownShow > 0) {
            delay(1000)
            countDownShow--
        }
        showContent = true
    }

    val message = if (wasImpostor) {
        "$votedOutPlayerName was an Impostor!"
    } else {
        "$votedOutPlayerName was not an Impostor."
    }
    if(showContent){
        Column(
            modifier = Modifier
                .fillMaxSize()

                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = message, fontSize = 24.sp, color = Color.White, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(20.dp))
            Text(text = "Continuing in $countDownContinue seconds...", fontSize = 18.sp, color = Color.White)
        }
    }else {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "$countDownShow", fontSize = 50.sp, color = Color.White, fontWeight = FontWeight.Black)
        }
    }

}
