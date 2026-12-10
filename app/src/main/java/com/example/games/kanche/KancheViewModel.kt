package com.example.games.kanche

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.hypot

data class KancheUiState(
    val mode: KancheMode? = null, // null shows Mode Selection
    val marbles: List<Marble> = KanchePhysics.createInitialMarbles(),
    val bursts: List<KnockoutBurst> = emptyList(),
    val isSimulating: Boolean = false,
    val currentPlayer: Int = 1, // 1 or 2
    val player1Score: Int = 0,
    val player2Score: Int = 0,
    val shotsRemaining: Int = KancheConstants.CHALLENGE_INITIAL_SHOTS,
    val wonThisShot: Int = 0,
    val statusMessage: String = "अंटे को पीछे खींचकर निशाना लगाएं • Drag striker back to shoot!",
    val isFoulBanner: Boolean = false,
    val isBonusTurnBanner: Boolean = false,
    val strikerOnBaseline: Boolean = true,
    val matchOutcome: KancheMatchOutcome? = null,
    val isSoundEnabled: Boolean = true,
    val showRulesDialog: Boolean = false
) {
    val remainingTargetMarbles: Int
        get() = marbles.count { !it.isStriker && !it.isCollected }
}

class KancheViewModel : ViewModel() {

    private val soundEngine = KancheSoundEngine()
    private val _uiState = MutableStateFlow(KancheUiState())
    val uiState: StateFlow<KancheUiState> = _uiState.asStateFlow()

    private var burstIdCounter = 1L

    fun startGame(mode: KancheMode) {
        val initialStatus = when (mode) {
            KancheMode.CHALLENGE_1P ->
                "10 मौकों में सभी 9 कंचे घेरे से बाहर निकालें • Drag striker back to aim!"
            KancheMode.PASS_AND_PLAY_2P ->
                "Player 1 की बारी • Drag striker back & knock marbles out of the circle!"
        }
        _uiState.update { current ->
            KancheUiState(
                mode = mode,
                marbles = KanchePhysics.createInitialMarbles(),
                bursts = emptyList(),
                isSimulating = false,
                currentPlayer = 1,
                player1Score = 0,
                player2Score = 0,
                shotsRemaining = KancheConstants.CHALLENGE_INITIAL_SHOTS,
                wonThisShot = 0,
                statusMessage = initialStatus,
                strikerOnBaseline = true,
                matchOutcome = null,
                isSoundEnabled = current.isSoundEnabled,
                showRulesDialog = false
            )
        }
    }

    fun restartGame() {
        val currentMode = _uiState.value.mode ?: return
        startGame(currentMode)
    }

    fun openModePicker() {
        _uiState.update { it.copy(mode = null, isSimulating = false) }
    }

    fun toggleSound() {
        _uiState.update { it.copy(isSoundEnabled = !it.isSoundEnabled) }
    }

    fun openRulesDialog() {
        _uiState.update { it.copy(showRulesDialog = true) }
    }

    fun dismissRulesDialog() {
        _uiState.update { it.copy(showRulesDialog = false) }
    }

    fun moveStrikerAlongBaseline(worldX: Float) {
        val state = _uiState.value
        if (state.isSimulating || state.matchOutcome != null || !state.strikerOnBaseline) return
        val clampedX = worldX.coerceIn(KancheConstants.SHOOTER_MIN_X, KancheConstants.SHOOTER_MAX_X)
        _uiState.update { current ->
            current.copy(
                marbles = current.marbles.map { m ->
                    if (m.isStriker) m.copy(x = clampedX, y = KancheConstants.SHOOTER_LINE_Y) else m
                }
            )
        }
    }

    fun resetStrikerToBaseline() {
        val state = _uiState.value
        if (state.isSimulating || state.matchOutcome != null) return
        _uiState.update { current ->
            current.copy(
                strikerOnBaseline = true,
                marbles = current.marbles.map { m ->
                    if (m.isStriker) {
                        m.copy(
                            x = KancheConstants.CIRCLE_CENTER_X,
                            y = KancheConstants.SHOOTER_LINE_Y,
                            vx = 0f,
                            vy = 0f
                        )
                    } else {
                        m
                    }
                }
            )
        }
    }

