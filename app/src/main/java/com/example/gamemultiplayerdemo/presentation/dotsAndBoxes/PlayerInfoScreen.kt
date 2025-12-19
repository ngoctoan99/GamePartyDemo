package com.example.gamemultiplayerdemo.presentation.dotsAndBoxes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gamemultiplayerdemo.R
import com.example.gamemultiplayerdemo.component.AvatarPicker
import com.example.gamemultiplayerdemo.helper.SoundFxController
import com.example.gamemultiplayerdemo.ui.theme.ColorBackground
import com.example.gamemultiplayerdemo.ui.theme.ColorPlayer1

@Composable
fun PlayerInfoScreen(
    onNavigation: () -> Unit,
    viewModel: PlayerSetupViewModel = viewModel(),
    onBack: () -> Boolean
) {


    val setupState = viewModel.setupState
    val currentPlayer = when (setupState) {
        PlayerSetupState.PLAYER1_INPUT -> viewModel.player1
        PlayerSetupState.PLAYER2_INPUT -> viewModel.player2
    }
    val currentHighlightColor = ColorPlayer1
    val isLoading = viewModel.isLoading
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        SoundFxController.preload(
            context, listOf(
                R.raw.select_item,
            )
        )
        viewModel.initPlayer()

    }

    BackHandler {
        onBack.invoke()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Surface(modifier = Modifier.fillMaxSize(), color = ColorBackground) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceAround
            ) {
                Box(modifier = Modifier.fillMaxWidth()){
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = ColorPlayer1,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(40.dp)
                            .clickable {
                                SoundFxController.play(context, R.raw.select_item)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onBack.invoke()
                            }
                    )

                    Text(
                        text = if (setupState == PlayerSetupState.PLAYER1_INPUT) "Player 1" else "Player 2",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = currentHighlightColor,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }


                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    OutlinedTextField(
                        value = currentPlayer.name,
                        onValueChange = { viewModel.updateName(it) },
                        label = { Text("Enter your name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = currentHighlightColor,
                            unfocusedBorderColor = Color.Gray,
                            focusedLabelColor = currentHighlightColor,
                            unfocusedLabelColor = Color.Gray,
                            cursorColor = currentHighlightColor,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    AvatarPicker(
                        selectedAvatar = currentPlayer.avatar,
                        onAvatarSelected = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            SoundFxController.play(context, R.raw.select_item)
                            viewModel.updateAvatar(it)
                        },
                        highlightColor = currentHighlightColor
                    )
                }

                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        SoundFxController.play(context, R.raw.select_item)
                        if (setupState == PlayerSetupState.PLAYER1_INPUT) {
                            viewModel.nextStep()
                        } else {
                            onNavigation.invoke()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = currentHighlightColor),
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(50.dp)
                ) {
                    Text(
                        text = if (setupState == PlayerSetupState.PLAYER1_INPUT) "Next" else "Start Game",
                        fontSize = 18.sp,
                        color = Color.White
                    )
                }
            }
        }
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
            }
        }
    }
}

