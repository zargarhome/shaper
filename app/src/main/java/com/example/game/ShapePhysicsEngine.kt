package com.example.game

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class ContactPoint(
    val point: Vec2,
    val penetration: Float
)

data class Manifold(
    val a: RigidBody,
    val b: RigidBody,
    val normal: Vec2, // Points from A to B
    val contacts: List<ContactPoint>
)

data class CollisionEvent(
    val bodyA: RigidBody,
    val bodyB: RigidBody,
    val point: Vec2,
    val impactSpeed: Float,
    val isFirstLanding: Boolean
)

/**
 * Deterministic 2D Rigid-Body Physics Engine tailored for tactile shape stacking & balancing.
 * Features SAT + Sutherland-Hodgman edge clipping for stable flat-on-flat stacking,
 * accurate Circle-Polygon / Circle-Circle contacts, sequential impulses, seesaw torque,
 * swaying platforms, and crosswind gusts.
 */
class ShapePhysicsEngine {

    val bodies = mutableListOf<RigidBody>()
    lateinit var platform: RigidBody
        private set

    private var nextId = 1
    var platformMode: PlatformMode = PlatformMode.STATIC
    var platformBaseWidth: Float = 5.4f
    var platformX: Float = 0f
    var platformY: Float = 0f
    var platformVx: Float = 0f
    var platformAngle: Float = 0f
    var platformOmega: Float = 0f
    var swayAmplitude: Float = 0f
    var swaySpeed: Float = 0f
    var seesawStiffness: Float = 3.6f

    var windStrength: Float = 0f
    var windIntervalSec: Float = 5f
    var currentWind: Float = 0f
    var elapsedSec: Float = 0f

    private val platformThickness = 0.44f
    private val fixedDt = 1f / 120f
    private var accumulator = 0f
    private val gravity = -14.8f
    private val maxSeesawAngle = 0.46f // ~26.3 degrees
    private val abyssY = -3.8f

    var onCollision: ((CollisionEvent) -> Unit)? = null
    var onBodyFell: ((RigidBody) -> Unit)? = null

    fun reset(config: LevelConfig) {
        bodies.clear()
        nextId = 1
        accumulator = 0f
        elapsedSec = 0f
        platformMode = config.platformMode
        platformBaseWidth = config.platformWidth
        platformX = 0f
        platformY = 0f
        platformVx = 0f
        platformAngle = 0f
        platformOmega = 0f
        swayAmplitude = config.swayAmplitude
        swaySpeed = config.swaySpeed
        seesawStiffness = config.seesawStiffness
        windStrength = config.windStrength
        windIntervalSec = config.windIntervalSec.coerceAtLeast(2.2f)
        currentWind = 0f

        val hw = platformBaseWidth * 0.5f
        val hh = platformThickness * 0.5f
        val platformVerts = listOf(
            Vec2(-hw, -hh),
            Vec2(hw, -hh),
            Vec2(hw, hh),
            Vec2(-hw, hh)
        )
        platform = RigidBody(
            id = 0,
            kind = ShapeKind.RECT_WIDE,
            x = 0f,
            y = -hh, // Top edge sits cleanly at y = 0
            angle = 0f,
            isStatic = true,
            customWidth = platformBaseWidth,
            customHeight = platformThickness,
            localVerts = platformVerts,
            isPlatform = true
        )
        bodies.add(platform)
    }

    fun spawnBody(kind: ShapeKind, x: Float, y: Float, angle: Float, nowMs: Long): RigidBody {
        val body = RigidBody(
            id = nextId++,
            kind = kind,
            x = x,
            y = y,
            angle = angle,
            vx = 0f,
            vy = -0.6f, // Gentle initial downward nudge so release feels instant
            omega = 0f
        ).also {
            it.dropTimestampMs = nowMs
        }
        bodies.add(body)
        return body
    }

    fun step(rawDt: Float) {
        val dt = rawDt.coerceIn(0f, 0.045f)
        accumulator += dt
        while (accumulator >= fixedDt) {
            fixedStep(fixedDt)
            accumulator -= fixedDt
        }
    }

