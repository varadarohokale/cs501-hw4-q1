package com.example.gyroscopeballgame

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GyroscopeBallGame()
        }
    }
}

@Composable
fun GyroscopeBallGame() {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

    // Accelerometer gives more intuitive tilt-style control for this assignment.
    val accelerometer = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }

    val listener = remember {
        object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event ?: return
                // event.values[0] = left/right tilt
                // event.values[1] = up/down tilt
                tiltX = -event.values[0]
                tiltY = event.values[1]
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
    }

    DisposableEffect(Unit) {
        sensorManager.registerListener(
            listener,
            accelerometer,
            SensorManager.SENSOR_DELAY_GAME
        )

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    var screenSize by remember { mutableStateOf(IntSize(0, 0)) }

    var ballX by remember { mutableFloatStateOf(150f) }
    var ballY by remember { mutableFloatStateOf(150f) }

    val ballRadius = 35f
    val speed = 6f

    val obstacles = remember(screenSize) {
        listOf(
            Rect(200f, 150f, 260f, 600f),
            Rect(400f, 0f, 460f, 450f),
            Rect(600f, 300f, 950f, 360f),
            Rect(100f, 750f, 700f, 810f)
        )
    }

    LaunchedEffect(tiltX, tiltY, screenSize) {
        while (true) {
            val nextX = ballX + tiltX * speed
            val nextY = ballY + tiltY * speed

            var candidateX = nextX
            var candidateY = nextY

            // Keep ball inside screen boundaries
            candidateX = candidateX.coerceIn(
                ballRadius,
                screenSize.width.toFloat() - ballRadius
            )
            candidateY = candidateY.coerceIn(
                ballRadius,
                screenSize.height.toFloat() - ballRadius
            )

            // Check collision with obstacles
            val futureBallBounds = Rect(
                candidateX - ballRadius,
                candidateY - ballRadius,
                candidateX + ballRadius,
                candidateY + ballRadius
            )

            val hitObstacle = obstacles.any { obstacle ->
                futureBallBounds.overlaps(obstacle)
            }

            if (!hitObstacle) {
                ballX = candidateX
                ballY = candidateY
            }

            delay(16L) 
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
    ) {
        screenSize = IntSize(size.width.toInt(), size.height.toInt())

        // Background
        drawRect(color = Color(0xFFF5F5F5))

        // Outer walls
        drawRect(
            color = Color.Black,
            topLeft = Offset(0f, 0f),
            size = size
        )

        // Inner playable area
        drawRect(
            color = Color.White,
            topLeft = Offset(10f, 10f),
            size = androidx.compose.ui.geometry.Size(
                size.width - 20f,
                size.height - 20f
            )
        )

        // Obstacles
        obstacles.forEach { obstacle ->
            drawRect(
                color = Color.DarkGray,
                topLeft = Offset(obstacle.left, obstacle.top),
                size = androidx.compose.ui.geometry.Size(
                    obstacle.width,
                    obstacle.height
                )
            )
        }

        // Ball
        drawCircle(
            color = Color.Red,
            radius = ballRadius,
            center = Offset(ballX, ballY)
        )
    }
}