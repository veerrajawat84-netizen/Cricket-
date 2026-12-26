package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.data.*
import kotlin.math.*
import kotlin.random.Random

object CricketPhysics {
    const val PITCH_LENGTH = 20.12f // meters between stumps
    const val GRAVITY = -14.8f // tuned slightly snappier for mobile broadcast feel
    const val CREASE_Z = 1.22f
    const val STUMP_WIDTH = 0.28f
    const val STUMP_HEIGHT = 0.78f

    fun buildFielders(preset: FieldPreset): List<FielderVisual> {
        val keeper = FielderVisual(id = 0, x = 0.0f, z = -3.8f, baseX = 0.0f, baseZ = -3.8f, isKeeper = true)
        val positions: List<Pair<Float, Float>> = when (preset) {
            FieldPreset.ATTACKING -> listOf(
                -2.6f to -1.5f,   // Slip
                -7.2f to 1.8f,    // Gully / Point
                -15f to 13f,      // Cover
                -14f to 26f,      // Mid-off
                11f to 28f,       // Mid-on
                16f to 12f,       // Mid-wicket
                8f to 1.2f,       // Square leg
                -30f to 42f,      // Long-off
                28f to 42f        // Long-on
            )
            FieldPreset.BALANCED -> listOf(
                -14f to 4f,       // Point
                -23f to 17f,      // Cover
                -13f to 31f,      // Mid-off
                13f to 31f,       // Mid-on
                24f to 15f,       // Mid-wicket
                16f to 2f,        // Square leg
                -36f to 46f,      // Long-off
                38f to 45f,       // Deep mid-wicket
                -40f to 16f       // Deep cover
            )
            FieldPreset.DEFENSIVE -> listOf(
                -28f to 5f,       // Deep point
                -44f to 24f,      // Deep cover
                -24f to 52f,      // Long-off
                24f to 52f,       // Long-on
                44f to 25f,       // Deep mid-wicket
                34f to 2f,        // Deep square leg
                -12f to 26f,      // Mid-off save 1
                12f to 26f,       // Mid-on save 1
                0f to -18f        // Fine leg
            )
        }
        return listOf(keeper) + positions.mapIndexed { i, (px, pz) ->
            FielderVisual(id = i + 1, x = px, z = pz, baseX = px, baseZ = pz)
        }
    }

    fun classifyLength(targetZ: Float): String = when {
        targetZ < 2.2f -> "YORKER"
        targetZ < 4.2f -> "FULL"
        targetZ < 6.8f -> "GOOD"
        targetZ < 9.2f -> "SHORT"
        else -> "BOUNCER"
    }

    data class TimingResult(val rating: TimingRating, val deltaMs: Int)

    fun evaluateTiming(
        ballZ: Float,
        shot: ShotType,
        batterSkillBonus: Float,
        footwork: Footwork = Footwork.FRONT,
        lengthLabel: String = "GOOD"
    ): TimingRating = evaluateTimingDetailed(ballZ, shot, batterSkillBonus, footwork, lengthLabel).rating

    fun evaluateTimingDetailed(
        ballZ: Float,
        shot: ShotType,
        batterSkillBonus: Float,
        footwork: Footwork = Footwork.FRONT,
        lengthLabel: String = "GOOD"
    ): TimingResult {
        val idealZ = if (footwork == Footwork.FRONT) 1.62f else 1.28f
        val dist = ballZ - idealZ
        val footMatchBoost = when {
            footwork == Footwork.FRONT && lengthLabel in listOf("YORKER", "FULL", "GOOD") -> 0.08f
            footwork == Footwork.BACK && lengthLabel in listOf("SHORT", "BOUNCER") -> 0.10f
            footwork == Footwork.FRONT && lengthLabel == "BOUNCER" -> -0.05f
            footwork == Footwork.BACK && lengthLabel == "YORKER" -> -0.06f
            else -> 0f
        }
        val perfectHalf = ((shot.timingWindow * 0.44f) + batterSkillBonus * 0.04f + footMatchBoost * 0.6f).coerceAtLeast(0.05f)
        val goodHalf = (shot.timingWindow * 1.18f + batterSkillBonus * 0.08f + footMatchBoost).coerceAtLeast(0.11f)
        val edgeHalf = shot.timingWindow * 2.15f
        val deltaMs = (dist * 46f).roundToInt().coerceIn(-220, 220)
        val rating = when {
            abs(dist) <= perfectHalf -> TimingRating.PERFECT
            abs(dist) <= goodHalf -> TimingRating.GOOD
            dist > goodHalf && dist <= edgeHalf -> TimingRating.EARLY
            dist < -goodHalf && dist >= -edgeHalf -> TimingRating.LATE
            else -> TimingRating.MISS
        }
        return TimingResult(rating, deltaMs)
    }

