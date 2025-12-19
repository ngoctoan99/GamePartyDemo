package com.example.gamemultiplayerdemo.component
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandIn
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.gamemultiplayerdemo.R
import com.example.gamemultiplayerdemo.helper.SoundFxController
import com.example.gamemultiplayerdemo.ui.theme.ColorPlayer1
import com.example.gamemultiplayerdemo.ui.theme.ColorPlayer2
import kotlinx.coroutines.delay
import kotlin.math.abs


data class DotInfo(val center: Offset, val row: Int, val col: Int)
data class ShimmerEffect(val isHorizontal: Boolean, val row: Int, val col: Int, val playerId: Int)

@Composable
fun GameBoard(
    rows: Int,
    cols: Int,
    hLines: Array<IntArray>,
    vLines: Array<IntArray>,
    boxes: Array<IntArray>,
    currentPlayer: Int,
    onLineClicked: (Boolean, Int, Int) -> Unit,
    dotSizePx: Float,
    contentWidthPx: Float,
    contentHeightPx: Float
) {
    val lineWidthPx = with(LocalDensity.current) { 1.dp.toPx() }
    val boldLineWidthPx = with(LocalDensity.current) { 10.dp.toPx() }

    var previewLine by remember { mutableStateOf<Pair<Offset, Offset>?>(null) }
    var draggingDot by remember { mutableStateOf<DotInfo?>(null) }
    var shimmerEffect by remember { mutableStateOf<ShimmerEffect?>(null) }
    val paddingPx = with(LocalDensity.current) { 8.dp.toPx() }
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val dotPositions = remember(rows, cols, dotSizePx, contentWidthPx, contentHeightPx) {
        val cellWidthPx = contentWidthPx + dotSizePx
        val cellHeightPx = contentHeightPx + dotSizePx

        List(rows + 1) { r ->
            List(cols + 1) { c ->
                DotInfo(
                    center = Offset(
                        x = c * cellWidthPx + dotSizePx / 2,
                        y = r * cellHeightPx + dotSizePx / 2
                    ),
                    row = r,
                    col = c
                )
            }
        }
    }

    LaunchedEffect(shimmerEffect) {
        if (shimmerEffect != null) {
            delay(700)
            shimmerEffect = null
        }
    }
    LaunchedEffect(Unit) {
        SoundFxController.preload(context, listOf(
            R.raw.correct_answer,
            R.raw.item_pick
        ))
    }
    var previousBoxesState by remember { mutableStateOf(boxes.copyOf().map { it.copyOf() }) }

    LaunchedEffect(boxes.contentDeepHashCode()) {
        var newBoxCompleted = false
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (previousBoxesState.getOrNull(r)?.getOrNull(c) == 0 && boxes[r][c] != 0) {
                    newBoxCompleted = true
                    break
                }
            }
            if (newBoxCompleted) break
        }

        if (newBoxCompleted) {
            SoundFxController.play(context, R.raw.correct_answer)
        }
    }

    val dragModifier = Modifier.pointerInput(dotPositions) {
        awaitEachGesture {
            val down: PointerInputChange = awaitFirstDown()
            val touchRadius = dotSizePx * 3.0f
            val closestDot = dotPositions.flatten().minByOrNull { dot ->
                (dot.center - down.position).getDistance()
            }

            if (closestDot != null && (closestDot.center - down.position).getDistance() < touchRadius) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                draggingDot = closestDot
                var isDragConsumed = false
                while (!isDragConsumed) {
                    val event = awaitPointerEvent()
                    val dragEvent = event.changes.first()

                    if (dragEvent.pressed) {
                        draggingDot?.let { startDot ->
                            previewLine = Pair(startDot.center, dragEvent.position)
                        }
                    } else {
                        isDragConsumed = true
                        draggingDot?.let { startDot ->
                            previewLine?.let { line ->
                                val endPos = line.second
                                val closestEndDot = dotPositions.flatten().minByOrNull { dot ->
                                    (dot.center - endPos).getDistance()
                                }
                                if (closestEndDot != null && closestEndDot != startDot && (closestEndDot.center - endPos).getDistance() < touchRadius) {
                                    val startR = startDot.row
                                    val startC = startDot.col
                                    val endR = closestEndDot.row
                                    val endC = closestEndDot.col
                                    val isHorizontalDrag = startR == endR && abs(startC - endC) == 1
                                    val isVerticalDrag = startC == endC && abs(startR - endR) == 1
                                    if (isHorizontalDrag) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        val col = minOf(startC, endC)
                                        shimmerEffect = ShimmerEffect(true, startR, col, currentPlayer)
                                        SoundFxController.play(context, R.raw.item_pick)
                                        onLineClicked(true, startR, col)
                                    } else if (isVerticalDrag) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        val row = minOf(startR, endR)
                                        shimmerEffect = ShimmerEffect(false, row, startC, currentPlayer)
                                        SoundFxController.play(context, R.raw.item_pick)
                                        onLineClicked(false, row, startC)
                                    }
                                }
                            }
                        }
                        draggingDot = null
                        previewLine = null
                    }
                }
            }
        }
    }

    Box(
        modifier = dragModifier.drawWithContent {
            drawContent()
            previewLine?.let { (start, end) ->
                val previewColor = if (currentPlayer == 1) ColorPlayer1 else ColorPlayer2
                drawLine(
                    color = previewColor.copy(alpha = 0.8f),
                    start = start,
                    end = end,
                    strokeWidth = boldLineWidthPx,
                    cap = StrokeCap.Round
                )
            }
        }
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val density = LocalDensity.current
            for (row in 0..rows) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (col in 0..cols) {
                        Dot(dotSize = with(density) { dotSizePx.toDp() })
                        if (col < cols) {
                            val isSelected = hLines[row][col] != 0
                            val currentHeightPx = if (isSelected) boldLineWidthPx else lineWidthPx
                            val currentContentWidth = if (isSelected) contentWidthPx else (contentWidthPx - paddingPx * 2)
                            val showShimmer = shimmerEffect?.isHorizontal == true && shimmerEffect?.row == row && shimmerEffect?.col == col
                            HorizontalLine(
                                player = hLines[row][col],
                                lineWidth = with(density) { (currentContentWidth).toDp() },
                                totalWidth = with(density) { contentWidthPx.toDp() },
                                height = with(density) { currentHeightPx.toDp() },
                                showShimmer = showShimmer,
                                shimmerColor = if(hLines[row][col] == 1) ColorPlayer1 else ColorPlayer2
                            )
                        }
                    }
                }
                if (row < rows) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        for (col in 0..cols) {
                            val isSelected = vLines[row][col] != 0
                            val currentWidthPx = if (isSelected) boldLineWidthPx else lineWidthPx
                            val currentContentHeight = if (isSelected) contentHeightPx else (contentHeightPx - paddingPx * 2)
                            val showShimmer = shimmerEffect?.isHorizontal == false && shimmerEffect?.row == row && shimmerEffect?.col == col
                            VerticalLine(
                                player = vLines[row][col],
                                lineWidth = with(density) { currentWidthPx.toDp() },
                                totalWidth = with(density) { dotSizePx.toDp() },
                                height = with(density) { (currentContentHeight).toDp() },
                                showShimmer = showShimmer,
                                shimmerColor = if(vLines[row][col]== 1) ColorPlayer1 else ColorPlayer2
                            )
                            if (col < cols) {
                                BoxContent(
                                    player = boxes[row][col],
                                    size = with(density) { contentWidthPx.toDp() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Dot(dotSize: Dp) {
    Box(
        modifier = Modifier
            .size(dotSize)
            .clip(CircleShape)
            .background(Color.White)
    )
}

@Composable
fun HorizontalLine(
    player: Int,
    lineWidth: Dp,
    totalWidth: Dp,
    height: Dp,
    showShimmer: Boolean = false,
    shimmerColor: Color = ColorPlayer1
) {
    val color = when (player) {
        1 -> ColorPlayer1
        2 -> ColorPlayer2
        else -> Color.White
    }

    val shimmerAlpha by animateFloatAsState(
        targetValue = if (showShimmer) 1f else 0f,
        animationSpec = tween(durationMillis = 1200),
        label = "ShimmerAlpha"
    )

    val shimmerScale by animateFloatAsState(
        targetValue = if (showShimmer) 1.5f else 1f,
        animationSpec = tween(durationMillis = 1200),
        label = "ShimmerScale"
    )

    val animatedLineWidth by animateDpAsState(
        targetValue = if (player != 0) lineWidth else 0.dp,
        animationSpec = tween(durationMillis = 200),
        label = "HorizontalLineWidth"
    )

    Box(
        modifier = Modifier
            .width(totalWidth)
            .height(height),
        contentAlignment = Alignment.Center
    ) {
        if (showShimmer) {
            Box(
                modifier = Modifier
                    .width(if (player == 0) lineWidth else animatedLineWidth)
                    .height(height)
                    .scale(shimmerScale)
                    .background(shimmerColor.copy(alpha = 0.6f * shimmerAlpha))
                    .shadow(elevation = 8.dp * shimmerScale)
            )
        }
        Box(
            modifier = Modifier
                .width(if (player == 0) lineWidth else animatedLineWidth)
                .height(height)
                .background(color)
        )
    }
}

@Composable
fun VerticalLine(
    player: Int,
    lineWidth: Dp,
    totalWidth: Dp,
    height: Dp,
    showShimmer: Boolean = false,
    shimmerColor: Color = ColorPlayer1
) {
    val color = when (player) {
        1 -> ColorPlayer1
        2 -> ColorPlayer2
        else -> Color.White
    }

    val shimmerAlpha by animateFloatAsState(
        targetValue = if (showShimmer) 1f else 0f,
        animationSpec = tween(durationMillis = 1200),
        label = "ShimmerAlpha"
    )

    val shimmerScale by animateFloatAsState(
        targetValue = if (showShimmer) 1.5f else 1f,
        animationSpec = tween(durationMillis = 1200),
        label = "ShimmerScale"
    )

    val animatedLineHeight by animateDpAsState(
        targetValue = if (player != 0) height else 0.dp,
        animationSpec = tween(durationMillis = 200),
        label = "VerticalLineHeight"
    )

    Box(
        modifier = Modifier
            .width(totalWidth)
            .height(height),
        contentAlignment = Alignment.Center
    ) {
        if (showShimmer) {
            Box(
                modifier = Modifier
                    .width(lineWidth)
                    .height(if (player == 0) height else animatedLineHeight)
                    .scale(shimmerScale)
                    .background(shimmerColor.copy(alpha = 0.6f * shimmerAlpha))
                    .shadow(elevation = 8.dp * shimmerScale)
            )
        }
        Box(
            modifier = Modifier
                .width(lineWidth)
                .height(if (player == 0) height else animatedLineHeight)
                .background(color)
        )
    }
}


@Composable
fun BoxContent(player: Int, size: Dp) {
    val backgroundColor = when (player) {
        1 -> ColorPlayer1.copy(alpha = 0.4f)
        2 -> ColorPlayer2.copy(alpha = 0.4f)
        else -> Color.Transparent
    }

    val scale by animateFloatAsState(
        targetValue = if (player != 0) 1f else 0.3f,
        animationSpec = tween(durationMillis = 300, easing = LinearOutSlowInEasing),
        label = "BoxScale"
    )
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = player != 0,
            enter = fadeIn(animationSpec = tween(200, delayMillis = 150)) +
                    expandIn(animationSpec = tween(200, delayMillis = 150))
        ) {
            Box(
                modifier = Modifier
                    .scale(scale)
                    .size(size)
                    .background(backgroundColor)
            )
        }
    }
}