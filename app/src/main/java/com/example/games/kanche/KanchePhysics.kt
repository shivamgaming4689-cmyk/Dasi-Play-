package com.example.games.kanche

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

data class PhysicsStepResult(
    val marbles: List<Marble>,
    val collisions: List<CollisionEvent>,
    val newlyKnockedOut: List<Marble>,
    val anyMoving: Boolean
)

object KanchePhysics {

    private const val SUBSTEPS = 4
    private const val RESTITUTION_MARBLE = 0.92f
    private const val RESTITUTION_WALL = 0.65f
    private const val FRICTION_EXP_RATE = 1.45f
    private const val LINEAR_DRAG = 88f
    private const val STOP_SPEED_THRESHOLD = 16f

    fun createInitialMarbles(): List<Marble> {
        val list = mutableListOf<Marble>()

        // Striker (अंटा) placed at center of bottom shooter line
        list.add(
            Marble(
                id = 0,
                x = KancheConstants.CIRCLE_CENTER_X,
                y = KancheConstants.SHOOTER_LINE_Y,
                radius = KancheConstants.STRIKER_RADIUS,
                mass = KancheConstants.STRIKER_MASS,
                isStriker = true,
                angleRad = 0.4f,
                style = KancheConstants.strikerStyle
            )
        )

        // 9 target marbles arranged neatly inside the center chalk circle (1 center + 8 ring)
        val styles = KancheConstants.targetStyles
        list.add(
            Marble(
                id = 1,
                x = KancheConstants.CIRCLE_CENTER_X,
                y = KancheConstants.CIRCLE_CENTER_Y,
                radius = KancheConstants.TARGET_RADIUS,
                mass = KancheConstants.TARGET_MASS,
                angleRad = 0.7f,
                style = styles[0]
            )
        )

        val ringRadius = 96f
        for (i in 0 until 8) {
            val angle = (i * 2.0 * PI / 8.0) + (PI / 8.0)
            val mx = KancheConstants.CIRCLE_CENTER_X + (cos(angle) * ringRadius).toFloat()
            val my = KancheConstants.CIRCLE_CENTER_Y + (sin(angle) * ringRadius).toFloat()
            list.add(
                Marble(
                    id = i + 2,
                    x = mx,
                    y = my,
                    radius = KancheConstants.TARGET_RADIUS,
                    mass = KancheConstants.TARGET_MASS,
                    angleRad = (i * 0.85f),
                    style = styles[(i + 1) % styles.size]
                )
            )
        }

        return list
    }

    fun isInsideChalkCircle(x: Float, y: Float, margin: Float = 0f): Boolean {
        val dist = hypot(
            x - KancheConstants.CIRCLE_CENTER_X,
            y - KancheConstants.CIRCLE_CENTER_Y
        )
        return dist < (KancheConstants.CIRCLE_RADIUS + margin)
    }

    fun isCompletelyOutsideChalkCircle(marble: Marble): Boolean {
        val dist = hypot(
            marble.x - KancheConstants.CIRCLE_CENTER_X,
            marble.y - KancheConstants.CIRCLE_CENTER_Y
        )
        return dist > (KancheConstants.CIRCLE_RADIUS + marble.radius * 0.85f)
    }