    private fun fixedStep(dt: Float) {
        elapsedSec += dt

        // 1. Update wind gusts
        currentWind = if (windStrength > 0.05f) {
            val cycle = (elapsedSec / windIntervalSec)
            val directionWave = sin(cycle * Math.PI.toFloat() * 0.9f)
            val pulseWave = sin(cycle * Math.PI.toFloat() * 2.0f).coerceAtLeast(0f)
            windStrength * directionWave * (0.35f + 0.65f * pulseWave)
        } else {
            0f
        }

        // 2. Update moving/swaying platform
        if (platformMode == PlatformMode.SWAYING && swayAmplitude > 0.05f) {
            val prevX = platformX
            platformX = swayAmplitude * sin(elapsedSec * swaySpeed)
            platformVx = (platformX - prevX) / dt
            platform.x = platformX
            platform.vx = platformVx
        } else {
            platformVx = 0f
            platform.vx = 0f
        }

        // 3. Apply external forces (gravity + wind) to dynamic bodies
        var seesawTorque = 0f
        val isSeesaw = platformMode == PlatformMode.SEESAW || platformMode == PlatformMode.SEESAW_WIND
        for (i in bodies.indices) {
            val b = bodies[i]
            if (b.isStatic || b.fallen) continue

            b.vy += gravity * dt

            // Crosswind pushes lighter and taller shapes slightly more
            if (abs(currentWind) > 0.05f && b.y > 0.05f) {
                val windArea = (b.customHeight * 0.7f + b.customWidth * 0.3f)
                val shelteredFactor = if (b.hasLanded) 0.24f else 1.0f
                b.vx += (currentWind * windArea * shelteredFactor * b.invMass) * dt
            }

            // Linear & angular air damping for smooth stability
            val linDamp = if (b.hasLanded) 0.9965f else 0.9985f
            val angDamp = if (b.hasLanded) 0.985f else 0.996f
            b.vx *= linDamp
            b.vy *= linDamp
            b.omega *= angDamp

            // Accumulate approximate weight torque on seesaw for landed shapes
            if (isSeesaw && b.hasLanded && b.y > -0.2f && b.y < 10f) {
                val relX = b.x - platform.x
                if (abs(relX) <= platformBaseWidth * 0.62f) {
                    // Downward force creates clockwise torque (negative angle) on right side
                    seesawTorque -= relX * b.mass * 2.15f
                }
            }

            if (b.impactFlash > 0f) {
                b.impactFlash = (b.impactFlash - dt * 4.5f).coerceAtLeast(0f)
            }
        }

        // 4. Update seesaw angle smoothly
        if (isSeesaw) {
            val restoreTorque = -platformAngle * seesawStiffness * 10f
            val dampTorque = -platformOmega * 11.5f
            val netAccel = (seesawTorque + restoreTorque + dampTorque) / 14.0f
            platformOmega += netAccel * dt
            platformAngle += platformOmega * dt
            if (platformAngle > maxSeesawAngle) {
                platformAngle = maxSeesawAngle
                if (platformOmega > 0f) platformOmega *= -0.15f
            } else if (platformAngle < -maxSeesawAngle) {
                platformAngle = -maxSeesawAngle
                if (platformOmega < 0f) platformOmega *= -0.15f
            }
            platform.angle = platformAngle
            platform.omega = platformOmega
            val hh = platformThickness * 0.5f
            platform.y = -hh * cos(platformAngle)
            platform.x = platformX + hh * sin(platformAngle)
        }

        // 5. Broad-phase & narrow-phase collision detection
        val manifolds = mutableListOf<Manifold>()
        for (i in 0 until bodies.size) {
            val a = bodies[i]
            if (a.fallen) continue
            for (j in i + 1 until bodies.size) {
                val b = bodies[j]
                if (b.fallen) continue
                if (a.isStatic && b.isStatic) continue

                val m = detectCollision(a, b)
                if (m != null && m.contacts.isNotEmpty()) {
                    manifolds.add(m)
                }
            }
        }

        // 6. Emit impact events for juicy sound/particles & mark landed
        for (m in manifolds) {
            val a = m.a
            val b = m.b
            val contact = m.contacts[0]
            val rA = contact.point - Vec2(a.x, a.y)
            val rB = contact.point - Vec2(b.x, b.y)
            val vA = Vec2(a.vx - a.omega * rA.y, a.vy + a.omega * rA.x)
            val vB = Vec2(b.vx - b.omega * rB.y, b.vy + b.omega * rB.x)
            val relVel = vB - vA
            val closingSpeed = -(relVel dot m.normal)

            val firstA = !a.isStatic && !a.hasLanded
            val firstB = !b.isStatic && !b.hasLanded
            if (firstA) a.hasLanded = true
            if (firstB) b.hasLanded = true

            if (closingSpeed > 1.35f) {
                val flash = (closingSpeed / 8f).coerceIn(0.25f, 1f)
                if (!a.isStatic) a.impactFlash = max(a.impactFlash, flash)
                if (!b.isStatic) b.impactFlash = max(b.impactFlash, flash)
                onCollision?.invoke(
                    CollisionEvent(
                        bodyA = a,
                        bodyB = b,
                        point = contact.point,
                        impactSpeed = closingSpeed,
                        isFirstLanding = firstA || firstB
                    )
                )
            } else if (firstA || firstB) {
                onCollision?.invoke(
                    CollisionEvent(
                        bodyA = a,
                        bodyB = b,
                        point = contact.point,
                        impactSpeed = closingSpeed.coerceAtLeast(0.8f),
                        isFirstLanding = true
                    )
                )
            }
        }

        // 7. Sequential Impulse Velocity Solver (12 iterations for rock-solid stacking)
        val iterations = 12
        for (iter in 0 until iterations) {
            for (m in manifolds) {
                resolveManifold(m)
            }
        }

        // 8. Integrate positions
        for (b in bodies) {
            if (b.isStatic || b.fallen) continue

            // Gentle sleep snapping for calm resting stacks (prevents micro-drift jitter)
            val speedSq = b.vx * b.vx + b.vy * b.vy
            if (b.hasLanded && speedSq < 0.004f && abs(b.omega) < 0.015f) {
                b.vx *= 0.85f
                b.vy *= 0.85f
                b.omega *= 0.80f
                b.settleTimer += dt
            } else {
                b.settleTimer = 0f
            }

            b.x += b.vx * dt
            b.y += b.vy * dt
            b.angle += b.omega * dt

            // Fall out of bounds check
            if (b.y < abyssY || abs(b.x) > 10.5f) {
                b.fallen = true
                onBodyFell?.invoke(b)
            }
        }

        // 9. Baumgarte positional correction to eliminate overlap sinking
        for (m in manifolds) {
            positionalCorrection(m)
        }
    }

