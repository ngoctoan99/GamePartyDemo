package com.example.gamemultiplayerdemo.presentation.imposter

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamemultiplayerdemo.data.PlayerImpostorGameData
import com.example.gamemultiplayerdemo.data.PlayerType
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.gamemultiplayerdemo.R
import com.example.gamemultiplayerdemo.presentation.imposter.config.ImpostorConfigViewModel

enum class GamePhase {
    ROLE_REVEAL,
    DISCUSSION,
    VOTING,
    ROUND_RESULT,
    RESULT
}
@Composable
fun ImpostorCardGameScreen(onBack: () -> Boolean, configViewModel: ImpostorConfigViewModel) {

    var gamePhase by remember { mutableStateOf(GamePhase.ROLE_REVEAL) }
    var currentTurnIndex by remember { mutableIntStateOf(0) }


    var votedOutPlayerName by remember { mutableStateOf<String?>(null) }

    val dragOffset = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()
    var isRevealed by remember { mutableStateOf(false) }
    val dataGame by remember {
        mutableStateOf(configViewModel.assignRolesAndGetTurns())
    }
    val time = configViewModel.uiState.collectAsState().value.discussionTimeInSeconds
    val currentTurn = dataGame[currentTurnIndex]
    val isLastTurn = currentTurnIndex == dataGame.size - 1

    val alivePlayers = remember { mutableStateListOf<PlayerImpostorGameData>() }

    var winner by remember { mutableStateOf<PlayerType?>(null) }

    LaunchedEffect(dataGame) {
        if (alivePlayers.isEmpty()) {
            alivePlayers.addAll(dataGame)
        }
    }


    BackHandler {
        onBack.invoke()
    }

    Image(
        painter = painterResource(R.drawable.bg_impostor_game),
        contentDescription = null,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop
    )
    when (gamePhase) {
        GamePhase.ROLE_REVEAL -> {
            Box(
                modifier = Modifier
                    .navigationBarsPadding()
                    .fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(0.dp)
                ) {
                    // Content
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(top = 30.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val cardHeight = maxHeight * 0.6f
                        val revealThresholdPx =
                            with(LocalDensity.current) { (cardHeight * -0.7f).toPx() }
                        val isShowNextPlayer =
                            with(LocalDensity.current) { (cardHeight * -0.4f).toPx() }

                        HiddenCard(
                            cardHeight = cardHeight,
                            playerData = currentTurn,
                        )

                        DraggableCard(
                            onDrag = { dragAmount ->
                                coroutineScope.launch {
                                    val newOffset = dragOffset.value + dragAmount
                                    val coercedOffset =
                                        newOffset.coerceIn(revealThresholdPx, 0f)
                                    dragOffset.snapTo(coercedOffset)
                                    if (!isRevealed) {
                                        isRevealed = coercedOffset <= isShowNextPlayer
                                    }
                                }
                            },
                            onDragEnd = {
                                coroutineScope.launch {
                                    dragOffset.animateTo(
                                        targetValue = 0f,
                                        animationSpec = tween(durationMillis = 300)
                                    )
                                }
                            },
                            cardHeight = cardHeight,
                            playerName = currentTurn.playerName,
                            modifier = Modifier.offset(y = with(LocalDensity.current) { dragOffset.value.toDp() })
                        )
                    }
                    if (isRevealed) {
                        Column(
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.Blue)
                                    .padding(horizontal = 15.dp, vertical = 10.dp)
                                    .clickable {
                                        coroutineScope.launch {
                                            dragOffset.animateTo(0f, animationSpec = tween(300))
                                            isRevealed = false

                                            if (isLastTurn) {
                                                gamePhase = GamePhase.DISCUSSION
                                            } else {
                                                currentTurnIndex =
                                                    (currentTurnIndex + 1) % dataGame.size
                                            }
                                        }
                                    }
                            ) {
                                Text(
                                    text = if (isLastTurn) "Start" else "Next Player",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = if (isLastTurn) "All players got their roles!" else "Pass device to the next player",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    } else {
                        Text(
                            text = "Drag your card up to reveal the word. Make sure no one else sees it.",
                            color = Color.White,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, bottom = 30.dp,end = 20.dp)
                            ,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        GamePhase.DISCUSSION, GamePhase.VOTING -> {
            DiscussionScreen(
                players = alivePlayers.toList(),
                onVote = { votedPlayer ->
                    votedOutPlayerName = votedPlayer.playerName

                    alivePlayers.remove(votedPlayer)

                    val remainingImpostors = alivePlayers.count { it.playerType == PlayerType.IMPOSTOR }
                    val remainingCrewmates = alivePlayers.count { it.playerType == PlayerType.NORMAL }

                    if (remainingImpostors == 0) {
                        winner = PlayerType.NORMAL
                        gamePhase = GamePhase.RESULT
                    } else if (remainingImpostors >= remainingCrewmates) {
                        winner = PlayerType.IMPOSTOR
                        gamePhase = GamePhase.RESULT
                    } else {
                        gamePhase = GamePhase.ROUND_RESULT
                    }
                },
                timeDiscussion = time
            )
        }

        GamePhase.ROUND_RESULT -> {
            val wasImpostor = dataGame.find { it.playerName == votedOutPlayerName }?.playerType == PlayerType.IMPOSTOR
            RoundResultScreen(
                votedOutPlayerName = votedOutPlayerName,
                wasImpostor = wasImpostor,
                onContinue = {
                    gamePhase = GamePhase.DISCUSSION
                }
            )
        }
        GamePhase.RESULT -> {
            GameOverScreen(
                winner = winner,
                onPlayAgain = {
//                    gamePhase = GamePhase.ROLE_REVEAL
//                    currentTurnIndex = 0
//                    votedOutPlayerName = null
//                    winner = null
//                    alivePlayers.clear()
//                    alivePlayers.addAll(dataGame)
                    onBack.invoke()
                }
            )
        }
    }
}


@Composable
fun DraggableCard(
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    playerName: String,
    cardHeight: Dp,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(cardHeight)
            .border(
                BorderStroke(width = 5.dp, color = Color.White),
                shape = RoundedCornerShape(24.dp)
            )
            .clip(RoundedCornerShape(24.dp))
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount)
                    },
                    onDragEnd = {
                        onDragEnd()
                    }
                )
            },
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFA500)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),

    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top section
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = playerName,
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Middle section - Frog emoji
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🐸",
                    fontSize = 120.sp
                )
            }

            // Bottom section
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "↑",
                    fontSize = 28.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Move up to reveal",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}


@Composable
fun HiddenCard(
    modifier: Modifier = Modifier,
    cardHeight: Dp,
    playerData: PlayerImpostorGameData
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(cardHeight)
            .clip(RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = "Your hint : ${playerData.hint}",
                    color = Color.Gray,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if(playerData.playerType === PlayerType.IMPOSTOR) Color.Red else Color.Blue)
                        .padding(5.dp)
                ) {
                    Icon(
                        imageVector = if(playerData.playerType === PlayerType.IMPOSTOR) Icons.Filled.Close else Icons.Filled.Check,
                        contentDescription = "Icon Status",
                        tint = Color.White,
                        modifier = Modifier
                            .size(35.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = if(playerData.playerType === PlayerType.IMPOSTOR)"Impostor" else "Player Normal",
                    color = Color.Black,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}
