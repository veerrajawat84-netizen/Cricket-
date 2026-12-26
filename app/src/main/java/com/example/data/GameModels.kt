package com.example.data

import androidx.compose.ui.graphics.Color

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी")
}

enum class Difficulty(val aiSkill: Float) {
    EASY(0.35f),
    MEDIUM(0.62f),
    HARD(0.88f)
}

enum class GraphicsQuality(val crowdMultiplier: Float, val showParticles: Boolean, val showLightCones: Boolean) {
    LOW(0.35f, false, false),
    MEDIUM(0.65f, true, false),
    HIGH(1.0f, true, true)
}

enum class TimeOfDay { DAY, NIGHT }

enum class MatchFormat(val shortLabel: String, val ballLabel: String, val defaultOvers: Int, val isRedBall: Boolean) {
    T20("T20", "WHITE BALL", 5, false),
    ODI("ODI", "WHITE BALL", 10, false),
    TEST("TEST", "RED BALL", 6, true)
}

enum class LeadershipRole(val titleEn: String, val badge: String) {
    PLAYER("PLAYER", ""),
    VICE_CAPTAIN("VICE-CAPTAIN", "VC"),
    CAPTAIN("CAPTAIN", "C")
}

enum class FormStatus(val labelEn: String, val labelHi: String, val symbol: String) {
    PRIME("PRIME", "प्राइम", "★"),
    HOT("HOT", "हॉट", "▲"),
    STEADY("STEADY", "स्टेडी", "●"),
    COLD("COLD", "कोल्ड", "◆"),
    DOWN("DOWN", "डाउन", "▼")
}

data class WorldTourStop(
    val id: String,
    val opponentTeamId: String,
    val countryEn: String,
    val countryHi: String,
    val venueEn: String,
    val format: MatchFormat,
    val rewardCoins: Int,
    val requiredAvg: Float = 0f
)

enum class ShotType(val power: Float, val loftFactor: Float, val timingWindow: Float, val baseAngleDeg: Float) {
    DEFEND(0.28f, 0.08f, 0.19f, 0f),
    STRAIGHT_DRIVE(0.76f, 0.16f, 0.15f, 0f),
    COVER_DRIVE(0.78f, 0.18f, 0.15f, -38f),
    PULL(0.88f, 0.34f, 0.13f, 58f),
    SWEEP(0.74f, 0.22f, 0.14f, 68f),
    LOFT(1.12f, 0.68f, 0.11f, 0f)
}

enum class DeliveryType(val speedKph: Float, val swingAmount: Float, val spinAmount: Float, val bounceFactor: Float, val staminaCost: Float) {
    FAST(144f, 0.45f, 0.08f, 1.05f, 0.10f),
    MEDIUM(128f, 0.65f, 0.18f, 0.96f, 0.07f),
    SPIN(88f, 0.12f, 1.15f, 0.84f, 0.04f),
    OUTSWING(136f, 1.10f, 0.10f, 0.98f, 0.09f),
    YORKER(140f, 0.30f, 0.05f, 0.72f, 0.11f),
    BOUNCER(146f, 0.20f, 0.08f, 1.24f, 0.12f)
}

enum class FieldPreset { ATTACKING, BALANCED, DEFENSIVE }

enum class MatchMode { QUICK_MATCH, TOURNAMENT, MY_PLAYER_CAREER, PRACTICE_BATTING, PRACTICE_BOWLING, PRACTICE_FIELDING }

enum class PlayerRole { BATSMAN, ALL_ROUNDER, BOWLER, WICKET_KEEPER }

enum class BowlerStyle { FAST, MEDIUM, SPIN }

enum class TimingRating { PERFECT, GOOD, EARLY, LATE, MISS }

enum class TossChoice { BAT, BOWL }

enum class WicketType { BOWLED, CAUGHT, LBW, RUN_OUT }

enum class BallPhase {
    PRE_DELIVERY,
    RUN_UP,
    BALL_BOWLED,
    BALL_IN_PLAY,
    FIELDING_RETURN,
    BALL_DEAD
}

enum class CameraAngle(val labelEn: String, val labelHi: String) {
    BROADCAST("TV CAM", "टीवी कैम"),
    BEHIND_BATTER("BAT POV", "बैट कैम"),
    BOWLER_RUNUP("BOWL CAM", "बॉल कैम"),
    HIGH_DRONE("DRONE", "ड्रोन")
}

