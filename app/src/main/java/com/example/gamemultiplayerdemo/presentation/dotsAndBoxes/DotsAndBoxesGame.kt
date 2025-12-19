package com.example.gamemultiplayerdemo.presentation.dotsAndBoxes

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.gamemultiplayerdemo.component.GameBoard
import com.example.gamemultiplayerdemo.component.GameResultDialog
import com.example.gamemultiplayerdemo.component.PlayerCard
import com.example.gamemultiplayerdemo.component.RolePlayDialog
import com.example.gamemultiplayerdemo.component.TopActionBar
import com.example.gamemultiplayerdemo.ui.theme.ColorBackground
import com.example.gamemultiplayerdemo.ui.theme.ColorPlayer1
import kotlin.math.min

@Composable
fun DotsAndBoxesGame(playerSetupViewModel: PlayerSetupViewModel, onNavigateBack: () ->Unit) {
    val rows = 4
    val cols = 4

    var hLines by remember { mutableStateOf(Array(rows + 1) { IntArray(cols) }) }
    var vLines by remember { mutableStateOf(Array(rows) { IntArray(cols + 1) }) }
    var boxes by remember { mutableStateOf(Array(rows) { IntArray(cols) }) }
    var player1Score by remember { mutableIntStateOf(0) }
    var player2Score by remember { mutableIntStateOf(0) }
    var currentPlayer by remember { mutableIntStateOf(1) }
    var showResultDialog by remember { mutableStateOf(false) }
    var showHowToPlayDialog by remember { mutableStateOf(false) }
    val player1Data = playerSetupViewModel.player1
    val player2Data = playerSetupViewModel.player2

    fun resetGame() {
        hLines = Array(rows + 1) { IntArray(cols) }
        vLines = Array(rows) { IntArray(cols + 1) }
        boxes = Array(rows) { IntArray(cols) }
        player1Score = 0
        player2Score = 0
        currentPlayer = 1
    }

    fun checkBox(row: Int, col: Int): Boolean {
        if (row < 0 || row >= rows || col < 0 || col >= cols) return false
        if (boxes[row][col] != 0) return false
        val top = hLines[row][col] != 0
        val bottom = hLines[row + 1][col] != 0
        val left = vLines[row][col] != 0
        val right = vLines[row][col + 1] != 0

        return top && bottom && left && right
    }


    fun onLineClicked(isHorizontal: Boolean, row: Int, col: Int) {
        var scored = false
        var scoreThisTurn = 0

        if (isHorizontal) {
            if (hLines[row][col] != 0) return // Đã được vẽ, không làm gì cả
            hLines = hLines.copyOf().also { it[row][col] = currentPlayer } // Lưu người chơi đã vẽ
        } else {
            if (vLines[row][col] != 0) return // Đã được vẽ, không làm gì cả
            vLines = vLines.copyOf().also { it[row][col] = currentPlayer } // Lưu người chơi đã vẽ
        }

        // Kiểm tra các ô có thể được hoàn thành
        if (isHorizontal) {
            // Ô phía trên đường ngang
            if (row > 0 && checkBox(row - 1, col)) {
                boxes[row - 1][col] = currentPlayer
                scoreThisTurn++
                scored = true
            }
            // Ô phía dưới đường ngang
            if (row < rows && checkBox(row, col)) {
                boxes[row][col] = currentPlayer
                scoreThisTurn++
                scored = true
            }
        } else { // Đường dọc
            // Ô bên trái đường dọc
            if (col > 0 && checkBox(row, col - 1)) {
                boxes[row][col - 1] = currentPlayer
                scoreThisTurn++
                scored = true
            }
            // Ô bên phải đường dọc
            if (col < cols && checkBox(row, col)) {
                boxes[row][col] = currentPlayer
                scoreThisTurn++
                scored = true
            }
        }

        if (scored) {
            if (currentPlayer == 1) {
                player1Score += scoreThisTurn
            } else {
                player2Score += scoreThisTurn
            }
            // Cập nhật lại trạng thái để Compose nhận biết thay đổi
            boxes = boxes.copyOf()
        } else {
            // Chỉ chuyển lượt nếu không ghi điểm
            currentPlayer = if (currentPlayer == 1) 2 else 1
        }
        val totalBoxes = rows * cols
        val filledBoxes = player1Score + player2Score
        if (filledBoxes == totalBoxes) {
            showResultDialog = true
        }
    }

    LaunchedEffect(Unit) {
        playerSetupViewModel.onGameScreenReady()
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(Unit) {
            val activity = view.context as Activity
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            onDispose {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }
    BackHandler {
        onNavigateBack.invoke()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground)
    ){
        Column(
            modifier = Modifier
                .padding(12.dp)
                .border(
                    width = 3.dp,
                    color = ColorPlayer1,
                    shape = RoundedCornerShape(12.dp)
                )
                .fillMaxSize()
                .background(ColorBackground)
        )
        {
            TopActionBar(
                onBackClicked = { onNavigateBack.invoke() },
                onResetClicked = { resetGame() },
                onInfoClicked = { showHowToPlayDialog = true },
                currentPlayer = currentPlayer
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            )
            {
                // --- PLAYER 1 ---
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    PlayerCard(
                        name = player1Data.name,
                        score = player1Score,
                        isBlueBorder = true,
                        isActive = currentPlayer == 1,
                        imageAvatar = player1Data.avatar.source
                    )
                }

                // --- BOARD ---
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    val density = LocalDensity.current
                    val dotSizePx = with(density) { 14.dp.toPx() }
                    val squareSize = min(maxWidth.value, maxHeight.value)
                    val squareSizePx = with(density) { squareSize.dp.toPx() }

                    val contentWidthPx = (squareSizePx - dotSizePx * (cols + 1)) / cols
                    val contentHeightPx = contentWidthPx

                    GameBoard(
                        rows = rows,
                        cols = cols,
                        hLines = hLines,
                        vLines = vLines,
                        boxes = boxes,
                        currentPlayer = currentPlayer,
                        onLineClicked = ::onLineClicked,
                        dotSizePx = dotSizePx,
                        contentWidthPx = contentWidthPx,
                        contentHeightPx = contentHeightPx
                    )
                }

                // --- PLAYER 2 ---
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    PlayerCard(
                        name = player2Data.name,
                        score = player2Score,
                        isBlueBorder = false,
                        isActive = currentPlayer == 2,
                        imageAvatar = player2Data.avatar.source
                    )
                }
            }
        }
        if (showResultDialog) {
            GameResultDialog(
                player1Score = player1Score,
                player2Score = player2Score,
                onReplay = {
                    resetGame()
                    showResultDialog = false
                },
                onDismiss = {
                    showResultDialog = false
                }
            )
        }
        if (showHowToPlayDialog) {
            RolePlayDialog(onDismiss = { showHowToPlayDialog = false })
        }
    }

}