    private fun resolveManifold(m: Manifold) {
        val a = m.a
        val b = m.b
        val n = m.normal
        val contactCount = m.contacts.size
        val eBase = max(a.restitution, b.restitution)
        val mu = sqrt(a.friction * b.friction)

        for (c in m.contacts) {
            val rA = c.point - Vec2(a.x, a.y)
            val rB = c.point - Vec2(b.x, b.y)

            val vA = Vec2(a.vx - a.omega * rA.y, a.vy + a.omega * rA.x)
            val vB = Vec2(b.vx - b.omega * rB.y, b.vy + b.omega * rB.x)
            val rv = vB - vA

            val velAlongNormal = rv dot n
            if (velAlongNormal > 0f) continue

            val e = if (abs(velAlongNormal) < 1.25f) 0f else eBase

            val rACrossN = rA cross n
            val rBCrossN = rB cross n
            val invMassSum = a.invMass + b.invMass +
                (rACrossN * rACrossN) * a.invInertia +
                (rBCrossN * rBCrossN) * b.invInertia
            if (invMassSum < 1e-8f) continue

            var j = -(1f + e) * velAlongNormal
            j /= invMassSum
            j /= contactCount

            val impulse = n * j
            applyImpulse(a, -impulse, rA)
            applyImpulse(b, impulse, rB)

            // Recalculate relative velocity for friction impulse
            val vA2 = Vec2(a.vx - a.omega * rA.y, a.vy + a.omega * rA.x)
            val vB2 = Vec2(b.vx - b.omega * rB.y, b.vy + b.omega * rB.x)
            val rv2 = vB2 - vA2
            val tRaw = rv2 - n * (rv2 dot n)
            val tLen = tRaw.length()
            if (tLen > 1e-5f) {
                val t = tRaw * (1f / tLen)
                val rACrossT = rA cross t
                val rBCrossT = rB cross t
                val invMassSumT = a.invMass + b.invMass +
                    (rACrossT * rACrossT) * a.invInertia +
                    (rBCrossT * rBCrossT) * b.invInertia
                var jt = -(rv2 dot t) / invMassSumT / contactCount
                val maxFriction = j * mu
                jt = jt.coerceIn(-maxFriction, maxFriction)
                val frictionImpulse = t * jt
                applyImpulse(a, -frictionImpulse, rA)
                applyImpulse(b, frictionImpulse, rB)
            }
        }
    }

