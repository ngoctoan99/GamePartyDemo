package com.example.gamemultiplayerdemo.component



import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamemultiplayerdemo.R


val availableAvatars = listOf(
    Avatar(0,R.drawable.image_player_1),
    Avatar(1,R.drawable.image_player_2),
    Avatar(2,R.drawable.image_player_1),
    Avatar(3,R.drawable.image_player_2),
    Avatar(4,R.drawable.image_player_1),
    Avatar(5,R.drawable.image_player_2),
    Avatar(6,R.drawable.image_player_1),
    Avatar(7,R.drawable.image_player_2),
    Avatar(8,R.drawable.image_player_1),
    Avatar(9,R.drawable.image_player_2),
    Avatar(10,R.drawable.image_player_1),
    Avatar(11,R.drawable.image_player_2),
)
data class Avatar(val id : Int , val source : Int)



@Composable
fun AvatarPicker(
    selectedAvatar: Avatar,
    onAvatarSelected: (Avatar) -> Unit,
    highlightColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "Choose your Avatar",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 50.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.heightIn(max = 200.dp)
        ) {
            itemsIndexed(availableAvatars) { index , avatar ->
                val isSelected = selectedAvatar == avatar
                Image(
                    painter = painterResource(id = avatar.source),
                    contentDescription = "Avatar",
                    contentScale = ContentScale.Crop,
                    colorFilter = ColorFilter.tint(if (isSelected) highlightColor else Color.White),
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(
                            width = if (isSelected) 3.dp else 0.dp,
                            color = if (isSelected) highlightColor else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onAvatarSelected(avatar) }
                )
            }
        }
    }
}
