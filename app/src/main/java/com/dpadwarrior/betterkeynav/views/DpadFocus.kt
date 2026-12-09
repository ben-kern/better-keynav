package com.dpadwarrior.betterkeynav.views

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp

/** Outline width on a focused stop: wide enough to read at a glance on a small screen. */
private val FocusOutlineWidth = 3.dp

/**
 * A stronger D-pad focus indicator than the platform default (which several OEM skins suppress
 * outright - the same reason the focus-highlight overlay exists), for standalone controls such
 * as buttons: see [dpadFocusContainer]. The 4dp padding is constant whether focused or not, so
 * focus never shifts layout.
 */
fun Modifier.dpadFocusHighlight(shape: Shape = RoundedCornerShape(percent = 50)): Modifier =
    dpadFocusContainer(restShape = shape, focusedShape = shape).padding(4.dp)

/**
 * The shared focus treatment for every D-pad focus stop. Focus is never shown by shape or
 * color alone: the focused stop morphs from [restShape] to [focusedShape], fills with a tonal
 * color, and always gets a 3dp primary outline (well over 3:1 against the surface). The outline
 * appears on the very frame focus arrives; only the shape and fill animate, with the theme's
 * fast spring, and they snap when the system animator duration scale is 0. Everything is drawn
 * behind the content, so the stop's size never changes.
 *
 * [containerColor] is the resting background (e.g. surfaceContainer for a settings row, or
 * transparent for a control that draws its own).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun Modifier.dpadFocusContainer(
    restShape: Shape,
    focusedShape: Shape,
    containerColor: Color = Color.Transparent
): Modifier = composed {
    var focused by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    val animate = animationsEnabled()
    val spatialSpec: AnimationSpec<Float> =
        if (animate) MaterialTheme.motionScheme.fastSpatialSpec() else snap()
    LaunchedEffect(focused, animate) {
        progress.animateTo(if (focused) 1f else 0f, spatialSpec)
    }
    val fillColor = MaterialTheme.colorScheme.secondaryContainer
    val outlineColor = MaterialTheme.colorScheme.primary

    // Clipping to the morphing shape keeps the ripple and the clickable's own focus layer inside
    // it. The layer block reads the animation, so it re-runs every frame of the morph.
    graphicsLayer {
        shape = MorphedShape(restShape, focusedShape, progress.value)
        clip = true
    }
        .onFocusChanged { focused = it.isFocused }
        .drawBehind {
            val t = progress.value
            val outline = morphedRoundRect(restShape, focusedShape, t, size, this)
            val background = lerp(containerColor, fillColor, t)
            if (background.alpha > 0f) drawPath(Path().apply { addRoundRect(outline) }, background)
            if (focused) {
                val inset = FocusOutlineWidth.toPx() / 2
                val stroke = RoundRect(
                    left = inset,
                    top = inset,
                    right = size.width - inset,
                    bottom = size.height - inset,
                    topLeftCornerRadius = outline.topLeftCornerRadius.shrink(inset),
                    topRightCornerRadius = outline.topRightCornerRadius.shrink(inset),
                    bottomRightCornerRadius = outline.bottomRightCornerRadius.shrink(inset),
                    bottomLeftCornerRadius = outline.bottomLeftCornerRadius.shrink(inset)
                )
                drawPath(Path().apply { addRoundRect(stroke) }, outlineColor, style = Stroke(FocusOutlineWidth.toPx()))
            }
        }
}

/** [from] morphed [t] of the way to [to] - see [morphedRoundRect]. */
private class MorphedShape(private val from: Shape, private val to: Shape, private val t: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Rounded(morphedRoundRect(from, to, t, size, density))
}

/** False when the user turned animations off (animator duration scale 0). */
@Composable
fun animationsEnabled(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember(resolver) {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
    }
}

/**
 * The rounded rect [t] of the way from [from] to [to]. Corner-based shapes (rounded corners, as
 * every list and button shape here is) interpolate per corner; anything else switches halfway.
 */
private fun morphedRoundRect(from: Shape, to: Shape, t: Float, size: Size, density: Density): RoundRect {
    fun corners(shape: Shape): FloatArray? = (shape as? CornerBasedShape)?.let {
        floatArrayOf(
            it.topStart.toPx(size, density),
            it.topEnd.toPx(size, density),
            it.bottomEnd.toPx(size, density),
            it.bottomStart.toPx(size, density)
        )
    }
    val a = corners(from) ?: corners(to) ?: FloatArray(4)
    val b = corners(to) ?: a
    val maxRadius = minOf(size.width, size.height) / 2
    fun r(i: Int) = CornerRadius(lerp(a[i], b[i], t).coerceAtMost(maxRadius))
    return RoundRect(
        left = 0f,
        top = 0f,
        right = size.width,
        bottom = size.height,
        topLeftCornerRadius = r(0),
        topRightCornerRadius = r(1),
        bottomRightCornerRadius = r(2),
        bottomLeftCornerRadius = r(3)
    )
}

private fun CornerRadius.shrink(by: Float) = CornerRadius((x - by).coerceAtLeast(0f), (y - by).coerceAtLeast(0f))
