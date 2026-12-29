package com.shoppinglist.app.ui.theme

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import org.intellij.lang.annotations.Language

@Language("AGSL")
private const val LIQUID_GLASS_LENS_SHADER = """
uniform shader content;
uniform float2 resolution;
uniform float cornerRadius;
uniform float refractionStrength;
uniform float chromaticAberration;
uniform float blurRadius;

float roundedBoxSDF(float2 p, float2 b, float r) {
    float2 q = abs(p) - b + float2(r);
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

half4 sampleBlurred(float2 coord, float radius) {
    half4 c = content.eval(coord) * 0.28;
    float r1 = radius * 0.5;
    float r2 = radius;
    c += content.eval(coord + float2(r1, r1)) * 0.10;
    c += content.eval(coord + float2(-r1, r1)) * 0.10;
    c += content.eval(coord + float2(r1, -r1)) * 0.10;
    c += content.eval(coord + float2(-r1, -r1)) * 0.10;
    c += content.eval(coord + float2(r2, 0.0)) * 0.08;
    c += content.eval(coord + float2(-r2, 0.0)) * 0.08;
    c += content.eval(coord + float2(0.0, r2)) * 0.08;
    c += content.eval(coord + float2(0.0, -r2)) * 0.08;
    return c;
}

half4 main(float2 fragCoord) {
    float2 halfSize = max(resolution * 0.5, float2(1.0));
    float r = min(cornerRadius, min(halfSize.x, halfSize.y));
    float2 centered = fragCoord - halfSize;
    float dist = roundedBoxSDF(centered, halfSize, r);

    float eps = 1.5;
    float dx = roundedBoxSDF(centered + float2(eps, 0.0), halfSize, r) - dist;
    float dy = roundedBoxSDF(centered + float2(0.0, eps), halfSize, r) - dist;
    float2 normal = normalize(float2(dx, dy) + float2(0.0001));

    float rimWidth = min(26.0, min(halfSize.x, halfSize.y) * 0.55);
    float rim = smoothstep(-rimWidth, 0.0, dist);
    float bend = rim * rim * refractionStrength;
    float2 refractedCoord = clamp(fragCoord - normal * bend, float2(0.0), resolution);

    float chroma = rim * chromaticAberration;
    half4 baseColor = sampleBlurred(refractedCoord, blurRadius);
    if (chroma > 0.2) {
        half rChan = content.eval(clamp(refractedCoord + normal * chroma, float2(0.0), resolution)).r;
        half bChan = content.eval(clamp(refractedCoord - normal * chroma, float2(0.0), resolution)).b;
        baseColor.r = mix(baseColor.r, rChan, 0.55);
        baseColor.b = mix(baseColor.b, bChan, 0.55);
    }
    return baseColor;
}
"""

@Stable
class LiquidBackdropState internal constructor(
    val layer: GraphicsLayer
) {
    var coordinates: LayoutCoordinates? by mutableStateOf(null)
}

@Composable
fun rememberLiquidBackdropState(): LiquidBackdropState {
    val layer = rememberGraphicsLayer()
    return remember(layer) { LiquidBackdropState(layer) }
}

/**
 * Captures the content drawn inside this modifier so floating [LiquidGlassSurface]
 * elements above it can blur and refract the live backdrop.
 */
fun Modifier.liquidBackdropSource(state: LiquidBackdropState): Modifier = this
    .onGloballyPositioned { state.coordinates = it }
    .drawWithContent {
        state.layer.record {
            this@drawWithContent.drawContent()
        }
        drawLayer(state.layer)
    }

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun createLensRenderEffect(
    size: IntSize,
    cornerRadiusPx: Float,
    refractionPx: Float,
    chromaticPx: Float,
    blurPx: Float
): androidx.compose.ui.graphics.RenderEffect? {
    if (size.width <= 0 || size.height <= 0) return null
    return runCatching {
        val shader = RuntimeShader(LIQUID_GLASS_LENS_SHADER)
        shader.setFloatUniform("resolution", size.width.toFloat(), size.height.toFloat())
        shader.setFloatUniform("cornerRadius", cornerRadiusPx)
        shader.setFloatUniform("refractionStrength", refractionPx)
        shader.setFloatUniform("chromaticAberration", chromaticPx)
        shader.setFloatUniform("blurRadius", blurPx)
        RenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect()
    }.getOrNull()
}

/**
 * Translucent iOS-style Liquid Glass container with live backdrop blur/lens refraction
 * (AGSL RuntimeShader on Android 13+, RenderEffect blur on Android 12, translucent fallback below)
 * and a crisp specular rim highlight.
 */
@Composable
fun LiquidGlassSurface(
    backdropState: LiquidBackdropState,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(50),
    cornerRadiusDp: Dp = 24.dp,
    tintColor: Color? = null,
    refractionDp: Dp = 14.dp,
    blurDp: Dp = 10.dp,
    borderWidth: Dp = 1.25.dp,
    onClick: (() -> Unit)? = null,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val density = LocalDensity.current
    var surfaceCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var surfaceSize by remember { mutableStateOf(IntSize.Zero) }

    val cornerPx = with(density) { cornerRadiusDp.toPx() }
    val refractionPx = with(density) { refractionDp.toPx() }
    val blurPx = with(density) { blurDp.toPx() }
    val chromaticPx = with(density) { 2.dp.toPx() }

    val renderEffect = remember(surfaceSize, cornerPx, refractionPx, blurPx) {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                createLensRenderEffect(
                    size = surfaceSize,
                    cornerRadiusPx = cornerPx,
                    refractionPx = refractionPx,
                    chromaticPx = chromaticPx,
                    blurPx = blurPx
                )
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0f -> {
                RenderEffect.createBlurEffect(
                    blurPx,
                    blurPx,
                    Shader.TileMode.CLAMP
                ).asComposeRenderEffect()
            }
            else -> null
        }
    }

    val resolvedTint = tintColor ?: if (isDark) {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.56f)
    } else {
        Color.White.copy(alpha = 0.54f)
    }

    val specularRimBrush = remember(isDark) {
        if (isDark) {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.42f),
                    Color.White.copy(alpha = 0.12f),
                    Color.White.copy(alpha = 0.24f)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.92f),
                    Color.White.copy(alpha = 0.35f),
                    Color.White.copy(alpha = 0.72f)
                )
            )
        }
    }

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .clip(shape)
            .onGloballyPositioned { coords ->
                surfaceCoordinates = coords
                surfaceSize = coords.size
            }
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(),
                        role = Role.Button,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = contentAlignment
    ) {
        // Live blurred & lens-refracted backdrop layer.
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    this.renderEffect = renderEffect
                }
                .drawBehind {
                    val container = backdropState.coordinates
                    val self = surfaceCoordinates
                    if (container != null && self != null && container.isAttached && self.isAttached) {
                        val offset = self.localToRoot(Offset.Zero) - container.localToRoot(Offset.Zero)
                        translate(left = -offset.x, top = -offset.y) {
                            drawLayer(backdropState.layer)
                        }
                    }
                }
        )

        // Translucent glass tint + specular rim border.
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(resolvedTint, shape)
                .border(borderWidth, specularRimBrush, shape)
        )

        content()
    }
}
