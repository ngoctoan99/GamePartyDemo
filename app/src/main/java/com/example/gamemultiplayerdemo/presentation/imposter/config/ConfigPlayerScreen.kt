package com.example.gamemultiplayerdemo.presentation.imposter.config

import android.widget.Toast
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Create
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamemultiplayerdemo.R
import com.example.gamemultiplayerdemo.component.TopBarApp


@Composable
fun ConfigPlayerScreen(onBack: () -> Boolean, configViewModel: ImpostorConfigViewModel) {
    val context = LocalContext.current
    val playerList  = configViewModel.uiState.collectAsState().value.players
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
                .weight(1f,fill = false)
                .padding(top = 30.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .fillMaxWidth()
        ) {
            LazyColumn(modifier = Modifier) {
                itemsIndexed(playerList) { index , it->
                    ItemPlayerRow(it.playerName) {
                        Toast.makeText(context, "Click ${it.playerName}", Toast.LENGTH_SHORT).show()
                    }
                    if (index < playerList.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            thickness = 1.dp,
                            color = Color(0xFFEEEEEE)
                        )
                    }
                }


            }
        }
        Row(
            modifier = Modifier
                .padding(vertical = 30.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF4BAEE8))
                .padding(vertical = 10.dp, horizontal = 25.dp)
                .clickable{
                    configViewModel.addPlayer()
                }
            ,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier
                    .size(30.dp)
            )
            Text(
                text = "Add player",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

    }
}


@Composable
fun ItemPlayerRow(
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
        }
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            imageVector = Icons.Filled.Create,
            contentDescription = "Navigate",
            tint = Color(0xFFCCCCCC),
            modifier = Modifier
                .size(30.dp)
                .padding(start = 8.dp)
        )
    }
}