enum class Footwork(val labelEn: String, val labelHi: String) {
    FRONT("FRONT", "फ्रंट"),
    BACK("BACK", "बैक")
}

enum class BowlingSide(val labelEn: String) {
    OVER("OVER"),
    AROUND("AROUND")
}

enum class CareerTier(
    val order: Int,
    val titleEn: String,
    val titleHi: String,
    val formatEn: String,
    val requiredRuns: Int,
    val requiredMatches: Int,
    val defaultOvers: Int,
    val matchRewardCoins: Int,
    val minAge: Int,
    val contractTitle: String,
    val annualSalaryCr: Float,
    val requiredAvg: Float = 0f,
    val requiredWickets: Int = 0,
    val requiredRating: Int = 50,
    val requiredFormAvg: Float = 0f
) {
    CLUB_CRICKET(0, "Club Cricket", "क्लब क्रिकेट", "CLUB T20", 0, 0, 2, 45, 13, "Club Kit Stipend", 0.02f, 0f, 0, 45, 0f),
    UNDER_14(1, "Under-14", "अंडर-14", "U-14 CUP", 25, 1, 2, 65, 14, "District U-14 Retainer", 0.05f, 20f, 0, 52, 16f),
    UNDER_15(2, "Under-15", "अंडर-15", "U-15 ZONE", 60, 2, 3, 85, 15, "Academy Scholarship", 0.10f, 24f, 0, 55, 20f),
    UNDER_19(3, "Under-19", "अंडर-19", "U-19 STATE", 110, 3, 3, 115, 17, "Youth State Contract", 0.22f, 28f, 1, 59, 24f),
    STATE_SENIOR(4, "State Trophy", "स्टेट ट्रॉफी", "STATE T20", 175, 5, 5, 150, 19, "Senior State Fee", 0.45f, 30f, 2, 63, 26f),
    RANJI_TROPHY(5, "Ranji Trophy", "रणजी ट्रॉफी", "FIRST-CLASS", 240, 6, 5, 190, 20, "First-Class Central", 0.85f, 33f, 3, 67, 29f),
    U19_IPL(6, "U-19 IPL", "U-19 IPL", "YOUTH T20", 310, 7, 5, 240, 21, "Emerging League Deal", 1.50f, 35f, 4, 71, 31f),
    PREMIER_T20_LEAGUE(7, "IPL T20", "IPL T20", "FRANCHISE", 420, 9, 5, 320, 22, "Pro Franchise Contract", 5.00f, 38f, 5, 75, 34f),
    INDIA_A(8, "India A", "इंडिया A", "A-SERIES", 550, 11, 5, 390, 24, "India A Tour Fee", 8.50f, 40f, 7, 79, 36f),
    NATIONAL_TEAM(9, "International", "इंटरनेशनल", "INTL XI", 680, 13, 5, 500, 25, "Grade-A Central Deal", 15.00f, 42f, 9, 83, 38f);

    val isIplStage: Boolean
        get() = this == U19_IPL || this == PREMIER_T20_LEAGUE
}

data class Stadium(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val cityEn: String,
    val cityHi: String,
    val bounceMultiplier: Float,
    val spinMultiplier: Float,
    val boundaryRadius: Float,
    val pitchTint: Color,
    val standAccent: Color,
    val drawableRes: Int
)

data class Player(
    val id: String,
    val name: String,
    val jerseyNumber: Int,
    val role: PlayerRole,
    val bowlerStyle: BowlerStyle,
    val batRating: Int,
    val bowlRating: Int,
    val fieldRating: Int,
    val skinTone: Color
)

data class Team(
    val id: String,
    val code: String,
    val nameEn: String,
    val nameHi: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val overallRating: Int,
    val emblemStyle: Int,
    val squad: List<Player>
)

data class GameSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val adaptiveAi: Boolean = true,
    val graphics: GraphicsQuality = GraphicsQuality.HIGH,
    val timeOfDay: TimeOfDay = TimeOfDay.NIGHT,
    val sfxEnabled: Boolean = true,
    val commentaryEnabled: Boolean = true,
    val customBowlerSpeed: Float = 1.0f,
    val customTimingWindow: Float = 1.0f,
    val customAiAggression: Float = 1.0f
)