    fun launchStriker(pullDx: Float, pullDy: Float) {
        val state = _uiState.value
        if (state.isSimulating || state.matchOutcome != null || state.mode == null) return

        val pullDist = hypot(pullDx, pullDy)
        if (pullDist < KancheConstants.MIN_PULL_DISTANCE) return

        val clampedPull = pullDist.coerceAtMost(KancheConstants.MAX_PULL_DISTANCE)
        val powerFrac = clampedPull / KancheConstants.MAX_PULL_DISTANCE
        val launchSpeed = powerFrac * KancheConstants.MAX_LAUNCH_SPEED
        val dirX = pullDx / pullDist
        val dirY = pullDy / pullDist

        if (state.isSoundEnabled) {
            soundEngine.playShootFlick(powerFrac)
        }

        _uiState.update { current ->
            val nextShots = if (current.mode == KancheMode.CHALLENGE_1P) {
                (current.shotsRemaining - 1).coerceAtLeast(0)
            } else {
                current.shotsRemaining
            }
            current.copy(
                marbles = current.marbles.map { m ->
                    if (m.isStriker) {
                        m.copy(vx = dirX * launchSpeed, vy = dirY * launchSpeed)
                    } else {
                        m
                    }
                },
                isSimulating = true,
                shotsRemaining = nextShots,
                wonThisShot = 0,
                isFoulBanner = false,
                isBonusTurnBanner = false,
                strikerOnBaseline = false
            )
        }
    }

    fun onPhysicsFrame(deltaSec: Float) {
        val current = _uiState.value
        val dt = deltaSec.coerceIn(0.001f, 0.03f)

        // Advance active knockout sparkle bursts
        val agedBursts = current.bursts
            .map { it.copy(ageSec = it.ageSec + dt) }
            .filter { it.ageSec < 0.65f }

        if (!current.isSimulating) {
            if (agedBursts.size != current.bursts.size || agedBursts.isNotEmpty()) {
                _uiState.update { it.copy(bursts = agedBursts) }
            }
            return
        }

        val step = KanchePhysics.stepSimulation(current.marbles, dt)

        // Play velocity-scaled glass clink sounds
        if (current.isSoundEnabled) {
            val strongestMarbleHit = step.collisions.filter { !it.isWall }.maxByOrNull { it.intensity }
            val strongestWallHit = step.collisions.filter { it.isWall }.maxByOrNull { it.intensity }
            when {
                strongestMarbleHit != null -> soundEngine.playGlassClink(strongestMarbleHit.intensity, isWall = false)
                strongestWallHit != null -> soundEngine.playGlassClink(strongestWallHit.intensity, isWall = true)
            }
            if (step.newlyKnockedOut.isNotEmpty()) {
                soundEngine.playKnockoutChime()
            }
        }

        val newBursts = step.newlyKnockedOut.map { m ->
            KnockoutBurst(
                id = burstIdCounter++,
                x = m.x,
                y = m.y,
                color = m.style.swirlPrimary
            )
        }

        val gainedCount = step.newlyKnockedOut.size
        val nextP1 = if (current.currentPlayer == 1) current.player1Score + gainedCount else current.player1Score
        val nextP2 = if (current.currentPlayer == 2) current.player2Score + gainedCount else current.player2Score
        val nextWonThisShot = current.wonThisShot + gainedCount

        if (step.anyMoving) {
            _uiState.update {
                it.copy(
                    marbles = step.marbles,
                    bursts = agedBursts + newBursts,
                    player1Score = nextP1,
                    player2Score = nextP2,
                    wonThisShot = nextWonThisShot
                )
            }
        } else {
            resolveEndOfShot(
                previous = current,
                settledMarbles = step.marbles,
                bursts = agedBursts + newBursts,
                p1Score = nextP1,
                p2Score = nextP2,
                wonThisShot = nextWonThisShot
            )
        }
    }

