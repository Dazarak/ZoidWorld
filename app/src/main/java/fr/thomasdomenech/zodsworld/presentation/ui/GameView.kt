package fr.thomasdomenech.zodsworld.presentation

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import fr.thomasdomenech.zodsworld.R
import fr.thomasdomenech.zodsworld.presentation.engine.World
import fr.thomasdomenech.zodsworld.presentation.model.Zoid
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameView() {
    var world by remember { mutableStateOf<World?>(null) }
    var tickCount by remember { mutableStateOf(0) }
    var canvasSize by remember { mutableStateOf<Size?>(null) }
    var isWorldInitialized by remember { mutableStateOf(false) }
    val nombreDeZoid = 10

    // Load the image properly
    val context = LocalContext.current
    val meatImage = remember {
        BitmapFactory.decodeResource(context.resources, R.drawable.meat).asImageBitmap()
    }

    // World initialization
    LaunchedEffect(canvasSize) {
        canvasSize?.let { size ->
            if (!isWorldInitialized) {
                val w = World()
                w.init(size.width, size.height)
                repeat(nombreDeZoid) {
                    w.spawnZoid(Zoid.random())
                }
                world = w
                isWorldInitialized = true
            }
        }
    }

    // Game loop
    val worldState = rememberUpdatedState(world)
    LaunchedEffect(tickCount) {
        if (isWorldInitialized) {
            delay(50)
            worldState.value?.tick(tickCount)
            tickCount++
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        if (canvasSize == null) {
            canvasSize = size
        }

        val groundTop = size.height / 3
        val maxY = size.height
        val maxX = size.width

        // Draw sky
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF00bdef), Color(0xFF41aee9), Color(0xFFc6f5ff)),
                startY = 0f,
                endY = groundTop
            ),
            size = Size(size.width, groundTop)
        )

        // Draw ground
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF00cc00), Color(0xFF4b9d29)),
                startX = 0f,
                endX = size.width
            ),
            topLeft = Offset(0f, groundTop),
            size = Size(size.width, maxY - groundTop)
        )

        // Draw food
        world?.foods?.forEach { food ->
            val imageSize = 24f
            drawImage(
                image = meatImage,
                dstSize = IntSize(imageSize.toInt(), imageSize.toInt()),
                dstOffset = IntOffset(
                    (food.positionX - imageSize / 2).toInt(),
                    (food.positionY - imageSize / 2).toInt()
                )
            )
        }

        // Draw zoids
        world?.zoids?.sortedBy {
            val triangleSize = 15f * it.genes.shapeRatio
            it.positionY + triangleSize
        }?.forEach { zoid ->
            val triangleSize = 15f * zoid.genes.shapeRatio
            val path = Path().apply {
                val centerX = zoid.positionX
                val centerY = zoid.positionY
                val angleStep = (2f * Math.PI / 3f).toFloat()
                var angle = -Math.PI.toFloat() / 2f

                moveTo(
                    centerX + triangleSize * cos(angle),
                    centerY + triangleSize * sin(angle)
                )
                for (i in 1..3) {
                    angle += angleStep
                    lineTo(
                        centerX + triangleSize * cos(angle),
                        centerY + triangleSize * sin(angle)
                    )
                }
                close()
            }

            val fillColor = Color.hsv(zoid.genes.colorHue, 0.6f, 0.9f)
            drawPath(path, fillColor)
            drawPath(path, fillColor, style = Stroke(4f * zoid.genes.shapeRatio, join = StrokeJoin.Round))

            // Draw eyes
            val eyeYOffset = triangleSize * 0.3f
            val eyeXOffset = triangleSize * 0.2f
            val eyeSize = triangleSize * 0.12f
            drawCircle(Color.Black, eyeSize, Offset(zoid.positionX - eyeXOffset, zoid.positionY - eyeYOffset))
            drawCircle(Color.Black, eyeSize, Offset(zoid.positionX + eyeXOffset, zoid.positionY - eyeYOffset))
        }
    }
}