data class CareerProfile(
    val playerName: String = "Rookie Star",
    val jerseyNumber: Int = 18,
    val role: PlayerRole = PlayerRole.ALL_ROUNDER,
    val bowlerStyle: BowlerStyle = BowlerStyle.FAST,
    val skinToneIndex: Int = 1,
    val teamId: String = "DOM_MUM",
    val skillPower: Int = 54,
    val skillTiming: Int = 56,
    val skillSpeed: Int = 54,
    val skillAccuracy: Int = 54,
    val xpPoints: Int = 2,
    val matchesPlayed: Int = 0,
    val matchesWon: Int = 0,
    val totalRuns: Int = 0,
    val totalWickets: Int = 0,
    val highestScore: Int = 0,
    val totalSixes: Int = 0,
    val totalFours: Int = 0,
    val tournamentsWon: Int = 0,
    val unlockedAchievements: Set<String> = emptySet(),
    val coins: Int = 100,
    val longestSixMeters: Int = 0,
    val seasonNumber: Int = 1,
    val pressAnsweredCount: Int = 0,
    val formScores: List<Int> = emptyList(),
    val currentTier: CareerTier = CareerTier.CLUB_CRICKET,
    val activeTier: CareerTier = CareerTier.CLUB_CRICKET,
    val age: Int = 13,
    val contractSalaryCr: Float = 0.02f,
    val totalSalaryEarnedCr: Float = 0f,
    val contractTeamId: String? = null,
    val isRetired: Boolean = false,
    val isMyPlayerOnly: Boolean = true,
    val battingHand: String = "RIGHT",
    val activeContractTitle: String = "Club Kit Stipend",
    val signedSponsorIds: Set<String> = emptySet(),
    val ownedGearIds: Set<String> = emptySet(),
    val totalEarningsCoins: Int = 0,
    val homeState: String = "Mumbai",
    val leadershipRole: LeadershipRole = LeadershipRole.PLAYER,
    val captainOfferPending: LeadershipRole? = null,
    val selectedFormat: MatchFormat = MatchFormat.T20,
    val seriesRound: Int = 0, // 0,1,2 = League, 3 = Semi-Final, 4 = Final
    val seriesWins: Int = 0,
    val testRuns: Int = 0,
    val odiRuns: Int = 0,
    val t20Runs: Int = 0,
    val testWickets: Int = 0,
    val odiWickets: Int = 0,
    val t20Wickets: Int = 0,
    val newsFeed: List<String> = emptyList(),
    val pendingInterview: Boolean = false,
    val worldTourCompletedIds: Set<String> = emptySet()
) {
    val overallRating: Int
        get() = ((skillPower + skillTiming + skillSpeed + skillAccuracy) / 4).coerceIn(45, 99)

    val totalAllFormatRuns: Int
        get() = maxOf(totalRuns, testRuns + odiRuns + t20Runs)

    val totalAllFormatWickets: Int
        get() = maxOf(totalWickets, testWickets + odiWickets + t20Wickets)

    val battingAverage: Float
        get() = if (matchesPlayed > 0) totalRuns.toFloat() / matchesPlayed else 0f

    val recentFormAverage: Float
        get() = if (formScores.isNotEmpty()) formScores.average().toFloat() else 0f

    val formStatus: FormStatus
        get() = when {
            matchesPlayed == 0 -> FormStatus.STEADY
            recentFormAverage >= 46f -> FormStatus.PRIME
            recentFormAverage >= 34f -> FormStatus.HOT
            recentFormAverage >= 20f -> FormStatus.STEADY
            recentFormAverage >= 10f -> FormStatus.COLD
            else -> FormStatus.DOWN
        }

    val indiaSelectionChancePct: Int
        get() {
            val tierPart = (currentTier.order.toFloat() / 9f) * 35f
            val avgPart = (battingAverage / 42f).coerceIn(0f, 1f) * 25f
            val formPart = (recentFormAverage / 44f).coerceIn(0f, 1f) * 20f
            val ovrPart = ((overallRating - 48f) / 36f).coerceIn(0f, 1f) * 15f
            val leadBonus = when (leadershipRole) {
                LeadershipRole.CAPTAIN -> 5f
                LeadershipRole.VICE_CAPTAIN -> 3f
                else -> 0f
            }
            return (tierPart + avgPart + formPart + ovrPart + leadBonus).toInt().coerceIn(5, 99)
        }

    val seriesStageLabel: String
        get() = when (seriesRound) {
            3 -> "SEMI-FINAL"
            4 -> "FINAL"
            else -> "LEAGUE M${seriesRound + 1}"
        }

    /**
     * Strict performance-based selection check (NEVER promotes by time/matches alone).
     * Bowlers qualify with wickets + rating; batters/all-rounders qualify with runs + average + form + rating.
     */
    fun checkSelectionEligibility(nextTier: CareerTier): SelectionStatus {
        val isBowler = role == PlayerRole.BOWLER
        val reqRuns = if (isBowler) (nextTier.requiredRuns * 0.35f).toInt() else nextTier.requiredRuns
        val reqAvg = if (isBowler) 8f else nextTier.requiredAvg
        val reqWkts = when (role) {
            PlayerRole.BOWLER -> maxOf(1, nextTier.requiredWickets * 2)
            PlayerRole.ALL_ROUNDER -> nextTier.requiredWickets
            else -> 0
        }
        val reqForm = if (isBowler) 0f else nextTier.requiredFormAvg
        val reqRating = nextTier.requiredRating

        val matchesOk = matchesPlayed >= nextTier.requiredMatches
        val runsOk = totalRuns >= reqRuns
        val avgOk = battingAverage >= reqAvg
        val wktsOk = totalWickets >= reqWkts
        val ratingOk = overallRating >= reqRating
        val formOk = isBowler || recentFormAverage >= reqForm || highestScore >= (reqForm * 1.4f).toInt()
        val isEligible = matchesOk && runsOk && avgOk && wktsOk && ratingOk && formOk

        return SelectionStatus(
            isEligible = isEligible,
            matchesOk = matchesOk,
            runsOk = runsOk,
            requiredRuns = reqRuns,
            avgOk = avgOk,
            currentAvg = battingAverage,
            requiredAvg = reqAvg,
            wktsOk = wktsOk,
            requiredWickets = reqWkts,
            ratingOk = ratingOk,
            requiredRating = reqRating,
            formOk = formOk,
            currentForm = recentFormAverage,
            requiredForm = reqForm
        )
    }
}