    fun computeShotVelocity(
        shot: ShotType,
        timing: TimingRating,
        aimDeg: Float,
        ballX: Float,
        batterRating: Int,
        powerBonus: Float
    ): Triple<Float, Float, Float> {
        val ratingScale = 0.78f + (batterRating / 100f) * 0.36f + powerBonus * 0.14f
        val timingMult = when (timing) {
            TimingRating.PERFECT -> 1.18f
            TimingRating.GOOD -> 0.88f
            TimingRating.EARLY -> 0.56f
            TimingRating.LATE -> 0.48f
            TimingRating.MISS -> 0f
        }
        val baseSpeed = 29f * shot.power * ratingScale * timingMult
        val jitterDeg = when (timing) {
            TimingRating.PERFECT -> Random.nextFloat() * 8f - 4f
            TimingRating.GOOD -> Random.nextFloat() * 18f - 9f
            TimingRating.EARLY -> -22f + Random.nextFloat() * 14f
            TimingRating.LATE -> 22f + Random.nextFloat() * 14f
            TimingRating.MISS -> 0f
        }
        val angleRad = Math.toRadians((shot.baseAngleDeg + aimDeg * 0.75f + jitterDeg).toDouble()).toFloat()
        val loftBoost = when (timing) {
            TimingRating.PERFECT -> if (shot == ShotType.LOFT) 1.24f else 0.95f
            TimingRating.GOOD -> if (shot == ShotType.LOFT) 1.04f else 0.82f
            TimingRating.EARLY -> 1.15f // leading edge pops up
            TimingRating.LATE -> 1.25f  // top edge
            TimingRating.MISS -> 0f
        }
        val vx = sin(angleRad) * baseSpeed + ballX * 0.8f
        val vz = cos(angleRad) * baseSpeed
        val vy = (3.0f + shot.loftFactor * 16.5f) * loftBoost * timingMult.coerceAtLeast(0.45f)
        return Triple(vx, vy, vz)
    }

    fun launchBowledBall(
        delivery: DeliveryType,
        targetX: Float,
        targetZ: Float,
        accuracyFactor: Float, // 0..1 where 1 = dead on target
        bowlerStamina: Float,
        stadium: Stadium,
        bowlingSide: BowlingSide = BowlingSide.OVER,
        curveAmount: Float = 0f
    ): LaunchResult {
        val scatter = (1f - accuracyFactor) * 0.92f + (1f - bowlerStamina) * 0.24f
        val isWide = Random.nextFloat() < (1f - accuracyFactor) * 0.14f
        val isNoBall = !isWide && Random.nextFloat() < (1f - accuracyFactor) * 0.06f
        val finalTargetX = if (isWide) {
            if (Random.nextBoolean()) 1.18f else -1.18f
        } else {
            (targetX + (Random.nextFloat() * 2f - 1f) * scatter * 0.52f).coerceIn(-0.95f, 0.95f)
        }
        val finalTargetZ = (targetZ + (Random.nextFloat() * 2f - 1f) * scatter * 1.35f).coerceIn(0.6f, 12.2f)

        val speedMs = (delivery.speedKph / 3.6f) * (0.86f + bowlerStamina * 0.14f) * 0.56f
        val startX = if (bowlingSide == BowlingSide.OVER) -0.58f else 0.58f
        val startY = 2.15f
        val startZ = PITCH_LENGTH

        val distZ = startZ - finalTargetZ
        val flightToBounce = (distZ / speedMs).coerceIn(0.32f, 1.05f)
        val vz = -speedMs

        // Account partially for lateral swing drift so manual aiming stays truthful
        val baseSwing = delivery.swingAmount * (if (delivery == DeliveryType.OUTSWING) -1.8f else 0.7f)
        val swing = (baseSwing + curveAmount * 2.8f) * (0.55f + accuracyFactor * 0.45f)
        val spinDir = if (abs(curveAmount) > 0.12f) sign(curveAmount) else if (Random.nextBoolean()) 1f else -1f
        val spin = (delivery.spinAmount * stadium.spinMultiplier * 2.9f + abs(curveAmount) * 2.4f) * spinDir

        val vx = (finalTargetX - startX - 0.5f * swing * flightToBounce * flightToBounce) / flightToBounce
        val vy = (-startY - 0.5f * GRAVITY * flightToBounce * flightToBounce) / flightToBounce

        return LaunchResult(
            startX = startX,
            startY = startY,
            startZ = startZ,
            vx = vx,
            vy = vy,
            vz = vz,
            swing = swing,
            spin = spin,
            speedKph = delivery.speedKph * (0.88f + bowlerStamina * 0.14f),
            isWide = isWide,
            isNoBall = isNoBall,
            predictedBounceX = finalTargetX,
            predictedBounceZ = finalTargetZ,
            predictedLengthLabel = classifyLength(finalTargetZ)
        )
    }