    private fun resolveEndOfShot(
        previous: KancheUiState,
        settledMarbles: List<Marble>,
        bursts: List<KnockoutBurst>,
        p1Score: Int,
        p2Score: Int,
        wonThisShot: Int
    ) {
        val striker = settledMarbles.first { it.isStriker }
        val remainingTargets = settledMarbles.count { !it.isStriker && !it.isCollected }
        val isFoul = KanchePhysics.isInsideChalkCircle(striker.x, striker.y)

        // 1. Check if all target marbles are cleared!
        if (remainingTargets == 0) {
            if (previous.isSoundEnabled) soundEngine.playWinChime()
            val outcome = when (previous.mode) {
                KancheMode.CHALLENGE_1P -> KancheMatchOutcome.CHALLENGE_WON
                KancheMode.PASS_AND_PLAY_2P -> when {
                    p1Score > p2Score -> KancheMatchOutcome.PLAYER_1_WINS
                    p2Score > p1Score -> KancheMatchOutcome.PLAYER_2_WINS
                    else -> KancheMatchOutcome.TIE
                }
                null -> null
            }
            _uiState.update {
                it.copy(
                    marbles = settledMarbles,
                    bursts = bursts,
                    isSimulating = false,
                    player1Score = p1Score,
                    player2Score = p2Score,
                    wonThisShot = wonThisShot,
                    matchOutcome = outcome,
                    isFoulBanner = false,
                    isBonusTurnBanner = false,
                    statusMessage = "शानदार! सभी कंचे जीत लिए गए • Circle Cleared!"
                )
            }
            return
        }

        // 2. Check Foul: Striker stopped inside the chalk circle
        if (isFoul) {
            if (previous.isSoundEnabled) soundEngine.playFoulBuzz()
            val resetMarbles = resetStrikerPosition(settledMarbles)
            val nextPlayer = if (previous.mode == KancheMode.PASS_AND_PLAY_2P) {
                if (previous.currentPlayer == 1) 2 else 1
            } else {
                1
            }
            val outOfShots = previous.mode == KancheMode.CHALLENGE_1P && previous.shotsRemaining <= 0
            _uiState.update {
                it.copy(
                    marbles = resetMarbles,
                    bursts = bursts,
                    isSimulating = false,
                    currentPlayer = nextPlayer,
                    player1Score = p1Score,
                    player2Score = p2Score,
                    wonThisShot = 0,
                    strikerOnBaseline = true,
                    isFoulBanner = true,
                    isBonusTurnBanner = false,
                    matchOutcome = if (outOfShots) KancheMatchOutcome.CHALLENGE_OUT_OF_SHOTS else null,
                    statusMessage = if (previous.mode == KancheMode.PASS_AND_PLAY_2P) {
                        "फाउल! अंटा घेरे में रुक गया • Foul! Now Player $nextPlayer's turn."
                    } else {
                        "फाउल! अंटा घेरे के अंदर रुक गया • Foul! Striker returned to baseline."
                    }
                )
            }
            return
        }

        // 3. Bonus Turn if player knocked out at least 1 marble!
        if (wonThisShot >= 1) {
            val bonusShots = if (previous.mode == KancheMode.CHALLENGE_1P) {
                previous.shotsRemaining + 1
            } else {
                previous.shotsRemaining
            }
            val actorLabel = if (previous.mode == KancheMode.PASS_AND_PLAY_2P) {
                "Player ${previous.currentPlayer}"
            } else {
                "You"
            }
            _uiState.update {
                it.copy(
                    marbles = settledMarbles,
                    bursts = bursts,
                    isSimulating = false,
                    player1Score = p1Score,
                    player2Score = p2Score,
                    shotsRemaining = bonusShots,
                    wonThisShot = wonThisShot,
                    strikerOnBaseline = false,
                    isFoulBanner = false,
                    isBonusTurnBanner = true,
                    statusMessage = "बोनस बारी! $actorLabel knocked out $wonThisShot marble${if (wonThisShot > 1) "s" else ""} — Shoot again!"
                )
            }
            return
        }

        // 4. Missed shot -> return striker to baseline & pass turn (or check 1P out of shots)
        val resetMarbles = resetStrikerPosition(settledMarbles)
        if (previous.mode == KancheMode.CHALLENGE_1P) {
            val outOfShots = previous.shotsRemaining <= 0
            _uiState.update {
                it.copy(
                    marbles = resetMarbles,
                    bursts = bursts,
                    isSimulating = false,
                    player1Score = p1Score,
                    wonThisShot = 0,
                    strikerOnBaseline = true,
                    isFoulBanner = false,
                    isBonusTurnBanner = false,
                    matchOutcome = if (outOfShots) KancheMatchOutcome.CHALLENGE_OUT_OF_SHOTS else null,
                    statusMessage = if (outOfShots) {
                        "मौके खत्म! आपने $p1Score/${KancheConstants.TARGET_MARBLE_COUNT} कंचे जीते।"
                    } else {
                        "कोई बात नहीं! फिर से निशाना लगाएं • ${previous.shotsRemaining} shots left."
                    }
                )
            }
        } else {
            val nextPlayer = if (previous.currentPlayer == 1) 2 else 1
            _uiState.update {
                it.copy(
                    marbles = resetMarbles,
                    bursts = bursts,
                    isSimulating = false,
                    currentPlayer = nextPlayer,
                    player1Score = p1Score,
                    player2Score = p2Score,
                    wonThisShot = 0,
                    strikerOnBaseline = true,
                    isFoulBanner = false,
                    isBonusTurnBanner = false,
                    statusMessage = "Player $nextPlayer की बारी • Drag striker back & knock marbles out!"
                )
            }
        }
    }

    private fun resetStrikerPosition(marbles: List<Marble>): List<Marble> =
        marbles.map { m ->
            if (m.isStriker) {
                m.copy(
                    x = KancheConstants.CIRCLE_CENTER_X,
                    y = KancheConstants.SHOOTER_LINE_Y,
                    vx = 0f,
                    vy = 0f
                )
            } else {
                m
            }
        }
}
