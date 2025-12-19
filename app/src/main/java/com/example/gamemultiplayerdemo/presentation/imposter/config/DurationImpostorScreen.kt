package com.example.gamemultiplayerdemo.presentation.imposter.config

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamemultiplayerdemo.R
import com.example.gamemultiplayerdemo.component.TopBarApp

@Composable
fun DurationImpostorScreen(onBack: () -> Boolean, configViewModel: ImpostorConfigViewModel) {
    val timeList = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13)
    val timeSelect = configViewModel.uiState.collectAsState().value.discussionTimeInSeconds

    BackHandler {
        onBack.invoke()
    }
    Image(
        painter = painterResource(R.drawable.bg_impostor_game),
        contentDescription = null,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop
    )
    Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TopBarApp(
            onBack = { onBack.invoke() },
            title = "Player"
        )
        Box(
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(top = 30.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .fillMaxWidth()
        ) {
            LazyColumn(modifier = Modifier) {
                itemsIndexed(timeList) { index, it ->
                    ItemOption(
                        number = it,
                        isSelected = timeSelect == it * 60
                    ) {
                        configViewModel.setDiscussionTime(it * 60)
                    }
                    if (index < timeList.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            thickness = 1.dp,
                            color = Color(0xFFEEEEEE)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ItemOption(
    number: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp , horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {


        Text(
            text = "\uD83D\uDD54",
            fontSize = 24.sp,
            modifier = Modifier.padding(end = 12.dp)
        )

        Text(
            text = "$number minutes",
            fontSize = 16.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Bold,
            color = if (isSelected) Color(0xFFFFA500) else Color(0xFFCCCCCC)
        )
        Spacer(modifier = Modifier.weight(1f))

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