data class SelectionStatus(
    val isEligible: Boolean,
    val matchesOk: Boolean,
    val runsOk: Boolean,
    val requiredRuns: Int,
    val avgOk: Boolean,
    val currentAvg: Float,
    val requiredAvg: Float,
    val wktsOk: Boolean,
    val requiredWickets: Int,
    val ratingOk: Boolean,
    val requiredRating: Int,
    val formOk: Boolean,
    val currentForm: Float,
    val requiredForm: Float
)

data class SponsorDeal(
    val id: String,
    val brandName: String,
    val categoryEn: String,
    val categoryHi: String,
    val requiredTierOrder: Int,
    val requiredRuns: Int,
    val signingBonusCoins: Int,
    val perMatchBonusCoins: Int,
    val annualValueCr: Float
)

data class GearItem(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val categoryEn: String,
    val costCoins: Int,
    val powerBoost: Int = 0,
    val timingBoost: Int = 0,
    val speedBoost: Int = 0,
    val accuracyBoost: Int = 0
)

data class Achievement(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val descEn: String,
    val descHi: String,
    val xpReward: Int
)

data class BatterMatchStat(
    val playerId: String,
    val name: String,
    val runs: Int = 0,
    val balls: Int = 0,
    val fours: Int = 0,
    val sixes: Int = 0,
    val isOut: Boolean = false,
    val dismissalText: String = "not out"
) {
    val strikeRate: Float
        get() = if (balls > 0) (runs * 100f) / balls else 0f
}

data class BowlerMatchStat(
    val playerId: String,
    val name: String,
    val legalBalls: Int = 0,
    val runsConceded: Int = 0,
    val wickets: Int = 0,
    val wides: Int = 0,
    val noBalls: Int = 0
) {
    val oversText: String
        get() = "${legalBalls / 6}.${legalBalls % 6}"

    val economy: Float
        get() = if (legalBalls > 0) (runsConceded * 6f) / legalBalls else 0f
}

data class BallEvent(
    val over: Int,
    val ballInOver: Int,
    val runsOffBat: Int,
    val extras: Int,
    val isWide: Boolean,
    val isNoBall: Boolean,
    val isWicket: Boolean,
    val wicketType: WicketType? = null,
    val batterName: String,
    val bowlerName: String,
    val label: String,
    val shotAngleDeg: Float = 0f,
    val distanceMeters: Float = 0f,
    val commentaryEn: String = "",
    val commentaryHi: String = ""
)

