package com.invisibleguardian.wifi.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.invisibleguardian.wifi.data.model.RssiSample
import com.invisibleguardian.wifi.ui.theme.DarkBorder
import com.invisibleguardian.wifi.ui.theme.PrimaryTech
import com.invisibleguardian.wifi.ui.theme.SecondaryTech
import com.invisibleguardian.wifi.ui.theme.TextMuted
import com.invisibleguardian.wifi.ui.theme.TextSecondary

/**
 * A highly-customized, hardware-accelerated Compose Canvas line chart.
 * Renders both raw and smoothed RSSI readings side-by-side with gridlines and gradients.
 */
@Composable
fun LiveRssiChart(
    samples: List<RssiSample>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color(0xFF0F172A)) // dark navy background
            .padding(horizontal = 4.dp, vertical = 8.dp)
    ) {
        if (samples.isEmpty()) {
            Text(
                text = "NO SIGNAL DATA - PRESS START MONITORING",
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = TextMuted
                ),
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val minRssi = -100f
            val maxRssi = -30f
            val rssiRange = maxRssi - minRssi

            // Offset the graph start to the right to make room for Y-axis text
            val chartStartX = 90f

            // Create Paint for drawing text via native canvas
            val textPaint = Paint().apply {
                color = TextSecondary.toArgb()
                textSize = 9.dp.toPx()
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                isAntiAlias = true
            }

            // Draw Y-Axis gridlines & text labels
            val gridLines = listOf(-30, -40, -50, -60, -70, -80, -90, -100)
            gridLines.forEach { dbm ->
                val y = height - ((dbm - minRssi) / rssiRange) * height
                
                // Draw horizontal line
                drawLine(
                    color = DarkBorder.copy(alpha = 0.35f),
                    start = Offset(chartStartX, y),
                    end = Offset(width, y),
                    strokeWidth = 1.dp.toPx()
                )
                
                // Draw textual label on the left margin
                drawContext.canvas.nativeCanvas.drawText(
                    "$dbm dBm",
                    10f,
                    y + 4.dp.toPx(), // center vertically
                    textPaint
                )
            }

            if (samples.size >= 2) {
                val maxVisibleSamples = 60
                val xStep = (width - chartStartX) / (maxVisibleSamples - 1)

                val rawPath = Path()
                val smoothedPath = Path()
                val fillPath = Path()

                // Initial positions
                val firstSample = samples[0]
                val firstYRaw = height - (((firstSample.rssi.toFloat()).coerceIn(minRssi, maxRssi) - minRssi) / rssiRange) * height
                val firstYSmooth = height - (((firstSample.smoothedRssi.toFloat()).coerceIn(minRssi, maxRssi) - minRssi) / rssiRange) * height

                rawPath.moveTo(chartStartX, firstYRaw)
                smoothedPath.moveTo(chartStartX, firstYSmooth)
                
                fillPath.moveTo(chartStartX, height)
                fillPath.lineTo(chartStartX, firstYSmooth)

                // Build paths for all samples in the sliding window
                for (i in 1 until samples.size) {
                    val sample = samples[i]
                    val x = chartStartX + i * xStep
                    val yRaw = height - (((sample.rssi.toFloat()).coerceIn(minRssi, maxRssi) - minRssi) / rssiRange) * height
                    val ySmooth = height - (((sample.smoothedRssi.toFloat()).coerceIn(minRssi, maxRssi) - minRssi) / rssiRange) * height

                    rawPath.lineTo(x, yRaw)
                    smoothedPath.lineTo(x, ySmooth)
                    fillPath.lineTo(x, ySmooth)

                    if (i == samples.lastIndex) {
                        fillPath.lineTo(x, height)
                    }
                }
                fillPath.close()

                // 1. Draw raw RSSI path (faint helper line showing noise)
                drawPath(
                    path = rawPath,
                    color = SecondaryTech.copy(alpha = 0.25f),
                    style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
                )

                // 2. Draw gradient fill under the smoothed line
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            PrimaryTech.copy(alpha = 0.20f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = height
                    )
                )

                // 3. Draw smoothed RSSI path (neon cyan primary indicator)
                drawPath(
                    path = smoothedPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(SecondaryTech, PrimaryTech)
                    ),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )

                // 4. Draw glowing circular tracking point at the latest reading
                val latestX = chartStartX + (samples.size - 1) * xStep
                val latestYSmooth = height - (((samples.last().smoothedRssi.toFloat()).coerceIn(minRssi, maxRssi) - minRssi) / rssiRange) * height
                
                drawCircle(
                    color = PrimaryTech.copy(alpha = 0.4f),
                    radius = 8.dp.toPx(),
                    center = Offset(latestX, latestYSmooth)
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.dp.toPx(),
                    center = Offset(latestX, latestYSmooth)
                )
            }
        }
    }
}