    private fun applyImpulse(b: RigidBody, impulse: Vec2, r: Vec2) {
        if (b.isStatic) return
        b.vx += impulse.x * b.invMass
        b.vy += impulse.y * b.invMass
        b.omega += (r cross impulse) * b.invInertia
    }

    private fun positionalCorrection(m: Manifold) {
        val a = m.a
        val b = m.b
        val invMassSum = a.invMass + b.invMass
        if (invMassSum < 1e-8f) return

        val maxPen = m.contacts.maxOf { it.penetration }
        val slop = 0.008f
        val percent = 0.42f
        val corrMag = max(maxPen - slop, 0f) / invMassSum * percent
        val corr = m.normal * corrMag

        if (!a.isStatic) {
            a.x -= corr.x * a.invMass
            a.y -= corr.y * a.invMass
        }
        if (!b.isStatic) {
            b.x += corr.x * b.invMass
            b.y += corr.y * b.invMass
        }
    }

    private fun detectCollision(a: RigidBody, b: RigidBody): Manifold? {
        return when {
            a.kind.isCircle && b.kind.isCircle -> circleVsCircle(a, b)
            a.kind.isCircle -> circleVsPolygon(a, b)
            b.kind.isCircle -> {
                val m = circleVsPolygon(b, a) ?: return null
                Manifold(a, b, -m.normal, m.contacts)
            }
            else -> polygonVsPolygon(a, b)
        }
    }

    private fun circleVsCircle(a: RigidBody, b: RigidBody): Manifold? {
        val diff = Vec2(b.x - a.x, b.y - a.y)
        val distSq = diff.lengthSq()
        val rSum = a.radius + b.radius
        if (distSq >= rSum * rSum) return null
        val dist = sqrt(distSq)
        val normal = if (dist > 1e-5f) diff * (1f / dist) else Vec2(0f, 1f)
        val pen = rSum - dist
        val cp = Vec2(a.x, a.y) + normal * (a.radius - pen * 0.5f)
        return Manifold(a, b, normal, listOf(ContactPoint(cp, pen)))
    }