data class FallOfWicket(
    val wicketNumber: Int,
    val score: Int,
    val overText: String,
    val batterName: String
)

data class InningsState(
    val battingTeamId: String,
    val bowlingTeamId: String,
    val runs: Int = 0,
    val wickets: Int = 0,
    val legalBalls: Int = 0,
    val wides: Int = 0,
    val noBalls: Int = 0,
    val partnershipRuns: Int = 0,
    val partnershipBalls: Int = 0,
    val strikerIndex: Int = 0,
    val nonStrikerIndex: Int = 1,
    val nextBatterIndex: Int = 2,
    val currentBowlerIndex: Int = 7,
    val battingStats: Map<String, BatterMatchStat> = emptyMap(),
    val bowlingStats: Map<String, BowlerMatchStat> = emptyMap(),
    val recentBalls: List<BallEvent> = emptyList(),
    val allEvents: List<BallEvent> = emptyList(),
    val fallOfWickets: List<FallOfWicket> = emptyList()
) {
    val oversText: String
        get() = "${legalBalls / 6}.${legalBalls % 6}"

    val runRate: Float
        get() = if (legalBalls > 0) (runs * 6f) / legalBalls else 0f

    val totalExtras: Int
        get() = wides + noBalls
}

data class MatchRecord(
    val id: String,
    val dateLabel: String,
    val playerTeamCode: String,
    val opponentTeamCode: String,
    val playerScore: String,
    val opponentScore: String,
    val overs: Int,
    val won: Boolean,
    val tied: Boolean,
    val summaryEn: String,
    val summaryHi: String
)

data class TournamentFixture(
    val round: Int, // 0 = QF, 1 = SF, 2 = Final
    val slot: Int,
    val teamAId: String,
    val teamBId: String,
    val winnerId: String? = null,
    val scoreLine: String = ""
)

data class TournamentState(
    val active: Boolean = false,
    val playerTeamId: String = "IND_BLUE",
    val oversPerMatch: Int = 5,
    val currentRound: Int = 0,
    val fixtures: List<TournamentFixture> = emptyList(),
    val championId: String? = null
)

data class MatchConfig(
    val mode: MatchMode = MatchMode.QUICK_MATCH,
    val playerTeamId: String = "IND_BLUE",
    val opponentTeamId: String = "AUS_GOLD",
    val stadiumId: String = "emerald_oval",
    val overs: Int = 5,
    val timeOfDay: TimeOfDay = TimeOfDay.NIGHT,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val format: MatchFormat = MatchFormat.T20,
    val seriesLabel: String = "",
    val worldTourStopId: String? = null
)

data class FielderVisual(
    val id: Int,
    val x: Float, // meters, -65..65
    val z: Float, // meters, -22..68 (0 = striker, 20.12 = bowler)
    val baseX: Float,
    val baseZ: Float,
    val isKeeper: Boolean = false,
    val isDiving: Boolean = false,
    val hasBall: Boolean = false,
    val runCycle: Float = 0f
)

data class Particle(
    val x: Float,
    val y: Float,
    val z: Float,
    val vx: Float,
    val vy: Float,
    val vz: Float,
    val life: Float,
    val maxLife: Float,
    val color: Color,
    val size: Float
)

data class TrailPoint(
    val x: Float,
    val y: Float,
    val z: Float
)

data class StumpDebris(
    val x: Float,
    val y: Float,
    val z: Float,
    val vx: Float,
    val vy: Float,
    val vz: Float,
    val rot: Float,
    val vRot: Float,
    val isBail: Boolean
)

