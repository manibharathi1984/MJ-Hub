package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DimText
import com.example.ui.theme.InkCard
import com.example.ui.theme.InkLine
import com.example.ui.theme.mjClickable
import com.example.ui.theme.mjShape
import com.example.viewmodel.Screen

data class MjTab(val screen: Screen, val label: String, val icon: ImageVector, val color: Color)

/**
 * Floating bar. The selected tab blooms into a coloured pill with its label,
 * the icon bounces, and each tab has its own colour.
 */
@Composable
fun MjNavBar(
    tabs: List<MjTab>,
    isSelected: (MjTab) -> Boolean,
    onSelect: (MjTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = mjShape(28.dp, 8.dp)
    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(InkCard.copy(alpha = 0.96f))
                .border(1.dp, InkLine, shape)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab -> NavItem(tab, isSelected(tab), showLabel = true) { onSelect(tab) } }
        }
    }
}

/** Landscape version: a slim column of icons. */
@Composable
fun MjNavRail(
    tabs: List<MjTab>,
    isSelected: (MjTab) -> Boolean,
    onSelect: (MjTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        tabs.forEach { tab -> NavItem(tab, isSelected(tab), showLabel = false) { onSelect(tab) } }
    }
}

@Composable
private fun NavItem(tab: MjTab, selected: Boolean, showLabel: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(
        if (selected) tab.color.copy(alpha = 0.2f) else Color.Transparent,
        tween(260), label = "navBg"
    )
    val fg by animateColorAsState(if (selected) tab.color else DimText, tween(260), label = "navFg")
    val bounce by animateFloatAsState(
        targetValue = if (selected) 1.14f else 1f,
        animationSpec = spring(dampingRatio = 0.35f, stiffness = 380f),
        label = "navBounce"
    )
    Row(
        Modifier
            .mjClickable(pressedScale = 0.88f, onClick = onClick)
            .clip(mjShape(18.dp, 6.dp))
            .background(bg)
            .padding(horizontal = 14.dp, vertical = 11.dp)
            .animateContentSize(spring(dampingRatio = 0.8f, stiffness = 500f)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            tab.icon,
            contentDescription = tab.label,
            tint = fg,
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = bounce
                    scaleY = bounce
                }
        )
        if (showLabel) {
            AnimatedVisibility(
                visible = selected,
                enter = fadeIn(tween(220)) + expandHorizontally(),
                exit = fadeOut(tween(120)) + shrinkHorizontally()
            ) {
                Text(
                    tab.label,
                    color = fg,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}
