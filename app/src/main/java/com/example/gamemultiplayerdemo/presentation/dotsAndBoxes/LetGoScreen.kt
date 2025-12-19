package com.example.gamemultiplayerdemo.presentation.dotsAndBoxes

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gamemultiplayerdemo.R
import com.example.gamemultiplayerdemo.helper.SoundFxController
import com.example.gamemultiplayerdemo.ui.theme.ColorBackground
import com.example.gamemultiplayerdemo.ui.theme.ColorPlayer1

@Composable
fun LetGoScreen(
    onStartGame: () -> Unit,
    viewModel: PlayerSetupViewModel = viewModel(),
    onBack: () -> Boolean
) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        SoundFxController.preload(
            context, listOf(
                R.raw.select_item,
            )
        )
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(Unit) {
            val activity = view.context as Activity
            val window = activity.window
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
            insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

            onDispose {

            }
        }
    }
    BackHandler { onBack.invoke()}
    Box(
        modifier = Modifier
            .fillMaxSize()
            .fillMaxSize()
            .background(ColorBackground)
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
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .align(Alignment.Center)
                .background(ColorPlayer1)
                .fillMaxWidth(0.5f)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    SoundFxController.play(context, R.raw.select_item)
                    viewModel.startGame {
                        onStartGame()
                    }
                }.padding(vertical = 10.dp , horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "LET'S GO!",
                color = Color.White,
                fontSize = 30.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}