    fun stepSimulation(marbles: List<Marble>, deltaSec: Float): PhysicsStepResult {
        val clampedDt = deltaSec.coerceIn(0.001f, 0.025f)
        val subDt = clampedDt / SUBSTEPS

        val state = marbles.toMutableList()
        val collisions = mutableListOf<CollisionEvent>()
        val knockedOutNow = mutableListOf<Marble>()

        repeat(SUBSTEPS) {
            // 1. Integrate positions, rolling angle, and earthy ground friction
            for (i in state.indices) {
                val m = state[i]
                if (m.isCollected) continue

                var nx = m.x + m.vx * subDt
                var ny = m.y + m.vy * subDt
                var nvx = m.vx
                var nvy = m.vy

                val speed = hypot(nvx, nvy)
                var nextAngle = m.angleRad
                if (speed > 0.01f) {
                    // Exponential + Coulomb sand friction for realistic gradual deceleration
                    val expFactor = kotlin.math.exp((-FRICTION_EXP_RATE * subDt).toDouble()).toFloat()
                    val reducedSpeed = (speed * expFactor - LINEAR_DRAG * subDt).coerceAtLeast(0f)
                    if (reducedSpeed < STOP_SPEED_THRESHOLD && speed < 35f) {
                        nvx = 0f
                        nvy = 0f
                    } else {
                        val ratio = reducedSpeed / speed
                        nvx *= ratio
                        nvy *= ratio
                        nextAngle += (speed * subDt / m.radius) * 0.45f
                    }
                }

                // 2. Arena wall bounces
                val minX = KancheConstants.WALL_MARGIN + m.radius
                val maxX = KancheConstants.WORLD_WIDTH - KancheConstants.WALL_MARGIN - m.radius
                val minY = KancheConstants.WALL_MARGIN + m.radius
                val maxY = KancheConstants.WORLD_HEIGHT - KancheConstants.WALL_MARGIN - m.radius

                if (nx < minX) {
                    nx = minX
                    val impact = kotlin.math.abs(nvx)
                    nvx = kotlin.math.abs(nvx) * RESTITUTION_WALL
                    if (impact > 110f) {
                        collisions.add(CollisionEvent((impact / 1500f).coerceIn(0.08f, 0.7f), isWall = true))
                    }
                } else if (nx > maxX) {
                    nx = maxX
                    val impact = kotlin.math.abs(nvx)
                    nvx = -kotlin.math.abs(nvx) * RESTITUTION_WALL
                    if (impact > 110f) {
                        collisions.add(CollisionEvent((impact / 1500f).coerceIn(0.08f, 0.7f), isWall = true))
                    }
                }

                if (ny < minY) {
                    ny = minY
                    val impact = kotlin.math.abs(nvy)
                    nvy = kotlin.math.abs(nvy) * RESTITUTION_WALL
                    if (impact > 110f) {
                        collisions.add(CollisionEvent((impact / 1500f).coerceIn(0.08f, 0.7f), isWall = true))
                    }
                } else if (ny > maxY) {
                    ny = maxY
                    val impact = kotlin.math.abs(nvy)
                    nvy = -kotlin.math.abs(nvy) * RESTITUTION_WALL
                    if (impact > 110f) {
                        collisions.add(CollisionEvent((impact / 1500f).coerceIn(0.08f, 0.7f), isWall = true))
                    }
                }

                state[i] = m.copy(x = nx, y = ny, vx = nvx, vy = nvy, angleRad = nextAngle)
            }

            // 3. Elastic 2D marble-to-marble collisions
            for (i in 0 until state.size) {
                val a = state[i]
                if (a.isCollected) continue
                for (j in i + 1 until state.size) {
                    val b = state[j]
                    if (b.isCollected) continue

                    val dx = b.x - a.x
                    val dy = b.y - a.y
                    val minDist = a.radius + b.radius
                    val distSq = dx * dx + dy * dy

                    if (distSq < minDist * minDist && distSq > 0.0001f) {
                        val dist = sqrt(distSq)
                        val nx = dx / dist
                        val ny = dy / dist

                        val invMassA = 1f / a.mass
                        val invMassB = 1f / b.mass
                        val invMassSum = invMassA + invMassB

                        // Positional overlap separation
                        val overlap = minDist - dist
                        val corr = overlap / invMassSum
                        val ax = a.x - nx * corr * invMassA
                        val ay = a.y - ny * corr * invMassA
                        val bx = b.x + nx * corr * invMassB
                        val by = b.y + ny * corr * invMassB

                        // Relative velocity along normal
                        val rvx = b.vx - a.vx
                        val rvy = b.vy - a.vy
                        val velAlongNormal = rvx * nx + rvy * ny

                        var avx = a.vx
                        var avy = a.vy
                        var bvx = b.vx
                        var bvy = b.vy

                        if (velAlongNormal < 0f) {
                            val impulse = -(1f + RESTITUTION_MARBLE) * velAlongNormal / invMassSum
                            avx -= impulse * invMassA * nx
                            avy -= impulse * invMassA * ny
                            bvx += impulse * invMassB * nx
                            bvy += impulse * invMassB * ny

                            val impactSpeed = -velAlongNormal
                            if (impactSpeed > 45f) {
                                val intensity = (impactSpeed / 1450f).coerceIn(0.10f, 1.0f)
                                collisions.add(CollisionEvent(intensity = intensity, isWall = false))
                            }
                        }

                        state[i] = a.copy(x = ax, y = ay, vx = avx, vy = avy)
                        state[j] = b.copy(x = bx, y = by, vx = bvx, vy = bvy)
                    }
                }
            }

            // 4. Detect target marbles knocked completely outside the chalk circle
            for (i in state.indices) {
                val m = state[i]
                if (!m.isStriker && !m.isCollected && isCompletelyOutsideChalkCircle(m)) {
                    val collected = m.copy(isCollected = true, vx = 0f, vy = 0f)
                    state[i] = collected
                    knockedOutNow.add(collected)
                }
            }
        }

        val anyMoving = state.any { !it.isCollected && hypot(it.vx, it.vy) >= STOP_SPEED_THRESHOLD }
        val finalMarbles = if (!anyMoving) {
            state.map { if (!it.isCollected) it.copy(vx = 0f, vy = 0f) else it }
        } else {
            state
        }

        return PhysicsStepResult(
            marbles = finalMarbles,
            collisions = collisions,
            newlyKnockedOut = knockedOutNow,
            anyMoving = anyMoving
        )
    }
}
