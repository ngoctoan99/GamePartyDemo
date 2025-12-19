package com.example.gamemultiplayerdemo.presentation.imposter.config

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamemultiplayerdemo.R
import com.example.gamemultiplayerdemo.navigation.AppRoutes

@Composable
fun ConfigImpostorGameScreen(
    onStartGame: () -> Unit,
    onNavigation: (String) -> Unit,
    configViewModel: ImpostorConfigViewModel
) {
    var hintsEnabled = configViewModel.uiState.collectAsState().value.enableHintImpostor
    var timeLimitEnabled = configViewModel.uiState.collectAsState().value.enableDuration
    val playerList  = configViewModel.uiState.collectAsState().value.players
    val impostorNumber  = configViewModel.uiState.collectAsState().value.impostorCount
    val duration  = configViewModel.uiState.collectAsState().value.discussionTimeInSeconds
    Image(
        painter = painterResource(R.drawable.bg_impostor_game),
        contentDescription = null,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.FillBounds
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header with back and info buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {}) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(onClick = {}) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "Info",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Title
            Text(
                text = "Impostor",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = "Board game",
                fontSize = 16.sp,
                color = Color.White,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Settings Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    // Players Setting
                    SettingRow(
                        icon = "\uD83E\uDD1F",
                        title = "Players",
                        value = playerList.size.toString(),
                        onClick = {
                            onNavigation.invoke(AppRoutes.CONFIG_PLAYER_IMPOSTER_GAME_SCREEN)
                        }
                    )

                    HorizontalDivider(thickness = 1.dp, color = Color(0xFFEEEEEE))

                    // Impostors Setting
                    SettingRow(
                        icon = "\uD83D\uDC7B",
                        title = "Impostors",
                        value = impostorNumber.toString(),
                        onClick = {
                            onNavigation.invoke(AppRoutes.CONFIG_IMPOSTOR_IMPOSTER_GAME_SCREEN)
                        }
                    )

                    HorizontalDivider(thickness = 1.dp, color = Color(0xFFEEEEEE))

                    // Hints for impostor Setting
                    SettingRowWithToggle(
                        icon = "\uD83D\uDD0E",
                        title = "Hints for impostor",
                        isEnabled = hintsEnabled,
                        onToggle = {
                            hintsEnabled = it
                            configViewModel.setEnableHintImpostor(it)
                        }
                    )

                    HorizontalDivider(thickness = 1.dp, color = Color(0xFFEEEEEE))

                    // Category Setting
                    SettingRow(
                        icon = "\uD83D\uDCDA",
                        title = "Category",
                        value = "New words,...",
                        onClick = {

                        }
                    )
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                .padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column (modifier = Modifier.padding(horizontal = 16.dp)){
                    SettingRowWithToggle(
                        icon = "⏰",
                        title = "Time limit",
                        isEnabled = timeLimitEnabled,
                        onToggle = {
                            timeLimitEnabled = it
                            configViewModel.setEnableDuration(it)
                        }
                    )
                    if(timeLimitEnabled){
                        HorizontalDivider(thickness = 1.dp, color = Color(0xFFEEEEEE))
                        SettingRow(
                            icon = "\uD83D\uDD64",
                            title = "Duration",
                            value = "${duration/60} minutes",
                            onClick = {
                                onNavigation.invoke(AppRoutes.CONFIG_DURATION_IMPOSTER_GAME_SCREEN)
                            }
                        )
                    }
                }

            }

            // Description
            Text(
                text = "Lay down the rules of the game. Then everyone draws their card – and the mistrust begins.",
                fontSize = 14.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    onStartGame.invoke()
                },
                modifier = Modifier
                    .height(48.dp)
                    .width(160.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4BAEE8))
            ) {
                Text(
                    text = "Start game",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun SettingRow(
    icon: String,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                fontSize = 20.sp,
                modifier = Modifier.padding(end = 12.dp)
            )
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF999999)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Navigate",
                tint = Color(0xFFCCCCCC),
                modifier = Modifier
                    .size(30.dp)
                    .padding(start = 8.dp)
            )
        }
    }
}

@Composable
fun SettingRowWithToggle(
    icon: String,
    title: String,
    isEnabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                fontSize = 20.sp,
                modifier = Modifier.padding(end = 12.dp)
            )
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
        Switch(
            checked = isEnabled,
            onCheckedChange = onToggle,
            modifier = Modifier,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                uncheckedThumbColor = Color.White
            )
        )
    }
}