data class LivePhysicsState(
    val phase: BallPhase = BallPhase.PRE_DELIVERY,
    // Ball 3D coordinates (meters): x = lateral (-=offside for RHB), y = height, z = down pitch (0=striker stumps, 20.12=bowler stumps)
    val ballX: Float = 0f,
    val ballY: Float = 1.6f,
    val ballZ: Float = 21f,
    val ballVx: Float = 0f,
    val ballVy: Float = 0f,
    val ballVz: Float = 0f,
    val ballTrail: List<TrailPoint> = emptyList(),
    val ballBounced: Boolean = false,
    val ballHitBat: Boolean = false,
    val ballCaughtOnFull: Boolean = false,
    val ballCrossedBoundary: Boolean = false,
    val ballActiveTime: Float = 0f,
    // Bowler
    val bowlerX: Float = -0.7f,
    val bowlerZ: Float = 26f,
    val bowlerArmAngle: Float = 0f,
    val bowlerStride: Float = 0f,
    val bowlerStamina: Float = 1.0f,
    // Batsman & Non-striker
    val batsmanX: Float = 0f,
    val batsmanZ: Float = 1.0f,
    val batsmanSwingProgress: Float = 0f,
    val batsmanShot: ShotType = ShotType.STRAIGHT_DRIVE,
    val nonStrikerZ: Float = 18.8f,
    val runningBetweenWickets: Boolean = false,
    val runTripProgress: Float = 0f, // 0..1 between ends
    val runsCompletedThisBall: Int = 0,
    val battingAimDeg: Float = 0f,
    // Bowling target & meter
    val targetX: Float = 0.05f, // -0.9..0.9 meters across stumps
    val targetZ: Float = 5.4f,  // 1.0..11.5 meters from striker
    val selectedDelivery: DeliveryType = DeliveryType.FAST,
    val bowlingMeterPos: Float = 0.5f,
    val bowlingMeterDir: Float = 1f,
    val bowlingMeterActive: Boolean = false,
    val deliverySpeedKph: Float = 138f,
    val deliverySwing: Float = 0f,
    val deliverySpin: Float = 0f,
    // Fielders & effects
    val fielders: List<FielderVisual> = emptyList(),
    val activeFielderIdx: Int = -1,
    val ballThrownToEnd: Int = 0, // 0=striker, 1=bowler
    val throwInFlight: Boolean = false,
    val stumpsBroken: Boolean = false,
    val stumpDebris: List<StumpDebris> = emptyList(),
    val particles: List<Particle> = emptyList(),
    val cameraShake: Float = 0f,
    val cameraZoom: Float = 1f,
    val cameraPanX: Float = 0f,
    val crowdExcitement: Float = 0.15f,
    // Timing & Prompts
    val lastTiming: TimingRating? = null,
    val swingRequested: Boolean = false,
    val selectedShot: ShotType = ShotType.STRAIGHT_DRIVE,
    val catchPromptActive: Boolean = false,
    val catchPromptTimer: Float = 0f,
    val bannerTextEn: String = "",
    val bannerTextHi: String = "",
    val bannerColor: Color = Color(0xFFF5B727),
    val bannerAlpha: Float = 0f,
    val deadTimer: Float = 0f,
    // Practice counters
    val practiceBalls: Int = 0,
    val practiceScore: Int = 0,
    val practiceStreak: Int = 0,
    val practiceBestStreak: Int = 0,
    val fieldingPracticeTargetX: Float = 0f,
    val fieldingPracticeTargetZ: Float = 16f,
    // Broadcast realism VFX & advanced controls
    val bounceMarkX: Float = 0f,
    val bounceMarkZ: Float = 5f,
    val bounceMarkAlpha: Float = 0f,
    val lastShotDistanceMeters: Float = 0f,
    val cameraAngle: CameraAngle = CameraAngle.BEHIND_BATTER,
    val footwork: Footwork = Footwork.FRONT,
    val bowlingSide: BowlingSide = BowlingSide.OVER,
    val curveAmount: Float = 0f, // -1f (in-swing/off-spin) .. +1f (out-swing/leg-spin)
    val predictedLengthLabel: String = "GOOD",
    val predictedBounceX: Float = 0f,
    val predictedBounceZ: Float = 5.2f,
    val lastTimingDeltaMs: Int = 0
)

sealed interface AppScreen {
    data object MainMenu : AppScreen
    data class MatchSetup(val fromTournament: Boolean = false) : AppScreen
    data object TeamDirectory : AppScreen
    data object Tournament : AppScreen
    data object Career : AppScreen
    data object CreateCareer : AppScreen
    data object Auction : AppScreen
    data object Practice : AppScreen
    data object Profile : AppScreen
    data object Settings : AppScreen
    data object MatchPlay : AppScreen
    data object MatchResult : AppScreen
}

data class AuctionPlayer(
    val id: String,
    val name: String,
    val role: PlayerRole,
    val bowlerStyle: BowlerStyle,
    val overallRating: Int,
    val basePriceCr: Float,
    val isOverseas: Boolean = false
)

data class AuctionLogEntry(
    val playerName: String,
    val teamId: String?, // null = UNSOLD
    val priceCr: Float
)

