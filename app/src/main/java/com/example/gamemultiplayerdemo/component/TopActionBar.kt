package com.example.gamemultiplayerdemo.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamemultiplayerdemo.R
import com.example.gamemultiplayerdemo.helper.SoundFxController
import com.example.gamemultiplayerdemo.ui.theme.ColorPlayer1
import com.example.gamemultiplayerdemo.ui.theme.ColorPlayer2


@Composable
fun TopActionBar(
    onBackClicked: () -> Unit,
    onResetClicked: () -> Unit,
    onInfoClicked: () -> Unit,
    modifier: Modifier = Modifier,
    currentPlayer: Int
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current


    LaunchedEffect(Unit) {
        SoundFxController.preload(
            context, listOf(
                R.raw.select_item,
            )
        )
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = ColorPlayer1,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(50.dp)
                .clickable {
                    SoundFxController.play(context, R.raw.select_item)
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onBackClicked()
                }
                .padding(8.dp)
        )


        Row(
            modifier = Modifier.align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                "Turn:",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                "●",
                color = if (currentPlayer == 1) ColorPlayer1 else ColorPlayer2,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }


        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clickable {
                        SoundFxController.play(context, R.raw.select_item)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onResetClicked()
                    }) {
                Text(
                    "Reset",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Box(
                modifier = Modifier
                    .size(35.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        color = ColorPlayer1,
                        shape = CircleShape
                    )
                    .background(Color.Transparent)
                    .clickable {
                        SoundFxController.play(context, R.raw.select_item)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onInfoClicked()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Info",
                    tint = ColorPlayer1,
                    modifier = Modifier.size(35.dp)
                )
            }
        }
    }
}
