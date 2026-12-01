package app.dadsidekick.ui

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.dadsidekick.logic.Face
import app.dadsidekick.logic.Person

/** Face parts in a 100 x 100 box, the same drawings as the prototype. */
private class FaceSpec(
    val eyes: String, val eyeWidth: Float, val mouth: String, val brows: String = "",
    val extra: String = "", val blush: Float = 0f, val sweat: Boolean = false, val tears: Boolean = false,
)

private val FACES = mapOf(
    Face.HAPPY to FaceSpec("M35 54 Q40 48 45 54 M55 54 Q60 48 65 54", 3f, "M40 66 Q50 76 60 66", blush = 0.8f),
    Face.TIRED to FaceSpec("M35 54 L45 54 M55 54 L65 54", 3f, "M46 68 Q50 63 54 68 Q50 73 46 68 Z", extra = "M35 59 Q40 62 45 59 M55 59 Q60 62 65 59", blush = 0.2f),
    Face.WORRIED to FaceSpec("M40 53 L40 54 M60 53 L60 54", 7f, "M41 70 Q45 67 50 70 Q55 73 59 70", brows = "M34 46 L44 43 M66 46 L56 43", sweat = true),
    Face.OVERWHELMED to FaceSpec("M40 53 L40 54 M60 53 L60 54", 10f, "M38 71 Q44 66 50 71 Q56 76 62 71", brows = "M34 43 L44 45 M66 43 L56 45", sweat = true),
    Face.IRRITABLE to FaceSpec("M37 54 L43 54 M57 54 L63 54", 4f, "M42 70 Q50 66 58 70", brows = "M33 45 L45 49 M67 45 L55 49", extra = "M74 28 L78 22 M80 32 L86 29"),
    Face.HUNGRY to FaceSpec("M40 53 L40 54 M60 53 L60 54", 8f, "M45 68 Q50 61 55 68 Q50 76 45 68 Z", brows = "M35 45 L44 44 M65 45 L56 44", extra = "M54 74 Q56 78 54 81", blush = 0.4f),
    Face.SLEEPY to FaceSpec("M35 53 Q40 57 45 53 M55 53 Q60 57 65 53", 3f, "M47 69 Q50 71 53 69", extra = "M70 30 L77 30 L70 37 L77 37 M80 20 L85 20 L80 25 L85 25", blush = 0.5f),
    Face.CRANKY to FaceSpec("M35 52 L44 55 M65 52 L56 55", 3f, "M42 69 Q50 61 58 69 Q50 77 42 69 Z", brows = "M33 46 L44 49 M67 46 L56 49", tears = true),
)

private class Look(val skin: Color, val hair: Color, val faceRadius: Float, val hairBack: String, val hairFront: String, val beard: String)

// Simple, original characters. Hair styles only tell the three apart.
private val LOOKS = mapOf(
    Person.DOER to Look(Color(0xFFE9C2A0), Color(0xFF3E3330), 30f, "",
        "M23 50 Q22 24 50 23 Q78 24 77 50 Q72 37 50 36 Q28 37 23 50 Z",
        "M28 64 Q34 86 50 87 Q66 86 72 64 Q64 78 50 79 Q36 78 28 64 Z"),
    Person.PLANNER to Look(Color(0xFFF6D3B8), Color(0xFF7A4B3A), 30f,
        "M18 60 Q16 20 50 18 Q84 20 82 60 L84 88 Q74 80 72 62 L28 62 Q26 80 16 88 Z",
        "M22 52 Q24 24 50 24 Q76 24 78 52 Q70 38 56 36 Q44 42 22 52 Z", ""),
    Person.BABY to Look(Color(0xFFFBDCC6), Color(0xFFC99A6B), 33f, "", "M46 25 Q50 12 59 21 Q53 19 51 27 Z", ""),
)

private val SWEAT = "M76 34 Q81 41 76 44 Q71 41 76 34 Z"
private val TEARS = "M39 58 Q42 63 39 65 Q36 63 39 58 Z M61 58 Q64 63 61 65 Q58 63 61 58 Z"
private val InkLine = Color(0xFF3A2E2A)
private val Blush = Color(0xFFF4A3B5)
private val Drop = Color(0xFF8FC3EF)

private fun path(d: String): Path? = if (d.isBlank()) null else PathParser().parsePathString(d).toPath()

@Composable
fun AvatarFace(person: Person, face: Face, name: String, size: Dp = 84.dp, modifier: Modifier = Modifier) {
    val look = LOOKS.getValue(person)
    val spec = FACES.getValue(face)
    val paths = remember(person, face) {
        object {
            val hairBack = path(look.hairBack)
            val hairFront = path(look.hairFront)
            val beard = path(look.beard)
            val brows = path(spec.brows)
            val eyes = path(spec.eyes)
            val mouth = path(spec.mouth)
            val extra = path(spec.extra)
            val sweat = path(SWEAT)
            val tears = path(TEARS)
        }
    }

    // Small, gentle motion; none at all when the phone's animations are switched off.
    val context = LocalContext.current
    val motionOn = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
    val transition = rememberInfiniteTransition(label = "avatar")
    val hop by transition.animateFloat(
        0f, -5f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "hop",
    )
    val wiggle by transition.animateFloat(
        0f, 0f,
        infiniteRepeatable(keyframes {
            durationMillis = 2400
            0f at 0; -6f at 120; 6f at 240; -3f at 360; 0f at 480; 0f at 2400
        }),
        label = "wiggle",
    )
    val sway by transition.animateFloat(
        -3f, 3f, infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Reverse), label = "sway",
    )
    val (dy, rot) = when {
        !motionOn -> 0f to 0f
        face == Face.HAPPY || face == Face.HUNGRY -> hop to 0f
        face == Face.TIRED || face == Face.SLEEPY -> 0f to sway
        face == Face.WORRIED || face == Face.OVERWHELMED || face == Face.CRANKY -> 0f to wiggle
        else -> 0f to 0f
    }

    Canvas(
        modifier
            .size(size)
            .graphicsLayer { translationY = dy * density; rotationZ = rot }
            .semantics { contentDescription = "$name looks ${face.label.lowercase()}" },
    ) {
        val k = this.size.minDimension / 100f
        scale(k, pivot = Offset.Zero) {
            val line = { w: Float -> Stroke(width = w, cap = StrokeCap.Round, join = StrokeJoin.Round) }
            paths.hairBack?.let { drawPath(it, look.hair) }
            drawCircle(look.skin, radius = look.faceRadius, center = Offset(50f, 56f))
            paths.beard?.let { drawPath(it, look.hair, alpha = 0.45f) }
            paths.hairFront?.let { drawPath(it, look.hair) }
            if (spec.blush > 0f) {
                drawCircle(Blush, 5f, Offset(35f, 63f), alpha = spec.blush)
                drawCircle(Blush, 5f, Offset(65f, 63f), alpha = spec.blush)
            }
            paths.brows?.let { drawPath(it, InkLine, style = line(3f)) }
            paths.eyes?.let { drawPath(it, InkLine, style = line(spec.eyeWidth)) }
            paths.mouth?.let { drawPath(it, InkLine, style = line(3f)) }
            paths.extra?.let { drawPath(it, InkLine, alpha = 0.7f, style = line(2.5f)) }
            if (spec.sweat) paths.sweat?.let { drawPath(it, Drop) }
            if (spec.tears) paths.tears?.let { drawPath(it, Drop) }
        }
    }
}