enum class AuctionMode {
    PLAYER_AUCTION, // Franchises bid FOR YOU and pay you salary!
    OWNER_AUCTION   // You bid as owner with ₹100 Cr purse to buy players
}

data class AuctionState(
    val mode: AuctionMode = AuctionMode.PLAYER_AUCTION,
    val userTeamId: String = "T20_MUM",
    val purseRemainingCr: Float = 100.0f,
    val squadBought: List<Pair<AuctionPlayer, Float>> = emptyList(),
    val pool: List<AuctionPlayer> = emptyList(),
    val currentIndex: Int = 0,
    val currentBidCr: Float = 0f,
    val highestBidderTeamId: String? = null,
    val countdownSec: Int = 6,
    val lotResolved: Boolean = false,
    val soldBannerEn: String = "",
    val soldBannerHi: String = "",
    val feed: List<AuctionLogEntry> = emptyList(),
    val playerBidLog: List<Pair<String, Float>> = emptyList(), // (teamId, bidCr) in Player Auction
    val playerSignedTeamId: String? = null,
    val playerFinalSalaryCr: Float = 0f,
    val finished: Boolean = false
) {
    val currentPlayer: AuctionPlayer?
        get() = pool.getOrNull(currentIndex)
}

enum class MatchPhase {
    TOSS_CALL,
    TOSS_FLIPPING,
    TOSS_DECISION,
    INNINGS_1,
    INNINGS_BREAK,
    INNINGS_2,
    COMPLETED
}

data class TossState(
    val userCalledHeads: Boolean = true,
    val resultIsHeads: Boolean = true,
    val userWon: Boolean = true,
    val flipProgress: Float = 0f,
    val winnerChoseBat: Boolean = true
)

data class MatchState(
    val config: MatchConfig = MatchConfig(),
    val phase: MatchPhase = MatchPhase.TOSS_CALL,
    val toss: TossState = TossState(),
    val playerBatsFirst: Boolean = true,
    val innings1: InningsState = InningsState("IND_BLUE", "AUS_GOLD"),
    val innings2: InningsState? = null,
    val currentInningsNumber: Int = 1,
    val fieldPreset: FieldPreset = FieldPreset.BALANCED,
    val physics: LivePhysicsState = LivePhysicsState(),
    val isPaused: Boolean = false,
    val showScorecardOverlay: Boolean = false,
    val winnerTeamId: String? = null,
    val isTie: Boolean = false,
    val playerOfMatchName: String = "",
    val playerOfMatchStat: String = "",
    val resultSummaryEn: String = "",
    val resultSummaryHi: String = "",
    val adaptiveAiOffset: Float = 0f
) {
    val activeInnings: InningsState
        get() = if (currentInningsNumber == 2 && innings2 != null) innings2 else innings1

    val isPlayerBatting: Boolean
        get() = when {
            config.mode == MatchMode.PRACTICE_BATTING -> true
            config.mode == MatchMode.PRACTICE_BOWLING -> false
            config.mode == MatchMode.PRACTICE_FIELDING -> false
            else -> activeInnings.battingTeamId == config.playerTeamId
        }

    /**
     * In MY_PLAYER_CAREER mode, the user may ONLY control their own career player (squad index 0):
     * - Batting: only when strikerIndex == 0 and player is not out.
     * - Bowling: only when currentBowlerIndex == 0 (their own bowling over).
     */
    val isUserControllingActivePlayer: Boolean
        get() = if (config.mode != MatchMode.MY_PLAYER_CAREER) {
            true
        } else if (isPlayerBatting) {
            activeInnings.strikerIndex == 0 && activeInnings.battingStats["${config.playerTeamId}_p0"]?.isOut != true
        } else {
            activeInnings.currentBowlerIndex == 0
        }

    val targetRuns: Int?
        get() = if (currentInningsNumber == 2) innings1.runs + 1 else null

    val requiredRuns: Int?
        get() = targetRuns?.let { (it - activeInnings.runs).coerceAtLeast(0) }

    val remainingBalls: Int
        get() = (config.overs * 6 - activeInnings.legalBalls).coerceAtLeast(0)

    val requiredRunRate: Float?
        get() {
            val req = requiredRuns ?: return null
            if (remainingBalls <= 0) return if (req > 0) 99.9f else 0f
            return (req * 6f) / remainingBalls
        }
}