    private fun circleVsPolygon(circle: RigidBody, poly: RigidBody): Manifold? {
        val verts = poly.worldVertices()
        val cPos = Vec2(circle.x, circle.y)
        var bestDistSq = Float.MAX_VALUE
        var bestClosest = cPos
        var inside = true
        var minEdgeDist = -Float.MAX_VALUE
        var bestEdgeNormal = Vec2(0f, 1f)

        for (i in verts.indices) {
            val v1 = verts[i]
            val v2 = verts[(i + 1) % verts.size]
            val edge = v2 - v1
            val normal = Vec2(edge.y, -edge.x).normalized() // Outward for CCW
            val d = (cPos - v1) dot normal
            if (d > 0f) inside = false
            if (d > minEdgeDist) {
                minEdgeDist = d
                bestEdgeNormal = normal
            }

            val edgeLenSq = edge.lengthSq()
            val t = if (edgeLenSq > 1e-6f) ((cPos - v1) dot edge) / edgeLenSq else 0f
            val clampedT = t.coerceIn(0f, 1f)
            val closest = v1 + edge * clampedT
            val distSq = (cPos - closest).lengthSq()
            if (distSq < bestDistSq) {
                bestDistSq = distSq
                bestClosest = closest
            }
        }

        if (inside) {
            val normal = -bestEdgeNormal // From circle to poly
            val pen = circle.radius - minEdgeDist
            return Manifold(circle, poly, normal, listOf(ContactPoint(cPos + normal * (circle.radius - pen * 0.5f), pen)))
        }

        if (bestDistSq >= circle.radius * circle.radius) return null
        val dist = sqrt(bestDistSq)
        val normal = if (dist > 1e-5f) (bestClosest - cPos) * (1f / dist) else -bestEdgeNormal
        val pen = circle.radius - dist
        return Manifold(circle, poly, normal, listOf(ContactPoint(bestClosest, pen)))
    }

    private fun polygonVsPolygon(a: RigidBody, b: RigidBody): Manifold? {
        val vertsA = a.worldVertices()
        val vertsB = b.worldVertices()

        val sepA = findAxisOfLeastPenetration(vertsA, vertsB) ?: return null
        val sepB = findAxisOfLeastPenetration(vertsB, vertsA) ?: return null

        val flip: Boolean
        val refVerts: List<Vec2>
        val incVerts: List<Vec2>
        val refEdgeIdx: Int
        var refNormal: Vec2

        if (sepA.overlap <= sepB.overlap + 0.002f) {
            flip = false
            refVerts = vertsA
            incVerts = vertsB
            refEdgeIdx = sepA.edgeIndex
            refNormal = sepA.normal
        } else {
            flip = true
            refVerts = vertsB
            incVerts = vertsA
            refEdgeIdx = sepB.edgeIndex
            refNormal = sepB.normal
        }

        val v1 = refVerts[refEdgeIdx]
        val v2 = refVerts[(refEdgeIdx + 1) % refVerts.size]
        val sideDir = (v2 - v1).normalized()

        // Find incident edge (most anti-parallel to reference normal)
        var incEdgeIdx = 0
        var minDot = Float.MAX_VALUE
        for (i in incVerts.indices) {
            val ev1 = incVerts[i]
            val ev2 = incVerts[(i + 1) % incVerts.size]
            val e = ev2 - ev1
            val en = Vec2(e.y, -e.x).normalized()
            val d = en dot refNormal
            if (d < minDot) {
                minDot = d
                incEdgeIdx = i
            }
        }

        val incV1 = incVerts[incEdgeIdx]
        val incV2 = incVerts[(incEdgeIdx + 1) % incVerts.size]

        // Clip incident edge against side planes of reference face
        val negSideOffset = -(v1 dot sideDir)
        var clipped = clipSegment(listOf(incV1, incV2), -sideDir, negSideOffset)
        if (clipped.size < 2) return null

        val posSideOffset = v2 dot sideDir
        clipped = clipSegment(clipped, sideDir, posSideOffset)
        if (clipped.size < 2) return null

        val refOffset = refNormal dot v1
        val contacts = mutableListOf<ContactPoint>()
        for (p in clipped) {
            val sep = (refNormal dot p) - refOffset
            if (sep <= 0.01f) {
                contacts.add(ContactPoint(p, -sep))
            }
        }
        if (contacts.isEmpty()) return null

        val finalNormal = if (flip) -refNormal else refNormal
        return Manifold(a, b, finalNormal, contacts)
    }

    private data class SeparationResult(
        val edgeIndex: Int,
        val overlap: Float,
        val normal: Vec2
    )

