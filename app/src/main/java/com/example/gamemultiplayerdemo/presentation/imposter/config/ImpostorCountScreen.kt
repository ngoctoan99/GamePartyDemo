package com.example.gamemultiplayerdemo.presentation.imposter.config

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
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
import com.example.gamemultiplayerdemo.component.TopBarApp

@Composable
fun ImpostorCountScreen(onBack: () -> Boolean, configViewModel: ImpostorConfigViewModel) {
    val selectedCount = configViewModel.uiState.collectAsState().value.impostorCount
    Image(
        painter = painterResource(R.drawable.bg_impostor_game),
        contentDescription = null,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
      TopBarApp(
          onBack = {
              onBack.invoke()
          },
          title = "Impostor"
      )
            Spacer(modifier = Modifier.padding(top = 30.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f,fill = false),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    repeat(6) { index ->
                        val count = index + 1
                        ImpostorOption(
                            number = count,
                            isSelected = count == selectedCount,
                            onClick = {
                                configViewModel.setImpostorCount(count)
                            }
                        )

                        if (index < 5) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                thickness = 1.dp,
                                color = Color(0xFFEEEEEE)
                            )
                        }
                    }
                }
            }

            Text(
                text = "Choose how many impostors will sneak in. The max depends on the total number of players.",
                fontSize = 14.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ImpostorOption(
    number: Int,
    isSelected: Boolean,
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
        Text(
            text = "$number Impostor${if (number > 1) "s" else ""}",
            fontSize = 16.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Bold,
            color = if (isSelected) Color(0xFFFFA500) else Color(0xFFCCCCCC)
        )

        if (isSelected) {
            Icon(
                Icons.Default.Check,
                contentDescription = "Selected",
                tint = Color(0xFFFFA500),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