    fun previewBowlingArcPoints(
        targetX: Float,
        targetZ: Float,
        delivery: DeliveryType,
        side: BowlingSide,
        curveAmount: Float,
        steps: Int = 18
    ): List<TrailPoint> {
        val startX = if (side == BowlingSide.OVER) -0.58f else 0.58f
        val startY = 2.15f
        val startZ = PITCH_LENGTH
        val speedMs = (delivery.speedKph / 3.6f) * 0.56f
        val distZ = (startZ - targetZ).coerceAtLeast(3.5f)
        val flightToBounce = (distZ / speedMs).coerceIn(0.32f, 1.05f)
        val baseSwing = delivery.swingAmount * (if (delivery == DeliveryType.OUTSWING) -1.8f else 0.7f)
        val swing = baseSwing + curveAmount * 2.8f
        val spinKick = (delivery.spinAmount * 1.9f + abs(curveAmount) * 2.2f) *
            (if (abs(curveAmount) > 0.08f) sign(curveAmount) else 0f)
        val vx0 = (targetX - startX - 0.5f * swing * flightToBounce * flightToBounce) / flightToBounce
        val vy0 = (-startY - 0.5f * GRAVITY * flightToBounce * flightToBounce) / flightToBounce

        val pts = mutableListOf<TrailPoint>()
        for (i in 0..steps) {
            val t = flightToBounce * (i.toFloat() / steps)
            val px = startX + vx0 * t + 0.5f * swing * t * t
            val py = (startY + vy0 * t + 0.5f * GRAVITY * t * t).coerceAtLeast(0.03f)
            val pz = startZ - speedMs * t
            pts.add(TrailPoint(px, py, pz))
        }
        // Short post-bounce seam/spin trajectory preview
        val bx = pts.last().x
        val bz = pts.last().z
        val bvx = vx0 + swing * flightToBounce + spinKick * 0.55f
        val bvy = -(vy0 + GRAVITY * flightToBounce) * 0.62f * delivery.bounceFactor
        for (j in 1..6) {
            val dt = j * 0.055f
            val px = bx + bvx * dt
            val py = (0.04f + bvy * dt + 0.5f * GRAVITY * dt * dt).coerceAtLeast(0.04f)
            val pz = bz - speedMs * dt
            if (pz < 0f) break
            pts.add(TrailPoint(px, py, pz))
        }
        return pts
    }

    data class LaunchResult(
        val startX: Float,
        val startY: Float,
        val startZ: Float,
        val vx: Float,
        val vy: Float,
        val vz: Float,
        val swing: Float,
        val spin: Float,
        val speedKph: Float,
        val isWide: Boolean,
        val isNoBall: Boolean,
        val predictedBounceX: Float,
        val predictedBounceZ: Float,
        val predictedLengthLabel: String
    )

    fun createStumpDebris(endZ: Float): List<StumpDebris> {
        return listOf(
            StumpDebris(-0.14f, 0.35f, endZ, -2.2f, 4.5f, -3.5f, 0f, 8f, false),
            StumpDebris(0f, 0.42f, endZ, 0.6f, 6.2f, -5.8f, 0f, -11f, false),
            StumpDebris(0.14f, 0.35f, endZ, 2.5f, 4.0f, -2.9f, 0f, 9f, false),
            StumpDebris(-0.07f, 0.79f, endZ, -3.4f, 7.6f, -4.4f, 0f, 18f, true),
            StumpDebris(0.07f, 0.79f, endZ, 3.6f, 8.1f, -3.8f, 0f, -16f, true)
        )
    }

    fun createCelebrationParticles(originX: Float, originY: Float, originZ: Float, color: Color, count: Int): List<Particle> {
        return List(count) {
            val ang = Random.nextFloat() * 2f * PI.toFloat()
            val spd = 3f + Random.nextFloat() * 8f
            Particle(
                x = originX,
                y = originY,
                z = originZ,
                vx = cos(ang) * spd,
                vy = 4f + Random.nextFloat() * 9f,
                vz = sin(ang) * spd,
                life = 0f,
                maxLife = 0.7f + Random.nextFloat() * 0.7f,
                color = if (Random.nextFloat() < 0.35f) Color(0xFFFFF1A8) else color,
                size = 4f + Random.nextFloat() * 5f
            )
        }
    }

    fun distanceXZ(x1: Float, z1: Float, x2: Float, z2: Float): Float {
        return hypot(x1 - x2, z1 - z2)
    }

    fun boundaryDistance(x: Float, z: Float): Float {
        // Stadium center is around (0, 10)
        return hypot(x, z - 10f)
    }
}