    private fun findAxisOfLeastPenetration(vertsA: List<Vec2>, vertsB: List<Vec2>): SeparationResult? {
        var bestOverlap = Float.MAX_VALUE
        var bestEdge = 0
        var bestNormal = Vec2(0f, 1f)

        for (i in vertsA.indices) {
            val v1 = vertsA[i]
            val v2 = vertsA[(i + 1) % vertsA.size]
            val edge = v2 - v1
            val normal = Vec2(edge.y, -edge.x).normalized()

            val maxB = vertsB.minOf { (it - v1) dot normal }
            val overlap = -maxB
            if (overlap <= 0f) return null
            if (overlap < bestOverlap) {
                bestOverlap = overlap
                bestEdge = i
                bestNormal = normal
            }
        }
        return SeparationResult(bestEdge, bestOverlap, bestNormal)
    }

    private fun clipSegment(points: List<Vec2>, normal: Vec2, offset: Float): List<Vec2> {
        val out = mutableListOf<Vec2>()
        val d0 = (normal dot points[0]) - offset
        val d1 = (normal dot points[1]) - offset
        if (d0 <= 0f) out.add(points[0])
        if (d1 <= 0f) out.add(points[1])
        if (d0 * d1 < 0f) {
            val t = d0 / (d0 - d1)
            out.add(points[0] + (points[1] - points[0]) * t)
        }
        return out
    }

    /** Highest top surface among all landed dynamic bodies (in world Y units). */
    fun highestTowerY(): Float {
        var best = 0f
        for (b in bodies) {
            if (!b.isStatic && !b.fallen && b.hasLanded) {
                best = max(best, b.maxY())
            }
        }
        return best
    }

    /** True if every non-platform spawned body is reasonably calm. */
    fun isTowerStable(): Boolean {
        for (b in bodies) {
            if (b.isStatic || b.fallen) continue
            if (!b.hasLanded) return false
            val speed = sqrt(b.vx * b.vx + b.vy * b.vy)
            if (speed > 0.72f || abs(b.omega) > 0.85f) return false
        }
        return true
    }

    fun hasActiveFallingBody(): Boolean {
        return bodies.any { !it.isStatic && !it.fallen && !it.hasLanded }
    }

    /** Projects a glowing drop guide vertically down to find the landing Y beneath dropX. */
    fun computeDropLandingY(dropX: Float, kind: ShapeKind, angle: Float): Float {
        val halfSpan = if (kind.isCircle) {
            kind.radius
        } else {
            val c = cos(angle)
            val s = sin(angle)
            kind.localVertices().maxOf { abs(it.x * c - it.y * s) }
        }
        val minX = dropX - halfSpan * 0.72f
        val maxX = dropX + halfSpan * 0.72f

        var highest = platform.y + platformThickness * 0.5f
        val platformLeft = platform.x - platformBaseWidth * 0.5f
        val platformRight = platform.x + platformBaseWidth * 0.5f
        if (maxX < platformLeft || minX > platformRight) {
            highest = -2.8f
        } else if (abs(platformAngle) > 0.01f) {
            val relX = (dropX - platform.x).coerceIn(-platformBaseWidth * 0.5f, platformBaseWidth * 0.5f)
            highest = platform.y + platformThickness * 0.5f + relX * sin(platformAngle)
        }

        for (b in bodies) {
            if (b.isStatic || b.fallen || !b.hasLanded) continue
            val bHalfW = if (b.kind.isCircle) {
                b.radius
            } else {
                val c = cos(b.angle)
                val s = sin(b.angle)
                b.localVerts.maxOf { abs(it.x * c - it.y * s) }
            }
            if (maxX >= b.x - bHalfW && minX <= b.x + bHalfW) {
                highest = max(highest, b.maxY())
            }
        }
        return highest
    }

    fun snapshotBodies(): List<BodySnapshot> {
        return bodies.filter { !it.fallen }.map { b ->
            BodySnapshot(
                id = b.id,
                kind = b.kind,
                x = b.x,
                y = b.y,
                angle = b.angle,
                customWidth = b.customWidth,
                customHeight = b.customHeight,
                isPlatform = b.isPlatform,
                impactFlash = b.impactFlash,
                localVerts = b.localVerts
            )
        }
    }
}
