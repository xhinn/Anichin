package com.animekit.app.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

@Composable
private fun Modifier.denyut(sudut: Int = 12): Modifier {
    val alfa by rememberInfiniteTransition(label = "denyut").animateFloat(
        1f, 0.45f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "alfa")
    return graphicsLayer { alpha = alfa }.clip(RoundedCornerShape(sudut.dp)).background(KremGelap)
}

@Composable
fun KerangkaBeranda() {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(Modifier.width(140.dp).height(32.dp).denyut())
        Box(Modifier.fillMaxWidth().height(220.dp).denyut(22))
        repeat(2) {
            Box(Modifier.width(120.dp).height(20.dp).denyut())
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                repeat(3) { Box(Modifier.weight(1f).height(160.dp).denyut()) }
            }
        }
    }
}

@Composable
fun KerangkaJadwal() {
    Column(Modifier.padding(20.dp, 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(5) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.size(52.dp, 74.dp).denyut(10))
                Column(Modifier.weight(1f).padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.fillMaxWidth(0.8f).height(14.dp).denyut(6))
                    Box(Modifier.width(80.dp).height(12.dp).denyut(6))
                }
            }
        }
    }
}
