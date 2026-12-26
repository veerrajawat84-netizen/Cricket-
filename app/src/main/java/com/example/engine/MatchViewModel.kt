package com.example.engine

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.CricketAudioEngine
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.*
import kotlin.random.Random

class MatchViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = LocalStorage(application)
    val audio = CricketAudioEngine(application)

    private val _screenStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.MainMenu))
    val screenStack: StateFlow<List<AppScreen>> = _screenStack.asStateFlow()

    val currentScreen: AppScreen
        get() = _screenStack.value.last()

    private val _settings = MutableStateFlow(GameSettings())
    val settings: StateFlow<GameSettings> = _settings.asStateFlow()

    private val _career = MutableStateFlow(CareerProfile())
    val career: StateFlow<CareerProfile> = _career.asStateFlow()

    private val _history = MutableStateFlow<List<MatchRecord>>(emptyList())
    val history: StateFlow<List<MatchRecord>> = _history.asStateFlow()

    private val _tournament = MutableStateFlow(TournamentState())
    val tournament: StateFlow<TournamentState> = _tournament.asStateFlow()

    private val _matchConfig = MutableStateFlow(MatchConfig())
    val matchConfig: StateFlow<MatchConfig> = _matchConfig.asStateFlow()

    private val _matchState = MutableStateFlow(MatchState())
    val matchState: StateFlow<MatchState> = _matchState.asStateFlow()

    private val _selectedDirectoryTeamId = MutableStateFlow("IND_BLUE")
    val selectedDirectoryTeamId: StateFlow<String> = _selectedDirectoryTeamId.asStateFlow()

    private val _auction = MutableStateFlow(AuctionState())
    val auction: StateFlow<AuctionState> = _auction.asStateFlow()

    private var simJob: Job? = null
    private var auctionJob: Job? = null
    private var currentDeliveryIsWide = false
    private var currentDeliveryIsNoBall = false
    private var currentDeliveryShotAngle = 0f
    private var currentBallMaxDist = 0f

    init {
        viewModelScope.launch {
            val loadedSettings = storage.loadSettings()
            _settings.value = loadedSettings
            syncAudio(loadedSettings)
            _matchConfig.update { it.copy(timeOfDay = loadedSettings.timeOfDay, difficulty = loadedSettings.difficulty) }
            _career.value = storage.loadCareer()
            _history.value = storage.loadHistory()
            _tournament.value = storage.loadTournament()
        }
    }

    private fun syncAudio(s: GameSettings) {
        audio.sfxEnabled = s.sfxEnabled
        audio.commentaryEnabled = s.commentaryEnabled
        audio.language = s.language
    }

    fun navigateTo(screen: AppScreen) {
        audio.playClick()
        _screenStack.update { it + screen }
    }

    fun popBack(): Boolean {
        if (_screenStack.value.size <= 1) return false
        audio.playClick()
        if (currentScreen == AppScreen.MatchPlay) {
            stopSimLoop()
        }
        if (currentScreen == AppScreen.Auction) {
            stopAuctionLoop()
        }
        _screenStack.update { it.dropLast(1) }
        return true
    }

    fun goHome() {
        audio.playClick()
        stopSimLoop()
        stopAuctionLoop()
        _screenStack.value = listOf(AppScreen.MainMenu)
    }

    fun selectDirectoryTeam(teamId: String) {
        audio.playClick()
        _selectedDirectoryTeamId.value = teamId
    }

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        audio.playClick()
        val updated = transform(_settings.value)
        _settings.value = updated
        syncAudio(updated)
        _matchConfig.update { it.copy(timeOfDay = updated.timeOfDay, difficulty = updated.difficulty) }
        viewModelScope.launch { storage.saveSettings(updated) }
    }

    fun updateMatchConfig(transform: (MatchConfig) -> MatchConfig) {
        audio.playClick()
        _matchConfig.update(transform)
    }

    fun updateCareerProfile(transform: (CareerProfile) -> CareerProfile) {
        audio.playClick()
        val updated = transform(_career.value)
        _career.value = updated
        viewModelScope.launch { storage.saveCareer(updated) }
    }

    fun upgradeSkill(skill: String) {
        val c = _career.value
        if (c.xpPoints <= 0) return
        val updated = when (skill) {
            "power" -> if (c.skillPower < 99) c.copy(skillPower = c.skillPower + 2, xpPoints = c.xpPoints - 1) else c
            "timing" -> if (c.skillTiming < 99) c.copy(skillTiming = c.skillTiming + 2, xpPoints = c.xpPoints - 1) else c
            "speed" -> if (c.skillSpeed < 99) c.copy(skillSpeed = c.skillSpeed + 2, xpPoints = c.xpPoints - 1) else c
            "accuracy" -> if (c.skillAccuracy < 99) c.copy(skillAccuracy = c.skillAccuracy + 2, xpPoints = c.xpPoints - 1) else c
            else -> c
        }
        if (updated != c) {
            audio.playClick()
            _career.value = updated
            viewModelScope.launch { storage.saveCareer(updated) }
        }
    }

    fun answerPressQuestion(boldChoice: Boolean) {
        audio.playClick()
        val c = _career.value
        val updated = if (boldChoice) {
            c.copy(
                xpPoints = c.xpPoints + 2,
                coins = c.coins + 40,
                pressAnsweredCount = c.pressAnsweredCount + 1
            )
        } else {
            c.copy(
                xpPoints = c.xpPoints + 1,
                coins = c.coins + 60,
                pressAnsweredCount = c.pressAnsweredCount + 1
            )
        }
        _career.value = updated
        viewModelScope.launch { storage.saveCareer(updated) }
    }

    private fun promoteCareerIfEligible(c: CareerProfile): CareerProfile {
        var cur = c
        val tiers = CareerTier.entries.sortedBy { it.order }
        for (tier in tiers) {
            if (tier.order > cur.currentTier.order && cur.checkSelectionEligibility(tier).isEligible) {
                val tierTeams = GameCatalog.teamsForTier(tier)
                val nextTeamId = if (tierTeams.any { it.id == cur.teamId }) cur.teamId else tierTeams.first().id
                cur = cur.copy(
                    currentTier = tier,
                    activeTier = tier,
                    teamId = nextTeamId,
                    age = maxOf(cur.age, tier.minAge),
                    activeContractTitle = tier.contractTitle,
                    contractSalaryCr = maxOf(cur.contractSalaryCr, tier.annualSalaryCr),
                    xpPoints = cur.xpPoints + 2,
                    coins = cur.coins + tier.matchRewardCoins,
                    totalEarningsCoins = cur.totalEarningsCoins + tier.matchRewardCoins
                )
            }
        }
        return cur
    }

    private fun sponsorBonusPerMatch(c: CareerProfile): Int =
        GameCatalog.sponsorCatalog.filter { it.id in c.signedSponsorIds }.sumOf { it.perMatchBonusCoins }

    fun createOwnCareer(
        name: String,
        jersey: Int,
        battingHand: String,
        role: PlayerRole,
        bowlerStyle: BowlerStyle,
        skinIndex: Int,
        homeTeamId: String,
        myPlayerOnly: Boolean,
        homeState: String = "Mumbai"
    ) {
        audio.playCrowdRoar(big = false)
        val fresh = CareerProfile(
            playerName = name.ifBlank { "Rookie Star" },
            jerseyNumber = jersey.coerceIn(1, 99),
            battingHand = battingHand,
            role = role,
            bowlerStyle = bowlerStyle,
            skinToneIndex = skinIndex,
            teamId = homeTeamId,
            homeState = homeState,
            age = 13,
            currentTier = CareerTier.CLUB_CRICKET,
            activeTier = CareerTier.CLUB_CRICKET,
            activeContractTitle = CareerTier.CLUB_CRICKET.contractTitle,
            contractSalaryCr = CareerTier.CLUB_CRICKET.annualSalaryCr,
            isMyPlayerOnly = true,
            coins = 150,
            newsFeed = listOf("NEW STAR: ${name.ifBlank { "Rookie Star" }} ($homeState) joins Club Cricket at Age 13!")
        )
        _career.value = fresh
        val domTeams = GameCatalog.teamsForTier(CareerTier.CLUB_CRICKET)
        _matchConfig.update {
            it.copy(
                playerTeamId = homeTeamId,
                opponentTeamId = domTeams.firstOrNull { t -> t.id != homeTeamId }?.id ?: domTeams.last().id,
                overs = CareerTier.CLUB_CRICKET.defaultOvers
            )
        }
        viewModelScope.launch { storage.saveCareer(fresh) }
        _screenStack.update {
            val base = it.filterNot { s -> s == AppScreen.CreateCareer }
            if (base.lastOrNull() == AppScreen.Career) base else base + AppScreen.Career
        }
    }

    fun toggleMyPlayerOnly() {
        // Locked to My Player Only in Career Mode — user cannot control teammates.
        val updated = _career.value.copy(isMyPlayerOnly = true)
        _career.value = updated
        viewModelScope.launch { storage.saveCareer(updated) }
    }

    fun selectCareerFormat(format: MatchFormat) {
        audio.playClick()
        val updated = _career.value.copy(selectedFormat = format)
        _career.value = updated
        viewModelScope.launch { storage.saveCareer(updated) }
    }

    fun respondToCaptainOffer(accept: Boolean) {
        val c = _career.value
        val offer = c.captainOfferPending ?: return
        audio.playCrowdRoar(big = accept)
        val newsLine = if (accept) {
            "BREAKING: ${c.playerName} (${c.homeState}) appointed ${offer.titleEn}!"
        } else {
            "${c.playerName} declines ${offer.titleEn} role to focus on game."
        }
        val updated = c.copy(
            leadershipRole = if (accept) offer else c.leadershipRole,
            captainOfferPending = null,
            newsFeed = (listOf(newsLine) + c.newsFeed).take(12)
        )
        _career.value = updated
        viewModelScope.launch { storage.saveCareer(updated) }
    }

    fun dismissPendingInterview() {
        val updated = _career.value.copy(pendingInterview = false)
        _career.value = updated
        viewModelScope.launch { storage.saveCareer(updated) }
    }

    fun startWorldTourMatch(stop: WorldTourStop) {
        audio.playCrowdRoar(big = false)
        val cfg = _matchConfig.value.copy(
            mode = MatchMode.MY_PLAYER_CAREER,
            playerTeamId = "IND_BLUE",
            opponentTeamId = stop.opponentTeamId,
            overs = stop.format.defaultOvers,
            timeOfDay = if (stop.format.isRedBall) TimeOfDay.DAY else _settings.value.timeOfDay,
            difficulty = _settings.value.difficulty,
            format = stop.format,
            seriesLabel = "INDIA TOUR • ${stop.countryEn.uppercase()} (${stop.format.shortLabel})",
            worldTourStopId = stop.id
        )
        _matchConfig.value = cfg
        startMatch(cfg)
    }

    private fun checkCoachCaptaincyOffer(c: CareerProfile): LeadershipRole? {
        if (c.captainOfferPending != null) return c.captainOfferPending
        return when {
            c.leadershipRole == LeadershipRole.PLAYER && c.matchesPlayed >= 2 && c.battingAverage >= 26f ->
                LeadershipRole.VICE_CAPTAIN
            c.leadershipRole == LeadershipRole.VICE_CAPTAIN && c.matchesPlayed >= 4 && c.battingAverage >= 32f ->
                LeadershipRole.CAPTAIN
            else -> null
        }
    }

    private fun buildMatchNewsHeadline(c: CareerProfile, runs: Int, wkts: Int, won: Boolean, stage: String): String {
        return when {
            runs >= 50 -> "NEWS: ${c.playerName} (${c.homeState}) smashes $runs*! India call-up chance ${c.indiaSelectionChancePct}%!"
            wkts >= 3 -> "NEWS: Fiery spell! ${c.playerName} grabs $wkts wickets in $stage!"
            stage == "FINAL" && won -> "CHAMPION: ${c.playerName} lifts trophy in the ${c.activeTier.titleEn} FINAL!"
            c.formStatus == FormStatus.PRIME -> "HOT BUZZ: ${c.playerName} is in PRIME form (${c.recentFormAverage.toInt()} avg)!"
            won -> "${c.playerName} shines ($runs R) as ${GameCatalog.teamById(c.teamId).code} wins $stage."
            else -> "${c.playerName} scores $runs R in $stage — needs stronger run for selection."
        }
    }

    fun signSponsor(sponsorId: String) {
        val c = _career.value
        val deal = GameCatalog.sponsorCatalog.firstOrNull { it.id == sponsorId } ?: return
        if (deal.id in c.signedSponsorIds) return
        if (c.currentTier.order < deal.requiredTierOrder || c.totalRuns < deal.requiredRuns) return
        audio.playCrowdRoar(big = false)
        val updated = c.copy(
            signedSponsorIds = c.signedSponsorIds + deal.id,
            coins = c.coins + deal.signingBonusCoins,
            totalEarningsCoins = c.totalEarningsCoins + deal.signingBonusCoins,
            totalSalaryEarnedCr = c.totalSalaryEarnedCr + deal.annualValueCr * 0.25f
        )
        _career.value = updated
        viewModelScope.launch { storage.saveCareer(updated) }
    }

    fun buyGear(gearId: String) {
        val c = _career.value
        val item = GameCatalog.gearCatalog.firstOrNull { it.id == gearId } ?: return
        if (item.id in c.ownedGearIds || c.coins < item.costCoins) return
        audio.playClick()
        val updated = c.copy(
            ownedGearIds = c.ownedGearIds + item.id,
            coins = c.coins - item.costCoins,
            skillPower = (c.skillPower + item.powerBoost).coerceAtMost(99),
            skillTiming = (c.skillTiming + item.timingBoost).coerceAtMost(99),
            skillSpeed = (c.skillSpeed + item.speedBoost).coerceAtMost(99),
            skillAccuracy = (c.skillAccuracy + item.accuracyBoost).coerceAtMost(99)
        )
        _career.value = updated
        viewModelScope.launch { storage.saveCareer(updated) }
    }

    fun selectCareerTier(tier: CareerTier) {
        val c = _career.value
        if (tier.order > c.currentTier.order) return
        audio.playClick()
        val tierTeams = GameCatalog.teamsForTier(tier)
        val teamId = if (tierTeams.any { it.id == c.teamId }) c.teamId else tierTeams.first().id
        val oppId = tierTeams.firstOrNull { it.id != teamId }?.id ?: tierTeams.first().id
        val updated = c.copy(activeTier = tier, teamId = teamId)
        _career.value = updated
        _matchConfig.update {
            it.copy(playerTeamId = teamId, opponentTeamId = oppId, overs = tier.defaultOvers)
        }
        viewModelScope.launch { storage.saveCareer(updated) }
    }

    fun selectCareerTeam(teamId: String) {
        val c = _career.value
        audio.playClick()
        val tierTeams = GameCatalog.teamsForTier(c.activeTier)
        val oppId = tierTeams.firstOrNull { it.id != teamId }?.id ?: tierTeams.first().id
        val updated = c.copy(teamId = teamId)
        _career.value = updated
        _matchConfig.update { it.copy(playerTeamId = teamId, opponentTeamId = oppId) }
        viewModelScope.launch { storage.saveCareer(updated) }
    }

    fun resetCareerToZero() {
        audio.playClick()
        val fresh = CareerProfile()
        _career.value = fresh
        val domTeams = GameCatalog.teamsForTier(CareerTier.CLUB_CRICKET)
        _matchConfig.update {
            it.copy(
                playerTeamId = fresh.teamId,
                opponentTeamId = domTeams.firstOrNull { t -> t.id != fresh.teamId }?.id ?: domTeams.last().id,
                overs = CareerTier.CLUB_CRICKET.defaultOvers
            )
        }
        viewModelScope.launch { storage.saveCareer(fresh) }
    }

    fun playCareerFixture() {
        val c = _career.value
        val tier = c.activeTier
        val fmt = c.selectedFormat
        val tierTeams = GameCatalog.teamsForTier(tier)
        val pTeamId = if (tierTeams.any { it.id == c.teamId }) c.teamId else tierTeams.first().id
        val oppId = tierTeams.filter { it.id != pTeamId }.randomOrNull()?.id ?: tierTeams.first().id
        val cfg = _matchConfig.value.copy(
            mode = MatchMode.MY_PLAYER_CAREER,
            playerTeamId = pTeamId,
            opponentTeamId = oppId,
            overs = if (fmt == MatchFormat.TEST) 6 else maxOf(tier.defaultOvers, fmt.defaultOvers / 2),
            timeOfDay = if (fmt.isRedBall) TimeOfDay.DAY else _settings.value.timeOfDay,
            difficulty = _settings.value.difficulty,
            format = fmt,
            seriesLabel = "${tier.titleEn.uppercase()} • ${c.seriesStageLabel}",
            worldTourStopId = null
        )
        _matchConfig.value = cfg
        startMatch(cfg)
    }

    fun simulateCareerMatch(): MatchRecord {
        audio.playCrowdRoar(big = false)
        val c = _career.value
        val tier = c.activeTier
        val tierTeams = GameCatalog.teamsForTier(tier)
        val pTeam = tierTeams.firstOrNull { it.id == c.teamId } ?: tierTeams.first()
        val oTeam = tierTeams.filter { it.id != pTeam.id }.randomOrNull() ?: tierTeams.last()
        val overs = tier.defaultOvers
        val scale = (overs / 5f).coerceIn(0.45f, 1.3f)
        val pRuns = ((pTeam.overallRating * 0.72f + Random.nextInt(-16, 26)) * scale).toInt().coerceAtLeast(16)
        val oRuns = ((oTeam.overallRating * 0.70f + Random.nextInt(-16, 24)) * scale).toInt().coerceAtLeast(14)
        val pWkts = Random.nextInt(1, 8)
        val oWkts = Random.nextInt(2, 10)
        val won = pRuns >= oRuns
        val skillFactor = (0.55f + (c.overallRating - 48) * 0.015f).coerceIn(0.45f, 1.35f)
        val personalRuns = if (c.role == PlayerRole.BOWLER) {
            (Random.nextInt(0, 24) * skillFactor).toInt()
        } else {
            (Random.nextInt(2, 54) * skillFactor).toInt()
        }
        val personalSixes = personalRuns / 18
        val personalWkts = when (c.role) {
            PlayerRole.BOWLER -> Random.nextInt(0, 4)
            PlayerRole.ALL_ROUNDER -> Random.nextInt(0, 3)
            else -> 0
        }

        val dateStr = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date())
        val rec = MatchRecord(
            id = "sim_${System.currentTimeMillis()}",
            dateLabel = dateStr,
            playerTeamCode = pTeam.code,
            opponentTeamCode = oTeam.code,
            playerScore = "$pRuns/$pWkts ($overs.0)",
            opponentScore = "$oRuns/$oWkts ($overs.0)",
            overs = overs,
            won = won,
            tied = pRuns == oRuns,
            summaryEn = if (won) "${tier.titleEn}: ${pTeam.nameEn} won (Sim)" else "${tier.titleEn}: ${oTeam.nameEn} won (Sim)",
            summaryHi = if (won) "${tier.titleHi}: ${pTeam.nameHi} जीता (सिम)" else "${tier.titleHi}: ${oTeam.nameHi} जीता (सिम)"
        )
        val matchBonus = sponsorBonusPerMatch(c)
        val capBonus = if (c.leadershipRole == LeadershipRole.CAPTAIN) (tier.matchRewardCoins * 0.1f).toInt() else 0
        val baseCoinReward = (if (won) tier.matchRewardCoins else (tier.matchRewardCoins / 2)) + capBonus
        val nextRound = if (c.seriesRound >= 4) 0 else c.seriesRound + 1
        val wonFinal = c.seriesRound == 4 && won
        val fmt = c.selectedFormat
        val stageName = c.seriesStageLabel
        val headline = buildMatchNewsHeadline(c, personalRuns, personalWkts, won, stageName)
        val preOffer = c.copy(
            matchesPlayed = c.matchesPlayed + 1,
            matchesWon = c.matchesWon + if (won) 1 else 0,
            totalRuns = c.totalRuns + personalRuns,
            totalWickets = c.totalWickets + personalWkts,
            testRuns = c.testRuns + if (fmt == MatchFormat.TEST) personalRuns else 0,
            odiRuns = c.odiRuns + if (fmt == MatchFormat.ODI) personalRuns else 0,
            t20Runs = c.t20Runs + if (fmt == MatchFormat.T20) personalRuns else 0,
            testWickets = c.testWickets + if (fmt == MatchFormat.TEST) personalWkts else 0,
            odiWickets = c.odiWickets + if (fmt == MatchFormat.ODI) personalWkts else 0,
            t20Wickets = c.t20Wickets + if (fmt == MatchFormat.T20) personalWkts else 0,
            highestScore = maxOf(c.highestScore, personalRuns),
            totalSixes = c.totalSixes + personalSixes,
            xpPoints = c.xpPoints + if (won) 2 else 1,
            coins = c.coins + baseCoinReward + matchBonus + if (wonFinal) 120 else 0,
            totalEarningsCoins = c.totalEarningsCoins + baseCoinReward + matchBonus + if (wonFinal) 120 else 0,
            longestSixMeters = maxOf(c.longestSixMeters, if (personalSixes > 0) Random.nextInt(76, 108) else 0),
            formScores = (c.formScores + personalRuns).takeLast(5),
            seasonNumber = if ((c.matchesPlayed + 1) % 4 == 0) c.seasonNumber + 1 else c.seasonNumber,
            age = if ((c.matchesPlayed + 1) % 4 == 0) (c.age + 1).coerceAtMost(42) else c.age,
            totalSalaryEarnedCr = c.totalSalaryEarnedCr + (if (c.contractSalaryCr > 0f) c.contractSalaryCr * 0.15f else 0f),
            seriesRound = nextRound,
            seriesWins = c.seriesWins + if (wonFinal) 1 else 0,
            newsFeed = (listOf(headline) + c.newsFeed).take(12),
            pendingInterview = c.pendingInterview || personalRuns >= 30 || personalWkts >= 2 || wonFinal
        )
        val baseUpdated = preOffer.copy(captainOfferPending = checkCoachCaptaincyOffer(preOffer))
        val updatedCareer = promoteCareerIfEligible(baseUpdated)
        val updatedHistory = (listOf(rec) + _history.value).take(20)
        _career.value = updatedCareer
        _history.value = updatedHistory
        viewModelScope.launch {
            storage.saveCareer(updatedCareer)
            storage.saveHistory(updatedHistory)
        }
        return rec
    }

    fun playFanCheer() {
        val name = _career.value.playerName.ifBlank { "Champion" }
        audio.playCrowdRoar(big = true)
        audio.speak(
            "The crowd is chanting your name! $name! $name!",
            "पूरा स्टेडियम आपका नाम पुकार रहा है! $name! $name!"
        )
    }

    fun retirePlayer() {
        val c = _career.value
        val updated = c.copy(isRetired = true)
        _career.value = updated
        viewModelScope.launch { storage.saveCareer(updated) }
        audio.playCrowdRoar(big = true)
        audio.speak(
            "Thank you ${c.playerName}! What an unforgettable career. ${c.totalRuns} runs, ${c.totalWickets} wickets, and a legend forever!",
            "शुक्रिया ${c.playerName}! एक यादगार करियर। ${c.totalRuns} रन और ${c.totalWickets} विकेट। आप हमेशा एक लीजेंड रहेंगे!"
        )
    }

    // ---- PREMIER T20 MEGA AUCTION (DUAL MODE: PLAYER AUCTION + OWNER AUCTION) ----
    fun openAuction(mode: AuctionMode = AuctionMode.PLAYER_AUCTION, preferredTeamId: String? = null) {
        if (!_career.value.activeTier.isIplStage) {
            audio.speak(
                "Auction opens only during IPL season!",
                "ऑक्शन सिर्फ IPL के समय खुलता है!"
            )
            return
        }
        if (mode == AuctionMode.PLAYER_AUCTION) {
            setupPlayerAuction()
        } else {
            setupOwnerAuction(preferredTeamId)
        }
        navigateTo(AppScreen.Auction)
        startAuctionLoop()
    }

    fun switchAuctionMode(mode: AuctionMode) {
        audio.playClick()
        if (mode == AuctionMode.PLAYER_AUCTION) {
            setupPlayerAuction()
        } else {
            setupOwnerAuction(_auction.value.userTeamId)
        }
        startAuctionLoop()
    }

    private fun setupPlayerAuction() {
        val c = _career.value
        val basePrice = when {
            c.overallRating >= 85 -> 2.0f
            c.overallRating >= 75 -> 1.5f
            c.overallRating >= 65 -> 1.0f
            else -> 0.5f
        }
        _auction.value = AuctionState(
            mode = AuctionMode.PLAYER_AUCTION,
            userTeamId = GameCatalog.premierT20Teams.firstOrNull { it.id == c.teamId }?.id ?: "T20_MUM",
            purseRemainingCr = 100.0f,
            squadBought = emptyList(),
            pool = emptyList(),
            currentIndex = 0,
            currentBidCr = basePrice,
            highestBidderTeamId = null,
            countdownSec = 6,
            lotResolved = false,
            playerBidLog = emptyList(),
            playerSignedTeamId = null,
            playerFinalSalaryCr = 0f,
            finished = false
        )
        audio.playCrowdRoar(big = false)
        audio.speak(
            "Next player on the auction block, ${c.playerName}!",
            "ऑक्शन टेबल पर अगले खिलाड़ी, ${c.playerName}!"
        )
    }

    private fun setupOwnerAuction(preferredTeamId: String? = null) {
        val currentTeam = preferredTeamId
            ?: GameCatalog.premierT20Teams.firstOrNull { it.id == _career.value.teamId }?.id
            ?: GameCatalog.premierT20Teams.first().id
        val pool = GameCatalog.buildAuctionPool().shuffled()
        _auction.value = AuctionState(
            mode = AuctionMode.OWNER_AUCTION,
            userTeamId = currentTeam,
            purseRemainingCr = 100.0f,
            squadBought = emptyList(),
            pool = pool,
            currentIndex = 0,
            currentBidCr = pool.first().basePriceCr,
            highestBidderTeamId = null,
            countdownSec = 6,
            lotResolved = false,
            soldBannerEn = "",
            soldBannerHi = "",
            feed = emptyList(),
            finished = false
        )
    }

    fun selectAuctionTeam(teamId: String) {
        audio.playClick()
        if (_auction.value.mode == AuctionMode.PLAYER_AUCTION) {
            setupPlayerAuction()
        } else {
            setupOwnerAuction(teamId)
        }
        startAuctionLoop()
    }

    fun acceptPlayerContractAndPlay() {
        stopAuctionLoop()
        val a = _auction.value
        val signedTeamId = a.playerSignedTeamId ?: _career.value.teamId
        val oppId = GameCatalog.premierT20Teams.filter { it.id != signedTeamId }.random().id
        val cfg = _matchConfig.value.copy(
            mode = MatchMode.MY_PLAYER_CAREER,
            playerTeamId = signedTeamId,
            opponentTeamId = oppId,
            overs = 5,
            timeOfDay = TimeOfDay.NIGHT,
            difficulty = _settings.value.difficulty
        )
        _matchConfig.value = cfg
        startMatch(cfg)
    }

    fun bidIncrementFor(price: Float): Float = when {
        price < 5.0f -> 0.25f
        price < 10.0f -> 0.50f
        else -> 1.0f
    }

    fun placeUserBid() {
        val a = _auction.value
        if (a.mode == AuctionMode.PLAYER_AUCTION) return
        val player = a.currentPlayer ?: return
        if (a.finished || a.lotResolved || a.squadBought.size >= 11) return
        if (a.highestBidderTeamId == a.userTeamId) return
        val nextBid = if (a.highestBidderTeamId == null) a.currentBidCr else a.currentBidCr + bidIncrementFor(a.currentBidCr)
        if (nextBid > a.purseRemainingCr) return
        audio.playClick()
        _auction.update {
            it.copy(
                currentBidCr = nextBid,
                highestBidderTeamId = it.userTeamId,
                countdownSec = 5
            )
        }
    }

    fun passCurrentLot() {
        val a = _auction.value
        if (a.finished || a.lotResolved) return
        resolveCurrentAuctionLot()
    }

    fun nextAuctionLot() {
        val a = _auction.value
        if (a.mode == AuctionMode.PLAYER_AUCTION) {
            if (!a.lotResolved) resolveCurrentAuctionLot()
            else setupPlayerAuction()
            return
        }
        if (a.finished) return
        if (!a.lotResolved) {
            resolveCurrentAuctionLot()
            return
        }
        val nextIdx = a.currentIndex + 1
        if (nextIdx >= a.pool.size || a.squadBought.size >= 11) {
            stopAuctionLoop()
            _auction.update { it.copy(finished = true) }
            audio.playCrowdRoar(big = true)
            return
        }
        val nextPlayer = a.pool[nextIdx]
        _auction.update {
            it.copy(
                currentIndex = nextIdx,
                currentBidCr = nextPlayer.basePriceCr,
                highestBidderTeamId = null,
                countdownSec = 6,
                lotResolved = false,
                soldBannerEn = "",
                soldBannerHi = ""
            )
        }
    }

    fun playWithAuctionSquad() {
        stopAuctionLoop()
        val a = _auction.value
        val pTeamId = a.userTeamId
        val oppId = GameCatalog.premierT20Teams.filter { it.id != pTeamId }.random().id
        val cfg = _matchConfig.value.copy(
            mode = MatchMode.QUICK_MATCH,
            playerTeamId = pTeamId,
            opponentTeamId = oppId,
            overs = 5,
            timeOfDay = TimeOfDay.NIGHT,
            difficulty = _settings.value.difficulty
        )
        _matchConfig.value = cfg
        startMatch(cfg)
    }

    private fun startAuctionLoop() {
        stopAuctionLoop()
        auctionJob = viewModelScope.launch {
            while (true) {
                delay(950L)
                val a = _auction.value
                if (a.finished) break

                // ---- PLAYER AUCTION MODE: All 10 Premier T20 Franchises bid FOR YOU! ----
                if (a.mode == AuctionMode.PLAYER_AUCTION) {
                    if (a.lotResolved) continue
                    val c = _career.value
                    val maxSalaryValue = (
                        2.5f +
                            (c.overallRating - 48).coerceAtLeast(0) * 0.34f +
                            c.totalRuns * 0.015f +
                            c.totalWickets * 0.25f
                        ).coerceIn(2.0f, 24.0f)

                    val canRaiseMore = a.currentBidCr < maxSalaryValue
                    val shouldRaise = if (a.highestBidderTeamId == null) true else canRaiseMore && Random.nextFloat() < 0.72f
                    if (shouldRaise && a.countdownSec >= 1) {
                        val rivals = GameCatalog.premierT20Teams.filter { it.id != a.highestBidderTeamId }
                        val bidder = rivals.randomOrNull()
                        if (bidder != null) {
                            val nextBid = if (a.highestBidderTeamId == null) a.currentBidCr else a.currentBidCr + bidIncrementFor(a.currentBidCr)
                            audio.playClick()
                            _auction.update {
                                it.copy(
                                    currentBidCr = nextBid,
                                    highestBidderTeamId = bidder.id,
                                    countdownSec = 4,
                                    playerBidLog = (listOf(bidder.id to nextBid) + it.playerBidLog).take(10)
                                )
                            }
                            continue
                        }
                    }
                    if (a.countdownSec <= 1) {
                        resolveCurrentAuctionLot()
                    } else {
                        _auction.update { it.copy(countdownSec = it.countdownSec - 1) }
                    }
                    continue
                }

                // ---- OWNER AUCTION MODE: You bid against AI teams to buy players ----
                val player = a.currentPlayer ?: break
                if (a.lotResolved) {
                    if (a.countdownSec <= 1) {
                        nextAuctionLot()
                    } else {
                        _auction.update { it.copy(countdownSec = it.countdownSec - 1) }
                    }
                    continue
                }

                val maxFairPrice = when {
                    player.overallRating >= 92 -> 18.5f
                    player.overallRating >= 89 -> 13.5f
                    player.overallRating >= 86 -> 9.0f
                    player.overallRating >= 83 -> 5.5f
                    else -> 3.0f
                }
                val aiWantsToBid = a.currentBidCr < maxFairPrice &&
                    a.highestBidderTeamId != null &&
                    Random.nextFloat() < (if (a.countdownSec <= 3) 0.58f else 0.42f)

                val aiOpensBid = a.highestBidderTeamId == null && a.countdownSec == 5 && Random.nextFloat() < 0.85f

                if (aiOpensBid || (aiWantsToBid && a.highestBidderTeamId == a.userTeamId)) {
                    val rivals = GameCatalog.premierT20Teams.filter { it.id != a.userTeamId && it.id != a.highestBidderTeamId }
                    val bidder = rivals.randomOrNull()
                    if (bidder != null) {
                        val nextBid = if (a.highestBidderTeamId == null) a.currentBidCr else a.currentBidCr + bidIncrementFor(a.currentBidCr)
                        audio.playClick()
                        _auction.update {
                            it.copy(
                                currentBidCr = nextBid,
                                highestBidderTeamId = bidder.id,
                                countdownSec = 4
                            )
                        }
                        continue
                    }
                }

                if (a.countdownSec <= 1) {
                    resolveCurrentAuctionLot()
                } else {
                    _auction.update { it.copy(countdownSec = it.countdownSec - 1) }
                }
            }
        }
    }

    private fun resolveCurrentAuctionLot() {
        val a = _auction.value
        if (a.lotResolved) return

        if (a.mode == AuctionMode.PLAYER_AUCTION) {
            val winnerId = a.highestBidderTeamId ?: GameCatalog.premierT20Teams.random().id
            val winnerTeam = GameCatalog.teamById(winnerId)
            val salary = a.currentBidCr
            val c = _career.value
            val updatedCareer = c.copy(
                teamId = winnerId,
                contractTeamId = winnerId,
                contractSalaryCr = salary,
                totalSalaryEarnedCr = c.totalSalaryEarnedCr + salary,
                activeContractTitle = "IPL Franchise Deal",
                coins = c.coins + (salary * 25).toInt().coerceAtLeast(100),
                seasonNumber = c.seasonNumber + if (c.contractTeamId != null) 1 else 0,
                age = (c.age + if (c.contractTeamId != null) 1 else 0).coerceAtMost(42)
            )
            _career.value = updatedCareer
            viewModelScope.launch { storage.saveCareer(updatedCareer) }
            audio.playCrowdRoar(big = true)
            audio.speak(
                "Sold! ${winnerTeam.nameEn} signs ${c.playerName} for ${String.format(Locale.US, "%.2f", salary)} crore salary!",
                "बधाई हो! ${winnerTeam.nameHi} ने ${c.playerName} को ${String.format(Locale.US, "%.2f", salary)} करोड़ सैलरी पर खरीदा!"
            )
            _auction.update {
                it.copy(
                    lotResolved = true,
                    playerSignedTeamId = winnerId,
                    playerFinalSalaryCr = salary,
                    soldBannerEn = "SOLD TO ${winnerTeam.nameEn.uppercase()}! ₹${String.format(Locale.US, "%.2f", salary)} Cr",
                    soldBannerHi = "${winnerTeam.nameHi} ने खरीदा! ₹${String.format(Locale.US, "%.2f", salary)} Cr",
                    countdownSec = 0
                )
            }
            return
        }

        val player = a.currentPlayer ?: return
        val winnerId = a.highestBidderTeamId
        val winnerTeam = winnerId?.let { GameCatalog.teamById(it) }
        val userWon = winnerId == a.userTeamId
        val newBought = if (userWon) a.squadBought + (player to a.currentBidCr) else a.squadBought
        val newPurse = if (userWon) (a.purseRemainingCr - a.currentBidCr).coerceAtLeast(0f) else a.purseRemainingCr
        val entry = AuctionLogEntry(player.name, winnerId, a.currentBidCr)
        val bannerEn = if (winnerTeam != null) {
            "SOLD TO ${winnerTeam.code}! ₹${String.format(Locale.US, "%.2f", a.currentBidCr)} Cr"
        } else {
            "UNSOLD"
        }
        val bannerHi = if (winnerTeam != null) {
            "${winnerTeam.code} ने खरीदा! ₹${String.format(Locale.US, "%.2f", a.currentBidCr)} Cr"
        } else {
            "अनसोल्ड"
        }
        if (userWon) audio.playCrowdRoar(big = false) else audio.playClick()
        _auction.update {
            it.copy(
                lotResolved = true,
                purseRemainingCr = newPurse,
                squadBought = newBought,
                soldBannerEn = bannerEn,
                soldBannerHi = bannerHi,
                feed = (listOf(entry) + it.feed).take(12),
                countdownSec = 2
            )
        }
    }

    private fun stopAuctionLoop() {
        auctionJob?.cancel()
        auctionJob = null
    }

    // ---- TOURNAMENT ----
    fun createTournament(playerTeamId: String, overs: Int) {
        audio.playClick()
        val others = GameCatalog.teams.map { it.id }.filter { it != playerTeamId }.shuffled()
        val qf = listOf(
            TournamentFixture(0, 0, playerTeamId, others[0]),
            TournamentFixture(0, 1, others[1], others[2]),
            TournamentFixture(0, 2, others[3], others[4]),
            TournamentFixture(0, 3, others[5], others[6])
        )
        val state = TournamentState(active = true, playerTeamId = playerTeamId, oversPerMatch = overs, currentRound = 0, fixtures = qf)
        _tournament.value = state
        viewModelScope.launch { storage.saveTournament(state) }
    }

    fun playNextTournamentMatch() {
        val t = _tournament.value
        if (!t.active || t.championId != null) return
        val playerFixture = t.fixtures.firstOrNull {
            it.round == t.currentRound && it.winnerId == null && (it.teamAId == t.playerTeamId || it.teamBId == t.playerTeamId)
        } ?: return
        val opponentId = if (playerFixture.teamAId == t.playerTeamId) playerFixture.teamBId else playerFixture.teamAId
        val cfg = _matchConfig.value.copy(
            mode = MatchMode.TOURNAMENT,
            playerTeamId = t.playerTeamId,
            opponentTeamId = opponentId,
            overs = t.oversPerMatch,
            timeOfDay = _settings.value.timeOfDay,
            difficulty = _settings.value.difficulty
        )
        _matchConfig.value = cfg
        startMatch(cfg)
    }

    private fun recordTournamentMatchResult(winnerId: String, scoreLine: String) {
        val t = _tournament.value
        if (!t.active) return
        val updatedFixtures = t.fixtures.map { f ->
            if (f.round == t.currentRound && f.winnerId == null) {
                if (f.teamAId == t.playerTeamId || f.teamBId == t.playerTeamId) {
                    f.copy(winnerId = winnerId, scoreLine = scoreLine)
                } else {
                    val simWinner = simulateFixtureWinner(f.teamAId, f.teamBId)
                    f.copy(winnerId = simWinner.first, scoreLine = simWinner.second)
                }
            } else f
        }.toMutableList()

        val roundFixtures = updatedFixtures.filter { it.round == t.currentRound }.sortedBy { it.slot }
        val nextRound = t.currentRound + 1
        var newChampion: String? = null
        if (t.currentRound == 2) {
            newChampion = winnerId
            if (winnerId == t.playerTeamId) {
                val c = _career.value
                val bonusAch = c.unlockedAchievements + "champion"
                val newXp = if ("champion" in c.unlockedAchievements) c.xpPoints + 3 else c.xpPoints + 9
                val uc = c.copy(tournamentsWon = c.tournamentsWon + 1, xpPoints = newXp, unlockedAchievements = bonusAch)
                _career.value = uc
                viewModelScope.launch { storage.saveCareer(uc) }
            }
        } else {
            val winners = roundFixtures.mapNotNull { it.winnerId }
            val nextSlots = winners.chunked(2)
            nextSlots.forEachIndexed { idx, pair ->
                if (pair.size == 2) {
                    updatedFixtures.add(TournamentFixture(nextRound, idx, pair[0], pair[1]))
                }
            }
        }
        val activeStill = winnerId == t.playerTeamId && newChampion == null
        val nt = t.copy(
            active = activeStill || newChampion != null,
            currentRound = if (newChampion != null) 2 else nextRound,
            fixtures = updatedFixtures,
            championId = newChampion
        )
        _tournament.value = nt
        viewModelScope.launch { storage.saveTournament(nt) }
    }

    private fun simulateFixtureWinner(aId: String, bId: String): Pair<String, String> {
        val a = GameCatalog.teamById(aId)
        val b = GameCatalog.teamById(bId)
        val aRuns = (a.overallRating * 0.65f + Random.nextInt(-14, 22)).toInt().coerceAtLeast(24)
        val bRuns = (b.overallRating * 0.65f + Random.nextInt(-14, 22)).toInt().coerceAtLeast(24)
        return if (aRuns >= bRuns) aId to "$aRuns - $bRuns" else bId to "$bRuns - $aRuns"
    }

    // ---- MATCH LIFECYCLE ----
    fun startMatch(config: MatchConfig = _matchConfig.value) {
        audio.playClick()
        val isPractice = config.mode == MatchMode.PRACTICE_BATTING ||
            config.mode == MatchMode.PRACTICE_BOWLING ||
            config.mode == MatchMode.PRACTICE_FIELDING
        val isMyPlayer = config.mode == MatchMode.MY_PLAYER_CAREER

        val initialInnings = createInnings(
            battingTeamId = if (config.mode == MatchMode.PRACTICE_BOWLING || config.mode == MatchMode.PRACTICE_FIELDING) config.opponentTeamId else config.playerTeamId,
            bowlingTeamId = if (config.mode == MatchMode.PRACTICE_BOWLING || config.mode == MatchMode.PRACTICE_FIELDING) config.playerTeamId else config.opponentTeamId
        )
        val initialField = CricketPhysics.buildFielders(FieldPreset.BALANCED)
        _matchState.value = MatchState(
            config = config,
            phase = if (isPractice || isMyPlayer) MatchPhase.INNINGS_1 else MatchPhase.TOSS_CALL,
            playerBatsFirst = config.mode != MatchMode.PRACTICE_BOWLING && config.mode != MatchMode.PRACTICE_FIELDING,
            innings1 = initialInnings,
            innings2 = null,
            currentInningsNumber = 1,
            fieldPreset = FieldPreset.BALANCED,
            physics = LivePhysicsState(fielders = initialField)
        )
        _screenStack.update {
            val base = it.filterNot { s -> s == AppScreen.MatchPlay || s == AppScreen.MatchResult }
            base + AppScreen.MatchPlay
        }
        if (isPractice || isMyPlayer) {
            prepareNextBall(autoStartAiBowl = config.mode != MatchMode.PRACTICE_BOWLING)
        }
        startSimLoop()
    }

    private fun createInnings(battingTeamId: String, bowlingTeamId: String): InningsState {
        val batTeam = GameCatalog.teamById(battingTeamId)
        val bowlTeam = GameCatalog.teamById(bowlingTeamId)
        val batStats = batTeam.squad.associate {
            it.id to BatterMatchStat(it.id, displayPlayerName(it))
        }
        val bowlStats = bowlTeam.squad.associate {
            it.id to BowlerMatchStat(it.id, displayPlayerName(it))
        }
        return InningsState(
            battingTeamId = battingTeamId,
            bowlingTeamId = bowlingTeamId,
            battingStats = batStats,
            bowlingStats = bowlStats,
            strikerIndex = 0,
            nonStrikerIndex = 1,
            nextBatterIndex = 2,
            currentBowlerIndex = 7
        )
    }

    private fun displayPlayerName(player: Player): String {
        val c = _career.value
        return if (player.id == "${c.teamId}_p0" && c.playerName.isNotBlank()) c.playerName else player.name
    }

    fun callToss(heads: Boolean) {
        audio.playCoinFlip()
        val resultIsHeads = Random.nextBoolean()
        val userWon = heads == resultIsHeads
        _matchState.update {
            it.copy(
                phase = MatchPhase.TOSS_FLIPPING,
                toss = TossState(userCalledHeads = heads, resultIsHeads = resultIsHeads, userWon = userWon, flipProgress = 0f)
            )
        }
        viewModelScope.launch {
            val steps = 20
            for (i in 1..steps) {
                delay(35L)
                _matchState.update { st -> st.copy(toss = st.toss.copy(flipProgress = i / steps.toFloat())) }
            }
            if (userWon) {
                _matchState.update { it.copy(phase = MatchPhase.TOSS_DECISION) }
                audio.speak("You won the toss! Choose to bat or bowl.", "आप टॉस जीत गए! बल्लेबाज़ी या गेंदबाज़ी चुनें।")
            } else {
                val oppBats = Random.nextBoolean()
                _matchState.update {
                    it.copy(
                        phase = MatchPhase.TOSS_DECISION,
                        toss = it.toss.copy(winnerChoseBat = oppBats)
                    )
                }
                delay(900L)
                beginInnings1(playerBatsFirst = !oppBats)
            }
        }
    }

    fun chooseTossDecision(choice: TossChoice) {
        audio.playClick()
        beginInnings1(playerBatsFirst = choice == TossChoice.BAT)
    }

    private fun beginInnings1(playerBatsFirst: Boolean) {
        val cfg = _matchState.value.config
        val batId = if (playerBatsFirst) cfg.playerTeamId else cfg.opponentTeamId
        val bowlId = if (playerBatsFirst) cfg.opponentTeamId else cfg.playerTeamId
        _matchState.update {
            it.copy(
                phase = MatchPhase.INNINGS_1,
                playerBatsFirst = playerBatsFirst,
                innings1 = createInnings(batId, bowlId),
                currentInningsNumber = 1,
                physics = LivePhysicsState(fielders = CricketPhysics.buildFielders(it.fieldPreset))
            )
        }
        prepareNextBall(autoStartAiBowl = playerBatsFirst)
    }

    fun startSecondInnings() {
        audio.playClick()
        val st = _matchState.value
        val batId = st.innings1.bowlingTeamId
        val bowlId = st.innings1.battingTeamId
        _matchState.update {
            it.copy(
                phase = MatchPhase.INNINGS_2,
                currentInningsNumber = 2,
                innings2 = createInnings(batId, bowlId),
                physics = LivePhysicsState(fielders = CricketPhysics.buildFielders(it.fieldPreset))
            )
        }
        val playerBatting = batId == st.config.playerTeamId
        audio.speak(
            "Second innings underway. Target is ${st.innings1.runs + 1}.",
            "दूसरी पारी शुरू! लक्ष्य ${st.innings1.runs + 1} रन है।"
        )
        prepareNextBall(autoStartAiBowl = playerBatting)
    }

    fun togglePause() {
        audio.playClick()
        _matchState.update { it.copy(isPaused = !it.isPaused) }
    }

    fun toggleScorecard(show: Boolean) {
        audio.playClick()
        _matchState.update { it.copy(showScorecardOverlay = show) }
    }

    fun setFieldPreset(preset: FieldPreset) {
        audio.playClick()
        _matchState.update {
            it.copy(
                fieldPreset = preset,
                physics = it.physics.copy(fielders = CricketPhysics.buildFielders(preset))
            )
        }
    }

    // ---- PLAYER CONTROLS ----
    fun cycleCameraAngle() {
        audio.playClick()
        _matchState.update { st ->
            val angles = CameraAngle.entries
            val next = angles[(angles.indexOf(st.physics.cameraAngle) + 1) % angles.size]
            st.copy(physics = st.physics.copy(cameraAngle = next))
        }
    }

    fun setFootwork(footwork: Footwork) {
        audio.playClick()
        _matchState.update { st ->
            val targetZ = if (st.physics.runningBetweenWickets) st.physics.batsmanZ
            else if (footwork == Footwork.FRONT) 1.52f else 0.68f
            st.copy(physics = st.physics.copy(footwork = footwork, batsmanZ = targetZ))
        }
    }

    fun toggleBowlingSide() {
        audio.playClick()
        _matchState.update { st ->
            val nextSide = if (st.physics.bowlingSide == BowlingSide.OVER) BowlingSide.AROUND else BowlingSide.OVER
            val bx = if (nextSide == BowlingSide.OVER) -0.65f else 0.65f
            st.copy(physics = st.physics.copy(bowlingSide = nextSide, bowlerX = bx))
        }
    }

    fun setCurveAmount(curve: Float) {
        _matchState.update { st ->
            st.copy(physics = st.physics.copy(curveAmount = curve.coerceIn(-1f, 1f)))
        }
    }

    fun selectShot(shot: ShotType) {
        audio.playClick()
        _matchState.update { it.copy(physics = it.physics.copy(selectedShot = shot)) }
    }

    fun adjustAim(deltaDeg: Float) {
        _matchState.update {
            val aim = (it.physics.battingAimDeg + deltaDeg).coerceIn(-65f, 65f)
            it.copy(physics = it.physics.copy(battingAimDeg = aim))
        }
    }

    fun triggerSwing() {
        val st = _matchState.value
        if (st.isPaused || !st.isPlayerBatting || !st.isUserControllingActivePlayer) return
        val p = st.physics
        if (p.phase == BallPhase.BALL_BOWLED && !p.ballHitBat && !p.swingRequested) {
            _matchState.update { it.copy(physics = it.physics.copy(swingRequested = true, batsmanShot = p.selectedShot, batsmanSwingProgress = 0.08f)) }
        } else if (p.phase == BallPhase.PRE_DELIVERY) {
            // Let eager player tap start the delivery quickly
            startRunUp(isAiBowler = true)
        }
    }

    fun triggerDirectionalShot(shot: ShotType, aimDeg: Float) {
        val st = _matchState.value
        if (st.isPaused || !st.isPlayerBatting || !st.isUserControllingActivePlayer) return
        val p = st.physics
        if (p.phase == BallPhase.BALL_BOWLED && !p.ballHitBat && !p.swingRequested) {
            _matchState.update {
                it.copy(
                    physics = it.physics.copy(
                        selectedShot = shot,
                        battingAimDeg = aimDeg.coerceIn(-65f, 65f),
                        swingRequested = true,
                        batsmanShot = shot,
                        batsmanSwingProgress = 0.08f
                    )
                )
            }
        } else if (p.phase == BallPhase.PRE_DELIVERY) {
            _matchState.update {
                it.copy(
                    physics = it.physics.copy(
                        selectedShot = shot,
                        battingAimDeg = aimDeg.coerceIn(-65f, 65f)
                    )
                )
            }
            startRunUp(isAiBowler = true)
        } else {
            _matchState.update {
                it.copy(
                    physics = it.physics.copy(
                        selectedShot = shot,
                        battingAimDeg = aimDeg.coerceIn(-65f, 65f)
                    )
                )
            }
        }
    }

    fun triggerRunCall() {
        val st = _matchState.value
        if (st.isPaused || !st.isPlayerBatting || !st.isUserControllingActivePlayer) return
        val p = st.physics
        if (p.phase == BallPhase.BALL_IN_PLAY && p.ballHitBat && !p.ballCrossedBoundary && !p.ballCaughtOnFull && !p.runningBetweenWickets && !p.stumpsBroken) {
            audio.playClick()
            _matchState.update {
                it.copy(physics = it.physics.copy(runningBetweenWickets = true, runTripProgress = 0f))
            }
        }
    }

    fun selectDelivery(delivery: DeliveryType) {
        audio.playClick()
        _matchState.update { it.copy(physics = it.physics.copy(selectedDelivery = delivery)) }
    }

    fun setBowlingTarget(x: Float, z: Float) {
        val st = _matchState.value
        if (st.isPlayerBatting || !st.isUserControllingActivePlayer || st.physics.phase != BallPhase.PRE_DELIVERY) return
        val cx = x.coerceIn(-0.95f, 0.95f)
        val cz = z.coerceIn(0.8f, 11.5f)
        _matchState.update {
            it.copy(
                physics = it.physics.copy(
                    targetX = cx,
                    targetZ = cz,
                    predictedBounceX = cx,
                    predictedBounceZ = cz,
                    predictedLengthLabel = CricketPhysics.classifyLength(cz)
                )
            )
        }
    }

    fun triggerBowlRelease() {
        val st = _matchState.value
        if (st.isPaused || st.isPlayerBatting || !st.isUserControllingActivePlayer) return
        val p = st.physics
        if (p.phase == BallPhase.PRE_DELIVERY) {
            if (!p.bowlingMeterActive) {
                audio.playClick()
                _matchState.update { it.copy(physics = it.physics.copy(bowlingMeterActive = true, bowlingMeterPos = 0.1f, bowlingMeterDir = 1f)) }
            } else {
                // Stop oscillating meter & bowl!
                _matchState.update { it.copy(physics = it.physics.copy(bowlingMeterActive = false)) }
                startRunUp(isAiBowler = false)
            }
        }
    }

    fun triggerCatchTap() {
        val st = _matchState.value
        val p = st.physics
        if (!p.catchPromptActive) return
        audio.playCrowdRoar(big = true)
        if (st.config.mode == MatchMode.PRACTICE_FIELDING) {
            val newScore = p.practiceScore + 10
            val newStreak = p.practiceStreak + 1
            _matchState.update {
                it.copy(
                    physics = it.physics.copy(
                        catchPromptActive = false,
                        practiceBalls = p.practiceBalls + 1,
                        practiceScore = newScore,
                        practiceStreak = newStreak,
                        practiceBestStreak = maxOf(p.practiceBestStreak, newStreak),
                        bannerTextEn = "BRILLIANT CATCH! +10",
                        bannerTextHi = "शानदार कैच! +10",
                        bannerColor = Color(0xFF2ECC71),
                        bannerAlpha = 1f,
                        crowdExcitement = 1f,
                        particles = CricketPhysics.createCelebrationParticles(p.ballX, 1.5f, p.ballZ, Color(0xFF2ECC71), 22),
                        phase = BallPhase.BALL_DEAD,
                        deadTimer = 1.2f
                    )
                )
            }
            audio.speak("What a grab!", "क्या शानदार कैच!")
        } else {
            resolveWicket(WicketType.CAUGHT)
        }
    }

    // ---- SIMULATION LOOP ----
    private fun startSimLoop() {
        stopSimLoop()
        simJob = viewModelScope.launch {
            var lastNs = System.nanoTime()
            while (true) {
                delay(16L) // ~60fps smooth deterministic step
                val nowNs = System.nanoTime()
                val dt = ((nowNs - lastNs) / 1_000_000_000f).coerceIn(0.004f, 0.045f)
                lastNs = nowNs
                stepPhysics(dt)
            }
        }
    }

    private fun stopSimLoop() {
        simJob?.cancel()
        simJob = null
    }

    private fun prepareNextBall(autoStartAiBowl: Boolean) {
        val st = _matchState.value
        val presetField = CricketPhysics.buildFielders(st.fieldPreset)
        val newTargetX = Random.nextFloat() * 0.72f - 0.36f
        val newTargetZ = if (st.config.mode == MatchMode.PRACTICE_BOWLING) {
            2.2f + Random.nextFloat() * 7.2f
        } else {
            3.2f + Random.nextFloat() * 5.8f
        }
        val nextDelivery = if (autoStartAiBowl) {
            DeliveryType.entries.random()
        } else {
            st.physics.selectedDelivery
        }
        val bx = if (st.physics.bowlingSide == BowlingSide.OVER) -0.65f else 0.65f
        val batRestZ = if (st.physics.footwork == Footwork.FRONT) 1.52f else 0.68f
        _matchState.update {
            it.copy(
                physics = it.physics.copy(
                    phase = BallPhase.PRE_DELIVERY,
                    ballX = bx,
                    ballY = 2.0f,
                    ballZ = CricketPhysics.PITCH_LENGTH + 4f,
                    ballVx = 0f,
                    ballVy = 0f,
                    ballVz = 0f,
                    ballTrail = emptyList(),
                    ballBounced = false,
                    ballHitBat = false,
                    ballCaughtOnFull = false,
                    ballCrossedBoundary = false,
                    ballActiveTime = 0f,
                    bowlerX = bx,
                    bowlerZ = CricketPhysics.PITCH_LENGTH + 6.5f,
                    bowlerArmAngle = 0f,
                    bowlerStride = 0f,
                    batsmanX = 0f,
                    batsmanZ = batRestZ,
                    batsmanSwingProgress = 0f,
                    nonStrikerZ = 18.8f,
                    runningBetweenWickets = false,
                    runTripProgress = 0f,
                    runsCompletedThisBall = 0,
                    bowlingMeterActive = false,
                    swingRequested = false,
                    catchPromptActive = false,
                    activeFielderIdx = -1,
                    throwInFlight = false,
                    stumpsBroken = false,
                    stumpDebris = emptyList(),
                    fielders = presetField,
                    targetX = newTargetX,
                    targetZ = newTargetZ,
                    predictedBounceX = newTargetX,
                    predictedBounceZ = newTargetZ,
                    predictedLengthLabel = CricketPhysics.classifyLength(newTargetZ),
                    selectedDelivery = nextDelivery,
                    deadTimer = if (autoStartAiBowl) 0.95f else 0f,
                    bounceMarkAlpha = 0f,
                    lastShotDistanceMeters = 0f,
                    lastTimingDeltaMs = 0
                )
            )
        }
    }

    private fun startRunUp(isAiBowler: Boolean) {
        val st = _matchState.value
        val p = st.physics
        if (isAiBowler) {
            val aiSkill = (st.config.difficulty.aiSkill + st.adaptiveAiOffset).coerceIn(0.25f, 0.95f)
            val chosenDel = DeliveryType.entries.random()
            val tx = (Random.nextFloat() * 0.56f - 0.28f)
            val tz = when (chosenDel) {
                DeliveryType.YORKER -> 1.1f + Random.nextFloat() * 0.9f
                DeliveryType.BOUNCER -> 8.2f + Random.nextFloat() * 2.5f
                else -> 3.0f + Random.nextFloat() * 4.5f
            }
            _matchState.update {
                it.copy(
                    physics = it.physics.copy(
                        phase = BallPhase.RUN_UP,
                        selectedDelivery = chosenDel,
                        targetX = tx,
                        targetZ = tz,
                        bowlerZ = CricketPhysics.PITCH_LENGTH + 6.5f,
                        bowlingMeterPos = 0.5f + (Random.nextFloat() - 0.5f) * (1f - aiSkill) * 0.5f
                    )
                )
            }
        } else {
            _matchState.update {
                it.copy(
                    physics = it.physics.copy(
                        phase = BallPhase.RUN_UP,
                        bowlerZ = CricketPhysics.PITCH_LENGTH + 6.5f,
                        bowlerStamina = (p.bowlerStamina - p.selectedDelivery.staminaCost * 0.45f).coerceAtLeast(0.45f)
                    )
                )
            }
        }
    }

    private fun releaseBall() {
        val st = _matchState.value
        val p = st.physics
        val stadium = GameCatalog.stadiumById(st.config.stadiumId)
        val meterAccuracy = 1f - (abs(p.bowlingMeterPos - 0.5f) * 2f).coerceIn(0f, 1f)
        val bowlerSkillBoost = if (!st.isPlayerBatting) (_career.value.skillAccuracy - 55) * 0.004f else 0f
        val accuracy = (meterAccuracy * 0.85f + 0.15f + bowlerSkillBoost).coerceIn(0.15f, 0.98f)

        val launch = CricketPhysics.launchBowledBall(
            delivery = p.selectedDelivery,
            targetX = p.targetX,
            targetZ = p.targetZ,
            accuracyFactor = accuracy,
            bowlerStamina = p.bowlerStamina,
            stadium = stadium,
            bowlingSide = p.bowlingSide,
            curveAmount = if (st.isPlayerBatting) 0f else p.curveAmount
        )
        currentDeliveryIsWide = launch.isWide && st.config.mode != MatchMode.PRACTICE_BATTING && st.config.mode != MatchMode.PRACTICE_FIELDING
        currentDeliveryIsNoBall = launch.isNoBall && st.config.mode != MatchMode.PRACTICE_BATTING && st.config.mode != MatchMode.PRACTICE_FIELDING
        currentDeliveryShotAngle = 0f
        currentBallMaxDist = 0f

        _matchState.update {
            it.copy(
                physics = it.physics.copy(
                    phase = BallPhase.BALL_BOWLED,
                    ballX = launch.startX,
                    ballY = launch.startY,
                    ballZ = launch.startZ,
                    ballVx = launch.vx,
                    ballVy = launch.vy,
                    ballVz = launch.vz,
                    deliverySwing = launch.swing,
                    deliverySpin = launch.spin,
                    deliverySpeedKph = launch.speedKph * if (st.isPlayerBatting) _settings.value.customBowlerSpeed.coerceIn(0.75f, 1.30f) else 1f,
                    predictedBounceX = launch.predictedBounceX,
                    predictedBounceZ = launch.predictedBounceZ,
                    predictedLengthLabel = launch.predictedLengthLabel,
                    ballTrail = listOf(TrailPoint(launch.startX, launch.startY, launch.startZ)),
                    ballBounced = false,
                    ballHitBat = false,
                    ballActiveTime = 0f
                )
            )
        }
    }

    private fun stepPhysics(dt: Float) {
        val st = _matchState.value
        if (st.isPaused) return
        if (st.phase != MatchPhase.INNINGS_1 && st.phase != MatchPhase.INNINGS_2) return

        var p = st.physics
        // Decay banner, camera shake, crowd excitement, particles, debris
        val newShake = (p.cameraShake - dt * 2.8f).coerceAtLeast(0f)
        val newBannerAlpha = if (p.phase == BallPhase.BALL_DEAD) {
            (p.bannerAlpha - dt * 0.45f).coerceAtLeast(0f)
        } else {
            (p.bannerAlpha - dt * 1.6f).coerceAtLeast(0f)
        }
        val newCrowd = (p.crowdExcitement - dt * 0.3f).coerceAtLeast(0.15f)
        val newParticles = p.particles.mapNotNull { pt ->
            val life = pt.life + dt
            if (life >= pt.maxLife) null
            else pt.copy(
                x = pt.x + pt.vx * dt,
                y = pt.y + pt.vy * dt,
                z = pt.z + pt.vz * dt,
                vy = pt.vy - 9.8f * dt,
                life = life
            )
        }
        val newDebris = p.stumpDebris.map { d ->
            val ny = d.y + d.vy * dt
            val bouncedY = if (ny < 0.05f) 0.05f else ny
            val nvy = if (ny < 0.05f) -d.vy * 0.38f else d.vy + CricketPhysics.GRAVITY * dt
            d.copy(
                x = d.x + d.vx * dt,
                y = bouncedY,
                z = d.z + d.vz * dt,
                vy = nvy,
                vx = if (ny < 0.05f) d.vx * 0.8f else d.vx,
                vz = if (ny < 0.05f) d.vz * 0.8f else d.vz,
                rot = d.rot + d.vRot * dt
            )
        }
        val newBounceAlpha = (p.bounceMarkAlpha - dt * 0.55f).coerceAtLeast(0f)
        p = p.copy(
            cameraShake = newShake,
            bannerAlpha = newBannerAlpha,
            crowdExcitement = newCrowd,
            particles = newParticles,
            stumpDebris = newDebris,
            bounceMarkAlpha = newBounceAlpha
        )

        // Oscillating bowling meter
        if (p.bowlingMeterActive) {
            var pos = p.bowlingMeterPos + p.bowlingMeterDir * dt * 1.85f
            var dir = p.bowlingMeterDir
            if (pos >= 1f) { pos = 1f; dir = -1f }
            if (pos <= 0f) { pos = 0f; dir = 1f }
            p = p.copy(bowlingMeterPos = pos, bowlingMeterDir = dir)
        }

        // Catch prompt timer
        if (p.catchPromptActive) {
            val ct = p.catchPromptTimer - dt
            if (ct <= 0f) {
                if (st.config.mode == MatchMode.PRACTICE_FIELDING) {
                    p = p.copy(
                        catchPromptActive = false,
                        practiceBalls = p.practiceBalls + 1,
                        practiceStreak = 0,
                        bannerTextEn = "DROPPED!",
                        bannerTextHi = "कैच छूटा!",
                        bannerColor = Color(0xFFD93238),
                        bannerAlpha = 1f,
                        phase = BallPhase.BALL_DEAD,
                        deadTimer = 1.1f
                    )
                } else {
                    p = p.copy(catchPromptActive = false)
                }
            } else {
                p = p.copy(catchPromptTimer = ct)
            }
        }

        when (p.phase) {
            BallPhase.PRE_DELIVERY -> {
                if (st.isPlayerBatting || st.config.mode == MatchMode.PRACTICE_FIELDING) {
                    val left = p.deadTimer - dt
                    if (left <= 0f) {
                        _matchState.update { it.copy(physics = p) }
                        startRunUp(isAiBowler = true)
                        return
                    }
                    p = p.copy(deadTimer = left)
                }
            }

            BallPhase.RUN_UP -> {
                val nz = p.bowlerZ - dt * 11.2f
                val stride = p.bowlerStride + dt * 14f
                val arm = ((CricketPhysics.PITCH_LENGTH + 2.5f - nz) / 2.5f).coerceIn(0f, 1f) * 360f
                if (nz <= CricketPhysics.PITCH_LENGTH + 0.25f) {
                    _matchState.update { it.copy(physics = p.copy(bowlerZ = CricketPhysics.PITCH_LENGTH, bowlerArmAngle = 180f)) }
                    releaseBall()
                    return
                }
                p = p.copy(bowlerZ = nz, bowlerStride = stride, bowlerArmAngle = arm)
            }

            BallPhase.BALL_BOWLED -> {
                val stadium = GameCatalog.stadiumById(st.config.stadiumId)
                val bDt = dt * if (st.isPlayerBatting) _settings.value.customBowlerSpeed.coerceIn(0.75f, 1.30f) else 1f
                val swingForce = if (!p.ballBounced) p.deliverySwing else 0f
                var vx = p.ballVx + swingForce * bDt
                var vy = p.ballVy + CricketPhysics.GRAVITY * bDt
                var vz = p.ballVz
                var x = p.ballX + vx * bDt
                var y = p.ballY + vy * bDt
                var z = p.ballZ + vz * bDt
                var bounced = p.ballBounced

                if (y <= 0.045f && vy < 0f) {
                    y = 0.045f
                    vy = -vy * 0.62f * p.selectedDelivery.bounceFactor * stadium.bounceMultiplier
                    vx += p.deliverySpin * 0.55f
                    bounced = true
                    audio.playBallBounce()
                    val dust = CricketPhysics.createCelebrationParticles(x, 0.08f, z, Color(0xFFD7BE8B), 8).map {
                        it.copy(vy = it.vy * 0.32f, vx = it.vx * 0.25f, vz = it.vz * 0.25f, maxLife = 0.42f, size = 3.5f)
                    }
                    p = p.copy(
                        bounceMarkX = x,
                        bounceMarkZ = z,
                        bounceMarkAlpha = 1f,
                        particles = p.particles + dust
                    )

                    // Practice bowling target hit evaluation
                    if (st.config.mode == MatchMode.PRACTICE_BOWLING) {
                        val hitDist = CricketPhysics.distanceXZ(x, z, p.targetX, p.targetZ)
                        val pts = when {
                            hitDist < 0.45f -> 10
                            hitDist < 1.15f -> 6
                            else -> 2
                        }
                        val good = pts >= 6
                        val newStreak = if (good) p.practiceStreak + 1 else 0
                        p = p.copy(
                            practiceBalls = p.practiceBalls + 1,
                            practiceScore = p.practiceScore + pts,
                            practiceStreak = newStreak,
                            practiceBestStreak = maxOf(p.practiceBestStreak, newStreak),
                            bannerTextEn = if (pts == 10) "BULLSEYE! +10" else if (pts == 6) "GOOD LENGTH +6" else "OFF TARGET +2",
                            bannerTextHi = if (pts == 10) "सटीक निशाना! +10" else if (pts == 6) "अच्छी लेंथ +6" else "निशाना चूका +2",
                            bannerColor = if (pts == 10) Color(0xFFF5B727) else if (pts == 6) Color(0xFF2ECC71) else Color(0xFFB8CEC3),
                            bannerAlpha = 1f,
                            crowdExcitement = if (pts == 10) 0.9f else 0.35f,
                            particles = if (pts >= 6) CricketPhysics.createCelebrationParticles(x, 0.4f, z, Color(0xFFF5B727), 16) else p.particles
                        )
                    }
                }

                // Animate swing progress
                val swingProg = if (p.batsmanSwingProgress > 0f && p.batsmanSwingProgress < 1f) {
                    (p.batsmanSwingProgress + dt * 5.2f).coerceAtMost(1f)
                } else p.batsmanSwingProgress

                val trail = (p.ballTrail + TrailPoint(x, y, z)).takeLast(14)

                // Check AI batsman swing when player is bowling
                var aiSwing = false
                if (!st.isPlayerBatting && st.config.mode != MatchMode.PRACTICE_BOWLING && z in 0.9f..2.3f && !p.swingRequested && !currentDeliveryIsWide) {
                    val aiSkill = ((st.config.difficulty.aiSkill + st.adaptiveAiOffset) * _settings.value.customAiAggression.coerceIn(0.70f, 1.35f)).coerceIn(0.25f, 0.94f)
                    if (Random.nextFloat() < aiSkill * 0.88f) {
                        aiSwing = true
                        val aiShot = ShotType.entries.filter { it != ShotType.DEFEND || Random.nextFloat() < 0.25f }.random()
                        p = p.copy(selectedShot = aiShot, batsmanShot = aiShot, swingRequested = true, batsmanSwingProgress = 0.2f)
                    }
                }

                // Check bat contact
                if ((p.swingRequested || aiSwing) && z in 0.25f..3.6f && !currentDeliveryIsWide) {
                    val batterRating = currentStrikerRating(st)
                    val timingBonus = if (st.isPlayerBatting) {
                        ((_career.value.skillTiming - 55) * 0.006f) + ((_settings.value.customTimingWindow - 1f) * 0.16f)
                    } else 0f
                    val timingResult = CricketPhysics.evaluateTimingDetailed(
                        ballZ = z,
                        shot = p.selectedShot,
                        batterSkillBonus = timingBonus,
                        footwork = p.footwork,
                        lengthLabel = p.predictedLengthLabel
                    )
                    val timing = timingResult.rating
                    if (timing != TimingRating.MISS) {
                        val powerBonus = if (st.isPlayerBatting) (_career.value.skillPower - 55) * 0.008f else 0f
                        val (svx, svy, svz) = CricketPhysics.computeShotVelocity(
                            shot = p.selectedShot,
                            timing = timing,
                            aimDeg = if (st.isPlayerBatting) p.battingAimDeg else (Random.nextFloat() * 70f - 35f),
                            ballX = x,
                            batterRating = batterRating,
                            powerBonus = powerBonus
                        )
                        currentDeliveryShotAngle = p.selectedShot.baseAngleDeg + (if (st.isPlayerBatting) p.battingAimDeg else 0f)
                        audio.playBatCrack(timing == TimingRating.PERFECT)
                        val isLofted = timing == TimingRating.PERFECT && p.selectedShot == ShotType.LOFT
                        p = p.copy(
                            phase = BallPhase.BALL_IN_PLAY,
                            ballX = x, ballY = y.coerceAtLeast(0.42f), ballZ = z,
                            ballVx = svx, ballVy = svy, ballVz = svz,
                            ballHitBat = true,
                            ballBounced = false,
                            ballTrail = listOf(TrailPoint(x, y, z)),
                            lastTiming = timing,
                            lastTimingDeltaMs = timingResult.deltaMs,
                            cameraShake = if (isLofted) 0.65f else 0.25f,
                            cameraZoom = if (isLofted) 1.07f else 1.03f,
                            batsmanSwingProgress = 0.6f,
                            particles = if (timing == TimingRating.PERFECT) {
                                CricketPhysics.createCelebrationParticles(x, 0.7f, z, Color(0xFFFFD566), 14)
                            } else p.particles
                        )

                        // In fielding practice, immediately trigger a catch drill prompt
                        if (st.config.mode == MatchMode.PRACTICE_FIELDING) {
                            p = p.copy(
                                catchPromptActive = true,
                                catchPromptTimer = 1.45f,
                                bannerTextEn = "TAP CATCH!",
                                bannerTextHi = "कैच पकड़ें!",
                                bannerColor = Color(0xFFFFD566),
                                bannerAlpha = 1f
                            )
                        }
                        _matchState.update { it.copy(physics = p) }
                        return
                    } else {
                        p = p.copy(lastTiming = TimingRating.MISS, lastTimingDeltaMs = timingResult.deltaMs)
                    }
                }

                // Check wide or bowled or keeper collect
                if (z <= 0.1f && !p.ballHitBat) {
                    val hitsStumps = abs(x) <= CricketPhysics.STUMP_WIDTH * 1.15f && y <= CricketPhysics.STUMP_HEIGHT * 1.05f && !currentDeliveryIsWide
                    if (hitsStumps && st.config.mode != MatchMode.PRACTICE_BOWLING && st.config.mode != MatchMode.PRACTICE_FIELDING) {
                        _matchState.update { it.copy(physics = p.copy(ballX = x, ballY = y, ballZ = 0f, ballTrail = trail)) }
                        resolveWicket(WicketType.BOWLED)
                        return
                    } else if (z <= -3.4f) {
                        _matchState.update { it.copy(physics = p.copy(ballX = x, ballY = y, ballZ = z, ballTrail = trail)) }
                        if (st.config.mode == MatchMode.PRACTICE_BOWLING) {
                            _matchState.update { it.copy(physics = p.copy(phase = BallPhase.BALL_DEAD, deadTimer = 0.9f)) }
                        } else if (currentDeliveryIsWide) {
                            resolveExtra(isWide = true, isNoBall = false)
                        } else if (currentDeliveryIsNoBall) {
                            resolveExtra(isWide = false, isNoBall = true)
                        } else {
                            resolveRunsCompleted(0, isBoundary = false, bannerEn = "DOT BALL", bannerHi = "डॉट बॉल", color = Color(0xFFB8CEC3))
                        }
                        return
                    }
                }

                p = p.copy(
                    ballX = x, ballY = y, ballZ = z,
                    ballVx = vx, ballVy = vy, ballVz = vz,
                    ballBounced = bounced,
                    ballTrail = trail,
                    batsmanSwingProgress = swingProg,
                    ballActiveTime = p.ballActiveTime + dt
                )
            }

            BallPhase.BALL_IN_PLAY -> {
                val stadium = GameCatalog.stadiumById(st.config.stadiumId)
                var vx = p.ballVx
                var vy = p.ballVy + CricketPhysics.GRAVITY * dt
                var vz = p.ballVz
                var x = p.ballX + vx * dt
                var y = p.ballY + vy * dt
                var z = p.ballZ + vz * dt
                var bounced = p.ballBounced

                // Air drag
                vx *= (1f - 0.16f * dt)
                vz *= (1f - 0.16f * dt)

                if (y <= 0.05f && vy < 0f) {
                    y = 0.05f
                    vy = -vy * 0.42f
                    vx *= 0.80f
                    vz *= 0.80f
                    bounced = true
                } else if (y <= 0.06f) {
                    vx *= (1f - 1.35f * dt)
                    vz *= (1f - 1.35f * dt)
                }

                val distFromCenter = CricketPhysics.boundaryDistance(x, z)
                if (distFromCenter > currentBallMaxDist) currentBallMaxDist = distFromCenter

                // Move fielders toward ball
                val updatedFielders = p.fielders.map { f ->
                    if (f.isKeeper && z > 8f) f
                    else {
                        val d = CricketPhysics.distanceXZ(f.x, f.z, x, z)
                        if (d > 0.6f && d < 36f) {
                            val speed = 6.8f
                            val nx = f.x + ((x - f.x) / d) * speed * dt
                            val nz = f.z + ((z - f.z) / d) * speed * dt
                            f.copy(x = nx, z = nz, runCycle = f.runCycle + dt * 11f, isDiving = d < 2.2f && y in 0.2f..1.8f)
                        } else f.copy(isDiving = false)
                    }
                }

                // Animate running between wickets
                var tripProg = p.runTripProgress
                var runsDone = p.runsCompletedThisBall
                var running = p.runningBetweenWickets
                if (running) {
                    val speedBonus = if (st.isPlayerBatting) (_career.value.skillSpeed - 55) * 0.005f else 0f
                    tripProg += dt * (0.68f + speedBonus)
                    if (tripProg >= 1f) {
                        runsDone += 1
                        tripProg = 0f
                        running = !st.isPlayerBatting && runsDone < 2 && distFromCenter > 22f
                    }
                }

                // Check boundary 6 / 4
                if (distFromCenter >= stadium.boundaryRadius && !p.ballCrossedBoundary) {
                    val isSix = !bounced && p.ballActiveTime > 0.45f
                    val runs = if (isSix) 6 else 4
                    val shotMeters = if (isSix) (distFromCenter + (y * 1.4f).coerceAtLeast(10f)).coerceIn(66f, 108f) else distFromCenter.coerceIn(60f, 70f)
                    _matchState.update {
                        it.copy(
                            physics = p.copy(
                                ballX = x, ballY = y, ballZ = z,
                                ballCrossedBoundary = true,
                                lastShotDistanceMeters = shotMeters,
                                fielders = updatedFielders,
                                ballTrail = (p.ballTrail + TrailPoint(x, y, z)).takeLast(18),
                                particles = CricketPhysics.createCelebrationParticles(x, y.coerceAtLeast(1f), z, if (isSix) Color(0xFFFFD566) else Color(0xFF2ECC71), if (isSix) 34 else 20)
                            )
                        )
                    }
                    audio.playCrowdRoar(big = isSix)
                    resolveRunsCompleted(
                        runs = runs,
                        isBoundary = true,
                        bannerEn = if (isSix) "MAXIMUM! SIX!" else "FOUR!",
                        bannerHi = if (isSix) "शानदार छक्का! 6" else "चौका! 4",
                        color = if (isSix) Color(0xFFFFD566) else Color(0xFF2ECC71)
                    )
                    return
                }

                // Check fielder catch or ground intercept
                val closestIdx = updatedFielders.indices.minByOrNull { CricketPhysics.distanceXZ(updatedFielders[it].x, updatedFielders[it].z, x, z) } ?: -1
                if (closestIdx >= 0 && p.ballActiveTime > 0.25f) {
                    val cf = updatedFielders[closestIdx]
                    val dist = CricketPhysics.distanceXZ(cf.x, cf.z, x, z)
                    if (!bounced && y in 0.2f..2.2f && dist < 1.9f && st.config.mode != MatchMode.PRACTICE_BATTING && st.config.mode != MatchMode.PRACTICE_FIELDING) {
                        // Catch!
                        if (!st.isPlayerBatting) {
                            // Player gets interactive catch prompt
                            if (!p.catchPromptActive) {
                                p = p.copy(catchPromptActive = true, catchPromptTimer = 1.15f, activeFielderIdx = closestIdx)
                            }
                        } else {
                            // AI catches player
                            _matchState.update { it.copy(physics = p.copy(ballX = x, ballY = y, ballZ = z, fielders = updatedFielders, ballCaughtOnFull = true)) }
                            audio.playCrowdRoar(big = true)
                            resolveWicket(WicketType.CAUGHT)
                            return
                        }
                    } else if (bounced && dist < 1.4f && p.ballActiveTime > 0.55f) {
                        // Ground stop & throw!
                        val ballSpeed = hypot(vx, vz)
                        if (ballSpeed < 18f || dist < 1.0f) {
                            // Potential run-out if batter mid-crease!
                            if (running && tripProg in 0.28f..0.82f && st.config.mode != MatchMode.PRACTICE_BATTING && Random.nextFloat() < 0.45f) {
                                _matchState.update { it.copy(physics = p.copy(ballX = 0f, ballY = 0.4f, ballZ = 0f, fielders = updatedFielders)) }
                                resolveWicket(WicketType.RUN_OUT)
                                return
                            }
                            val autoRuns = if (runsDone > 0) runsDone else when {
                                distFromCenter > 42f -> 2
                                distFromCenter > 20f -> 1
                                else -> 0
                            }
                            _matchState.update { it.copy(physics = p.copy(ballX = x, ballY = y, ballZ = z, fielders = updatedFielders)) }
                            val bEn = when (autoRuns) { 0 -> "DOT BALL"; 1 -> "1 RUN"; 2 -> "2 RUNS"; else -> "$autoRuns RUNS" }
                            val bHi = when (autoRuns) { 0 -> "डॉट बॉल"; 1 -> "1 रन"; 2 -> "2 रन"; else -> "$autoRuns रन" }
                            resolveRunsCompleted(autoRuns, isBoundary = false, bannerEn = bEn, bannerHi = bHi, color = if (autoRuns > 0) Color(0xFF64B5F6) else Color(0xFFB8CEC3))
                            return
                        }
                    }
                }

                // Stop when ball loses energy
                if (bounced && hypot(vx, vz) < 2.2f && p.ballActiveTime > 0.9f) {
                    val autoRuns = if (runsDone > 0) runsDone else when {
                        distFromCenter > 36f -> 2
                        distFromCenter > 15f -> 1
                        else -> 0
                    }
                    _matchState.update { it.copy(physics = p.copy(ballX = x, ballY = y, ballZ = z, fielders = updatedFielders)) }
                    resolveRunsCompleted(
                        runs = autoRuns,
                        isBoundary = false,
                        bannerEn = if (autoRuns == 0) "DOT BALL" else "$autoRuns RUN${if (autoRuns > 1) "S" else ""}",
                        bannerHi = if (autoRuns == 0) "डॉट बॉल" else "$autoRuns रन",
                        color = if (autoRuns > 0) Color(0xFF64B5F6) else Color(0xFFB8CEC3)
                    )
                    return
                }

                val trail = (p.ballTrail + TrailPoint(x, y, z)).takeLast(18)
                val zoom = (p.cameraZoom + ((if (y > 4f) 0.92f else 1.0f) - p.cameraZoom) * dt * 2f)
                val pan = (x * 0.012f).coerceIn(-0.45f, 0.45f)
                val batsmanZ = if (running) (if (runsDone % 2 == 0) 1f + tripProg * 17.5f else 18.5f - tripProg * 17.5f) else p.batsmanZ
                val nsZ = if (running) (if (runsDone % 2 == 0) 18.5f - tripProg * 17.5f else 1f + tripProg * 17.5f) else p.nonStrikerZ

                p = p.copy(
                    ballX = x, ballY = y, ballZ = z,
                    ballVx = vx, ballVy = vy, ballVz = vz,
                    ballBounced = bounced,
                    ballTrail = trail,
                    fielders = updatedFielders,
                    cameraZoom = zoom,
                    cameraPanX = pan,
                    batsmanZ = batsmanZ,
                    nonStrikerZ = nsZ,
                    runningBetweenWickets = running,
                    runTripProgress = tripProg,
                    runsCompletedThisBall = runsDone,
                    ballActiveTime = p.ballActiveTime + dt
                )
            }

            BallPhase.BALL_DEAD -> {
                val left = p.deadTimer - dt
                val zoom = p.cameraZoom + (1f - p.cameraZoom) * dt * 3f
                val pan = p.cameraPanX + (0f - p.cameraPanX) * dt * 3f
                if (left <= 0f) {
                    checkInningsOrNextBall()
                    return
                }
                p = p.copy(deadTimer = left, cameraZoom = zoom, cameraPanX = pan)
            }

            else -> Unit
        }

        _matchState.update { it.copy(physics = p) }
    }

    private fun currentStrikerRating(st: MatchState): Int {
        val team = GameCatalog.teamById(st.activeInnings.battingTeamId)
        val p = team.squad.getOrNull(st.activeInnings.strikerIndex) ?: return 70
        return if (st.isPlayerBatting && st.activeInnings.strikerIndex == 0) {
            (_career.value.overallRating + p.batRating) / 2
        } else p.batRating
    }

    private fun resolveExtra(isWide: Boolean, isNoBall: Boolean) {
        val st = _matchState.value
        val inn = st.activeInnings
        val batTeam = GameCatalog.teamById(inn.battingTeamId)
        val bowlTeam = GameCatalog.teamById(inn.bowlingTeamId)
        val batter = batTeam.squad.getOrElse(inn.strikerIndex) { batTeam.squad.first() }
        val bowler = bowlTeam.squad.getOrElse(inn.currentBowlerIndex) { bowlTeam.squad.last() }
        val label = if (isWide) "Wd" else "Nb"
        val event = BallEvent(
            over = inn.legalBalls / 6,
            ballInOver = inn.legalBalls % 6,
            runsOffBat = 0, extras = 1,
            isWide = isWide, isNoBall = isNoBall, isWicket = false,
            batterName = displayPlayerName(batter), bowlerName = bowler.name,
            label = label,
            commentaryEn = if (isWide) "Wide ball called." else "No ball! Free run awarded.",
            commentaryHi = if (isWide) "वाइड बॉल!" else "नो बॉल!"
        )
        val bStat = inn.bowlingStats[bowler.id] ?: BowlerMatchStat(bowler.id, bowler.name)
        val newBowlStats = inn.bowlingStats + (bowler.id to bStat.copy(
            runsConceded = bStat.runsConceded + 1,
            wides = bStat.wides + if (isWide) 1 else 0,
            noBalls = bStat.noBalls + if (isNoBall) 1 else 0
        ))
        val newInn = inn.copy(
            runs = inn.runs + 1,
            wides = inn.wides + if (isWide) 1 else 0,
            noBalls = inn.noBalls + if (isNoBall) 1 else 0,
            partnershipRuns = inn.partnershipRuns + 1,
            bowlingStats = newBowlStats,
            recentBalls = (inn.recentBalls + event).takeLast(6),
            allEvents = inn.allEvents + event
        )
        applyUpdatedInnings(newInn, isWide.let { if (it) "WIDE +1" else "NO BALL +1" }, if (isWide) "वाइड +1" else "नो बॉल +1", Color(0xFFFFB74D), 0.3f)
        audio.speak(event.commentaryEn, event.commentaryHi)
    }

    private fun resolveRunsCompleted(runs: Int, isBoundary: Boolean, bannerEn: String, bannerHi: String, color: Color) {
        val st = _matchState.value
        val inn = st.activeInnings

        // Practice batting mode updates practice score directly
        if (st.config.mode == MatchMode.PRACTICE_BATTING) {
            val newStreak = if (runs >= 4) st.physics.practiceStreak + 1 else if (runs > 0) st.physics.practiceStreak else 0
            _matchState.update {
                it.copy(
                    physics = it.physics.copy(
                        phase = BallPhase.BALL_DEAD,
                        deadTimer = 1.25f,
                        practiceBalls = it.physics.practiceBalls + 1,
                        practiceScore = it.physics.practiceScore + runs,
                        practiceStreak = newStreak,
                        practiceBestStreak = maxOf(it.physics.practiceBestStreak, newStreak),
                        bannerTextEn = bannerEn,
                        bannerTextHi = bannerHi,
                        bannerColor = color,
                        bannerAlpha = 1f,
                        crowdExcitement = if (runs >= 4) 0.95f else 0.3f
                    )
                )
            }
            if (runs == 6) audio.speak("Huge six in the nets!", "नेट्स में शानदार छक्का!")
            else if (runs == 4) audio.speak("Crisp boundary!", "शानदार चौका!")
            return
        }

        val batTeam = GameCatalog.teamById(inn.battingTeamId)
        val bowlTeam = GameCatalog.teamById(inn.bowlingTeamId)
        val batter = batTeam.squad.getOrElse(inn.strikerIndex) { batTeam.squad.first() }
        val bowler = bowlTeam.squad.getOrElse(inn.currentBowlerIndex) { bowlTeam.squad.last() }

        val commEn = when (runs) {
            6 -> "What a magnificent six by ${displayPlayerName(batter)}!"
            4 -> "Brilliant boundary! Four runs."
            0 -> "Tight delivery, no run."
            else -> "$runs run${if (runs > 1) "s" else ""} taken."
        }
        val commHi = when (runs) {
            6 -> "शानदार छक्का!"
            4 -> "बेहतरीन चौका!"
            0 -> "अच्छी गेंद, कोई रन नहीं।"
            else -> "$runs रन।"
        }
        val event = BallEvent(
            over = inn.legalBalls / 6,
            ballInOver = inn.legalBalls % 6,
            runsOffBat = runs, extras = 0,
            isWide = false, isNoBall = false, isWicket = false,
            batterName = displayPlayerName(batter), bowlerName = bowler.name,
            label = runs.toString(),
            shotAngleDeg = currentDeliveryShotAngle,
            distanceMeters = currentBallMaxDist.coerceAtLeast(if (runs == 6) 72f else if (runs == 4) 64f else runs * 14f),
            commentaryEn = commEn, commentaryHi = commHi
        )
        val batStat = inn.battingStats[batter.id] ?: BatterMatchStat(batter.id, displayPlayerName(batter))
        val newBatStats = inn.battingStats + (batter.id to batStat.copy(
            runs = batStat.runs + runs,
            balls = batStat.balls + 1,
            fours = batStat.fours + if (runs == 4) 1 else 0,
            sixes = batStat.sixes + if (runs == 6) 1 else 0
        ))
        val bowlStat = inn.bowlingStats[bowler.id] ?: BowlerMatchStat(bowler.id, bowler.name)
        val newBowlStats = inn.bowlingStats + (bowler.id to bowlStat.copy(
            legalBalls = bowlStat.legalBalls + 1,
            runsConceded = bowlStat.runsConceded + runs
        ))

        val newLegal = inn.legalBalls + 1
        var sIdx = inn.strikerIndex
        var nsIdx = inn.nonStrikerIndex
        if (runs % 2 == 1) { val tmp = sIdx; sIdx = nsIdx; nsIdx = tmp }
        var bowlerIdx = inn.currentBowlerIndex
        if (newLegal % 6 == 0) {
            val tmp = sIdx; sIdx = nsIdx; nsIdx = tmp
            bowlerIdx = rotateBowlerIndex(bowlerIdx)
        }

        val newInn = inn.copy(
            runs = inn.runs + runs,
            legalBalls = newLegal,
            partnershipRuns = inn.partnershipRuns + runs,
            partnershipBalls = inn.partnershipBalls + 1,
            strikerIndex = sIdx,
            nonStrikerIndex = nsIdx,
            currentBowlerIndex = bowlerIdx,
            battingStats = newBatStats,
            bowlingStats = newBowlStats,
            recentBalls = (inn.recentBalls + event).takeLast(6),
            allEvents = inn.allEvents + event
        )
        applyUpdatedInnings(newInn, bannerEn, bannerHi, color, if (isBoundary) 1f else 0.3f)
        if (isBoundary || runs == 0) audio.speak(commEn, commHi)
    }

    private fun resolveWicket(type: WicketType) {
        val st = _matchState.value
        val inn = st.activeInnings

        audio.playStumpsRattle()
        audio.playCrowdRoar(big = true)

        if (st.config.mode == MatchMode.PRACTICE_BATTING) {
            _matchState.update {
                it.copy(
                    physics = it.physics.copy(
                        phase = BallPhase.BALL_DEAD,
                        deadTimer = 1.4f,
                        stumpsBroken = type == WicketType.BOWLED,
                        stumpDebris = if (type == WicketType.BOWLED) CricketPhysics.createStumpDebris(0f) else emptyList(),
                        practiceBalls = it.physics.practiceBalls + 1,
                        practiceStreak = 0,
                        bannerTextEn = "OUT! ${type.name}",
                        bannerTextHi = "आउट!",
                        bannerColor = Color(0xFFD93238),
                        bannerAlpha = 1f,
                        cameraShake = 0.8f
                    )
                )
            }
            audio.speak("Out in the nets! Resetting.", "आउट! अगली गेंद।")
            return
        }

        val batTeam = GameCatalog.teamById(inn.battingTeamId)
        val bowlTeam = GameCatalog.teamById(inn.bowlingTeamId)
        val batter = batTeam.squad.getOrElse(inn.strikerIndex) { batTeam.squad.first() }
        val bowler = bowlTeam.squad.getOrElse(inn.currentBowlerIndex) { bowlTeam.squad.last() }

        val dismissal = when (type) {
            WicketType.BOWLED -> "b ${bowler.name}"
            WicketType.CAUGHT -> "c fielder b ${bowler.name}"
            WicketType.LBW -> "lbw b ${bowler.name}"
            WicketType.RUN_OUT -> "run out"
        }
        val commEn = when (type) {
            WicketType.BOWLED -> "Clean bowled! Stumps shattered!"
            WicketType.CAUGHT -> "In the air and taken! Huge wicket!"
            WicketType.RUN_OUT -> "Direct hit! Run out!"
            WicketType.LBW -> "Plumb in front! Out LBW!"
        }
        val commHi = when (type) {
            WicketType.BOWLED -> "क्लीन बोल्ड! स्टंप उड़ गए!"
            WicketType.CAUGHT -> "शानदार कैच! आउट!"
            WicketType.RUN_OUT -> "रन आउट!"
            WicketType.LBW -> "एलबीडब्ल्यू आउट!"
        }

        val newLegal = inn.legalBalls + 1
        val newWickets = inn.wickets + 1
        val event = BallEvent(
            over = inn.legalBalls / 6,
            ballInOver = inn.legalBalls % 6,
            runsOffBat = 0, extras = 0,
            isWide = false, isNoBall = false, isWicket = true, wicketType = type,
            batterName = displayPlayerName(batter), bowlerName = bowler.name,
            label = "W",
            commentaryEn = commEn, commentaryHi = commHi
        )
        val batStat = inn.battingStats[batter.id] ?: BatterMatchStat(batter.id, displayPlayerName(batter))
        val newBatStats = inn.battingStats + (batter.id to batStat.copy(
            balls = batStat.balls + 1, isOut = true, dismissalText = dismissal
        ))
        val bowlStat = inn.bowlingStats[bowler.id] ?: BowlerMatchStat(bowler.id, bowler.name)
        val newBowlStats = inn.bowlingStats + (bowler.id to bowlStat.copy(
            legalBalls = bowlStat.legalBalls + 1,
            wickets = bowlStat.wickets + if (type != WicketType.RUN_OUT) 1 else 0
        ))
        val fow = inn.fallOfWickets + FallOfWicket(newWickets, inn.runs, "${newLegal / 6}.${newLegal % 6}", displayPlayerName(batter))

        val nextIdx = inn.nextBatterIndex
        var bowlerIdx = inn.currentBowlerIndex
        var sIdx = nextIdx.coerceAtMost(batTeam.squad.lastIndex)
        var nsIdx = inn.nonStrikerIndex
        if (newLegal % 6 == 0) {
            val tmp = sIdx; sIdx = nsIdx; nsIdx = tmp
            bowlerIdx = rotateBowlerIndex(bowlerIdx)
        }
        val newInn = inn.copy(
            wickets = newWickets,
            legalBalls = newLegal,
            partnershipRuns = 0,
            partnershipBalls = 0,
            strikerIndex = sIdx,
            nonStrikerIndex = nsIdx,
            nextBatterIndex = (nextIdx + 1).coerceAtMost(batTeam.squad.size),
            currentBowlerIndex = bowlerIdx,
            battingStats = newBatStats,
            bowlingStats = newBowlStats,
            recentBalls = (inn.recentBalls + event).takeLast(6),
            allEvents = inn.allEvents + event,
            fallOfWickets = fow
        )
        _matchState.update {
            val updated = if (it.currentInningsNumber == 2) it.copy(innings2 = newInn) else it.copy(innings1 = newInn)
            updated.copy(
                physics = updated.physics.copy(
                    phase = BallPhase.BALL_DEAD,
                    deadTimer = 1.65f,
                    stumpsBroken = type == WicketType.BOWLED || type == WicketType.RUN_OUT,
                    stumpDebris = if (type == WicketType.BOWLED || type == WicketType.RUN_OUT) CricketPhysics.createStumpDebris(0f) else emptyList(),
                    particles = CricketPhysics.createCelebrationParticles(0f, 0.8f, 0f, Color(0xFFD93238), 26),
                    bannerTextEn = "WICKET! ${type.name.replace('_', ' ')}",
                    bannerTextHi = "विकेट! आउट",
                    bannerColor = Color(0xFFD93238),
                    bannerAlpha = 1f,
                    cameraShake = 0.9f,
                    crowdExcitement = 1f
                )
            )
        }
        audio.speak(commEn, commHi)
    }

    private fun applyUpdatedInnings(newInn: InningsState, bannerEn: String, bannerHi: String, color: Color, crowd: Float) {
        _matchState.update {
            val base = if (it.currentInningsNumber == 2) it.copy(innings2 = newInn) else it.copy(innings1 = newInn)
            base.copy(
                physics = base.physics.copy(
                    phase = BallPhase.BALL_DEAD,
                    deadTimer = 1.35f,
                    bannerTextEn = bannerEn,
                    bannerTextHi = bannerHi,
                    bannerColor = color,
                    bannerAlpha = 1f,
                    crowdExcitement = maxOf(base.physics.crowdExcitement, crowd)
                )
            )
        }
    }

    private fun rotateBowlerIndex(current: Int): Int {
        return when (current) {
            7 -> 8
            8 -> 9
            9 -> 10
            10 -> 6
            else -> 7
        }
    }

    private fun checkInningsOrNextBall() {
        val st = _matchState.value
        // Practice modes loop infinitely until user exits
        if (st.config.mode == MatchMode.PRACTICE_BATTING || st.config.mode == MatchMode.PRACTICE_BOWLING || st.config.mode == MatchMode.PRACTICE_FIELDING) {
            prepareNextBall(autoStartAiBowl = st.config.mode != MatchMode.PRACTICE_BOWLING)
            return
        }

        val inn = st.activeInnings
        val maxBalls = st.config.overs * 6
        val allOut = inn.wickets >= 10
        val oversDone = inn.legalBalls >= maxBalls
        val targetReached = st.currentInningsNumber == 2 && inn.runs > st.innings1.runs

        if (st.currentInningsNumber == 1 && (allOut || oversDone)) {
            if (st.config.mode == MatchMode.MY_PLAYER_CAREER) {
                val canBowl = _career.value.role == PlayerRole.BOWLER || _career.value.role == PlayerRole.ALL_ROUNDER
                if (canBowl) startMyPlayerBowlingOver(inn) else autoFinishMyPlayerMatch(inn)
            } else {
                _matchState.update { it.copy(phase = MatchPhase.INNINGS_BREAK) }
                audio.speak("Innings complete. Target is ${inn.runs + 1} runs.", "पारी समाप्त। लक्ष्य ${inn.runs + 1} रन है।")
            }
        } else if (st.currentInningsNumber == 2 && (allOut || oversDone || targetReached)) {
            completeMatch()
        } else if (st.config.mode == MatchMode.MY_PLAYER_CAREER && !st.isPlayerBatting) {
            // In MY_PLAYER_CAREER bowling turn: ONLY bowl your own player's 1 over (6 legal balls), then auto-finish!
            if (inn.legalBalls >= 6 || inn.currentBowlerIndex != 0) {
                autoFinishAfterMyPlayerOver(inn)
            } else {
                prepareNextBall(autoStartAiBowl = false)
            }
        } else if (st.config.mode == MatchMode.MY_PLAYER_CAREER && st.isPlayerBatting) {
            val myPlayerOut = inn.battingStats["${st.config.playerTeamId}_p0"]?.isOut == true
            if (myPlayerOut) {
                val canBowl = _career.value.role == PlayerRole.BOWLER || _career.value.role == PlayerRole.ALL_ROUNDER
                if (canBowl) startMyPlayerBowlingOver(inn) else autoFinishMyPlayerMatch(inn)
            } else if (inn.strikerIndex != 0) {
                // Non-striker teammate is on strike — auto-sim their turn so user NEVER controls another player!
                autoSimSinglePartnerBall()
            } else {
                prepareNextBall(autoStartAiBowl = true)
            }
        } else {
            // Adaptive AI tweaks slightly based on run rate
            if (_settings.value.adaptiveAi) {
                val expectedRr = 7.5f
                val delta = ((inn.runRate - expectedRr) * 0.01f).coerceIn(-0.14f, 0.14f)
                _matchState.update { it.copy(adaptiveAiOffset = delta) }
            }
            prepareNextBall(autoStartAiBowl = st.isPlayerBatting)
        }
    }

    private fun autoSimSinglePartnerBall() {
        val st = _matchState.value
        val inn = st.activeInnings
        val batTeam = GameCatalog.teamById(inn.battingTeamId)
        val partnerIdx = inn.strikerIndex
        val partner = batTeam.squad.getOrNull(partnerIdx) ?: return
        val outcomeRoll = Random.nextFloat()
        val runsScored = when {
            outcomeRoll < 0.08f -> -1 // wicket
            outcomeRoll < 0.36f -> 0
            outcomeRoll < 0.68f -> 1
            outcomeRoll < 0.80f -> 2
            outcomeRoll < 0.92f -> 4
            else -> 6
        }
        val isWkt = runsScored == -1
        val legalAdd = 1
        val actualRuns = if (isWkt) 0 else runsScored
        val prevStat = inn.battingStats[partner.id] ?: BatterMatchStat(partner.id, partner.name)
        val newStat = prevStat.copy(
            runs = prevStat.runs + actualRuns,
            balls = prevStat.balls + 1,
            fours = prevStat.fours + if (actualRuns == 4) 1 else 0,
            sixes = prevStat.sixes + if (actualRuns == 6) 1 else 0,
            isOut = isWkt,
            dismissalText = if (isWkt) "b auto-sim" else prevStat.dismissalText
        )
        val newLegalBalls = inn.legalBalls + legalAdd
        val endOfOver = newLegalBalls % 6 == 0
        var nextStriker = if (isWkt) inn.nextBatterIndex else inn.strikerIndex
        var nextNonStriker = inn.nonStrikerIndex
        val nextBatIdx = if (isWkt) inn.nextBatterIndex + 1 else inn.nextBatterIndex
        if (!isWkt && actualRuns % 2 == 1) {
            val tmp = nextStriker; nextStriker = nextNonStriker; nextNonStriker = tmp
        }
        if (endOfOver) {
            val tmp = nextStriker; nextStriker = nextNonStriker; nextNonStriker = tmp
        }
        val ev = BallEvent(
            over = inn.legalBalls / 6,
            ballInOver = inn.legalBalls % 6,
            runsOffBat = actualRuns,
            extras = 0,
            isWide = false,
            isNoBall = false,
            isWicket = isWkt,
            batterName = partner.name,
            bowlerName = "Auto Sim",
            label = if (isWkt) "W" else "$actualRuns",
            commentaryEn = "Partner ${partner.name}: ${if (isWkt) "OUT!" else "$actualRuns run(s)"} (auto-sim).",
            commentaryHi = "पार्टनर ${partner.name}: ${if (isWkt) "आउट!" else "$actualRuns रन"} (ऑटो-सिम)।"
        )
        val updatedInn = inn.copy(
            runs = inn.runs + actualRuns,
            wickets = inn.wickets + if (isWkt) 1 else 0,
            legalBalls = newLegalBalls,
            strikerIndex = nextStriker,
            nonStrikerIndex = nextNonStriker,
            nextBatterIndex = nextBatIdx,
            battingStats = inn.battingStats + (partner.id to newStat),
            recentBalls = (inn.recentBalls + ev).takeLast(6),
            allEvents = inn.allEvents + ev
        )
        _matchState.update {
            it.copy(
                innings1 = if (it.currentInningsNumber == 1) updatedInn else it.innings1,
                innings2 = if (it.currentInningsNumber == 2) updatedInn else it.innings2,
                physics = it.physics.copy(
                    phase = BallPhase.BALL_DEAD,
                    deadTimer = 0.55f,
                    bannerTextEn = if (isWkt) "PARTNER OUT (SIM)" else "PARTNER +$actualRuns (SIM)",
                    bannerTextHi = if (isWkt) "पार्टनर आउट (सिम)" else "पार्टनर +$actualRuns (सिम)",
                    bannerColor = if (isWkt) Color(0xFFFF5252) else Color(0xFF4FC3F7),
                    bannerAlpha = 1f
                )
            )
        }
    }

    private fun startMyPlayerBowlingOver(currentInn1: InningsState) {
        val st = _matchState.value
        val maxBalls = st.config.overs * 6
        val remBalls = (maxBalls - currentInn1.legalBalls).coerceAtLeast(0)
        val simExtraRuns = if (remBalls > 0 && currentInn1.wickets < 10) {
            ((remBalls / 6f) * Random.nextDouble(6.5, 10.5)).toInt()
        } else 0
        val finalInn1 = currentInn1.copy(
            runs = currentInn1.runs + simExtraRuns,
            legalBalls = maxBalls,
            wickets = minOf(10, currentInn1.wickets + if (remBalls > 6) Random.nextInt(1, 4) else 0)
        )
        // Assign career player (squad index 0) as the bowler for their 1 over!
        val oppInn = createInnings(st.config.opponentTeamId, st.config.playerTeamId).copy(
            currentBowlerIndex = 0
        )
        _matchState.update {
            it.copy(
                phase = MatchPhase.INNINGS_2,
                innings1 = finalInn1,
                innings2 = oppInn,
                currentInningsNumber = 2,
                physics = LivePhysicsState(
                    fielders = CricketPhysics.buildFielders(it.fieldPreset),
                    bannerTextEn = "YOUR OVER! BOWL 6 BALLS",
                    bannerTextHi = "आपका ओवर! 6 बॉल डालें",
                    bannerColor = Color(0xFFDCF24A),
                    bannerAlpha = 1f
                )
            )
        }
        audio.speak("Your turn to bowl! You have one over.", "आपकी गेंदबाज़ी की बारी! आपको एक ओवर डालना है।")
        prepareNextBall(autoStartAiBowl = false)
    }

    private fun autoFinishAfterMyPlayerOver(currentInn2: InningsState) {
        val st = _matchState.value
        val maxBalls = st.config.overs * 6
        val remBalls = (maxBalls - currentInn2.legalBalls).coerceAtLeast(0)
        val oppTeam = GameCatalog.teamById(st.config.opponentTeamId)
        val simExtra = if (remBalls > 0 && currentInn2.wickets < 10) {
            ((remBalls / 6f) * (oppTeam.overallRating * 0.11f) + Random.nextInt(-6, 9)).toInt().coerceAtLeast(0)
        } else 0
        val finalInn2 = currentInn2.copy(
            runs = currentInn2.runs + simExtra,
            legalBalls = maxBalls,
            wickets = minOf(10, currentInn2.wickets + if (remBalls > 6) Random.nextInt(1, 4) else 0)
        )
        _matchState.update { it.copy(innings2 = finalInn2) }
        completeMatch()
    }

    private fun autoFinishMyPlayerMatch(currentInn1: InningsState) {
        val st = _matchState.value
        val maxBalls = st.config.overs * 6
        val remBalls = (maxBalls - currentInn1.legalBalls).coerceAtLeast(0)
        val simExtraRuns = if (remBalls > 0 && currentInn1.wickets < 10) {
            ((remBalls / 6f) * Random.nextDouble(6.5, 10.5)).toInt()
        } else 0
        val finalInn1 = currentInn1.copy(
            runs = currentInn1.runs + simExtraRuns,
            legalBalls = maxBalls,
            wickets = minOf(10, currentInn1.wickets + if (remBalls > 6) Random.nextInt(1, 4) else 0)
        )
        val oppInnBase = createInnings(st.config.opponentTeamId, st.config.playerTeamId)
        val oppTeam = GameCatalog.teamById(st.config.opponentTeamId)
        val oppTargetRuns = ((oppTeam.overallRating * 0.135f * st.config.overs) + Random.nextInt(-10, 14)).toInt().coerceAtLeast(8)
        val oppFinal = oppInnBase.copy(
            runs = oppTargetRuns,
            wickets = Random.nextInt(2, 9),
            legalBalls = maxBalls
        )
        _matchState.update {
            it.copy(
                innings1 = finalInn1,
                innings2 = oppFinal,
                currentInningsNumber = 2
            )
        }
        completeMatch()
    }

    private fun completeMatch() {
        val st = _matchState.value
        val i1 = st.innings1
        val i2 = st.innings2 ?: return
        val t1 = GameCatalog.teamById(i1.battingTeamId)
        val t2 = GameCatalog.teamById(i2.battingTeamId)

        val isTie = i1.runs == i2.runs
        val winnerId = when {
            isTie -> null
            i2.runs > i1.runs -> i2.battingTeamId
            else -> i1.battingTeamId
        }
        val winnerTeam = winnerId?.let { GameCatalog.teamById(it) }
        val summaryEn = when {
            isTie -> "Match Tied! Thrilling finish!"
            i2.runs > i1.runs -> "${winnerTeam?.nameEn} won by ${10 - i2.wickets} wicket${if (10 - i2.wickets == 1) "" else "s"}"
            else -> "${winnerTeam?.nameEn} won by ${i1.runs - i2.runs} run${if (i1.runs - i2.runs == 1) "" else "s"}"
        }
        val summaryHi = when {
            isTie -> "मैच टाई हुआ! रोमांचक मुकाबला!"
            i2.runs > i1.runs -> "${winnerTeam?.nameHi} ${10 - i2.wickets} विकेट से जीता"
            else -> "${winnerTeam?.nameHi} ${i1.runs - i2.runs} रन से जीता"
        }

        // Player of the Match
        val allBat = (i1.battingStats.values + i2.battingStats.values)
        val allBowl = (i1.bowlingStats.values + i2.bowlingStats.values)
        val topBat = allBat.maxByOrNull { it.runs * 1.2f + it.sixes * 3f }
        val topBowl = allBowl.maxByOrNull { it.wickets * 25f - it.runsConceded * 0.4f }
        val potmName: String
        val potmStat: String
        if ((topBowl?.wickets ?: 0) >= 3 && (topBat?.runs ?: 0) < 40) {
            potmName = topBowl?.name ?: t1.squad.first().name
            potmStat = "${topBowl?.wickets}/${topBowl?.runsConceded} (${topBowl?.oversText})"
        } else {
            potmName = topBat?.name ?: t1.squad.first().name
            potmStat = "${topBat?.runs} (${topBat?.balls}b, ${topBat?.fours}x4, ${topBat?.sixes}x6)"
        }

        _matchState.update {
            it.copy(
                phase = MatchPhase.COMPLETED,
                winnerTeamId = winnerId,
                isTie = isTie,
                playerOfMatchName = potmName,
                playerOfMatchStat = potmStat,
                resultSummaryEn = summaryEn,
                resultSummaryHi = summaryHi
            )
        }

        // Update career & match history
        val playerWon = winnerId == st.config.playerTeamId
        val pInn = if (i1.battingTeamId == st.config.playerTeamId) i1 else i2
        val oInn = if (i1.battingTeamId == st.config.playerTeamId) i2 else i1
        val myId = "${st.config.playerTeamId}_p0"
        val isMyPlayer = st.config.mode == MatchMode.MY_PLAYER_CAREER
        val myBatStat = pInn.battingStats[myId]
        val myBowlStat = oInn.bowlingStats[myId]
        val matchFours = if (isMyPlayer) (myBatStat?.fours ?: 0) else pInn.allEvents.count { it.runsOffBat == 4 }
        val matchSixes = if (isMyPlayer) (myBatStat?.sixes ?: 0) else pInn.allEvents.count { it.runsOffBat == 6 }
        val matchWktsTaken = if (isMyPlayer) (myBowlStat?.wickets ?: 0) else oInn.wickets

        val c = _career.value
        val newRuns = c.totalRuns + pInn.runs
        val newSixes = c.totalSixes + matchSixes
        val newWkts = c.totalWickets + matchWktsTaken
        val newAch = c.unlockedAchievements.toMutableSet()
        var xpGain = if (playerWon) 3 else 1
        if (playerWon && "first_win" !in newAch) { newAch.add("first_win"); xpGain += 2 }
        if (newSixes >= 5 && "big_hitter" !in newAch) { newAch.add("big_hitter"); xpGain += 3 }
        if (newRuns >= 50 && "half_century" !in newAch) { newAch.add("half_century"); xpGain += 3 }
        if (newWkts >= 5 && "wicket_taker" !in newAch) { newAch.add("wicket_taker"); xpGain += 3 }

        val matchLongestSix = pInn.allEvents.filter { it.runsOffBat == 6 }.maxOfOrNull { it.distanceMeters.toInt() } ?: 0
        val playerTopRuns = if (isMyPlayer) {
            myBatStat?.runs ?: 0
        } else {
            pInn.battingStats.values.maxOfOrNull { it.runs } ?: 0
        }
        val reward = c.activeTier.matchRewardCoins
        val sponsorBonus = sponsorBonusPerMatch(c)
        val capBonus = if (c.leadershipRole == LeadershipRole.CAPTAIN) (reward * 0.1f).toInt() else 0
        val tourBonus = if (st.config.worldTourStopId != null && playerWon) 220 else 0
        val fmt = st.config.format
        val nextRound = if (st.config.worldTourStopId == null && isMyPlayer) {
            if (c.seriesRound >= 4) 0 else c.seriesRound + 1
        } else c.seriesRound
        val wonFinal = st.config.worldTourStopId == null && isMyPlayer && c.seriesRound == 4 && playerWon
        val totalCoinGain = (if (playerWon) reward else (reward / 2)) + sponsorBonus + capBonus + tourBonus + if (wonFinal) 150 else 0
        val headline = if (st.config.worldTourStopId != null && playerWon) {
            "WORLD TOUR: ${c.playerName} leads India to win in ${st.config.seriesLabel}!"
        } else {
            buildMatchNewsHeadline(c, playerTopRuns, matchWktsTaken, playerWon, c.seriesStageLabel)
        }
        val preOffer = c.copy(
            matchesPlayed = c.matchesPlayed + 1,
            matchesWon = c.matchesWon + if (playerWon) 1 else 0,
            totalRuns = if (isMyPlayer) c.totalRuns + playerTopRuns else newRuns,
            totalWickets = newWkts,
            testRuns = c.testRuns + if (fmt == MatchFormat.TEST) playerTopRuns else 0,
            odiRuns = c.odiRuns + if (fmt == MatchFormat.ODI) playerTopRuns else 0,
            t20Runs = c.t20Runs + if (fmt == MatchFormat.T20) playerTopRuns else 0,
            testWickets = c.testWickets + if (fmt == MatchFormat.TEST) matchWktsTaken else 0,
            odiWickets = c.odiWickets + if (fmt == MatchFormat.ODI) matchWktsTaken else 0,
            t20Wickets = c.t20Wickets + if (fmt == MatchFormat.T20) matchWktsTaken else 0,
            highestScore = maxOf(c.highestScore, playerTopRuns),
            totalSixes = newSixes,
            totalFours = c.totalFours + matchFours,
            xpPoints = c.xpPoints + xpGain + if (wonFinal) 3 else 0,
            unlockedAchievements = newAch,
            coins = c.coins + totalCoinGain,
            totalEarningsCoins = c.totalEarningsCoins + totalCoinGain,
            longestSixMeters = maxOf(c.longestSixMeters, matchLongestSix),
            formScores = (c.formScores + playerTopRuns).takeLast(5),
            seasonNumber = if ((c.matchesPlayed + 1) % 4 == 0) c.seasonNumber + 1 else c.seasonNumber,
            age = if ((c.matchesPlayed + 1) % 4 == 0) (c.age + 1).coerceAtMost(42) else c.age,
            totalSalaryEarnedCr = c.totalSalaryEarnedCr + (if (c.contractSalaryCr > 0f) c.contractSalaryCr * 0.15f else 0f),
            seriesRound = nextRound,
            seriesWins = c.seriesWins + if (wonFinal) 1 else 0,
            newsFeed = (listOf(headline) + c.newsFeed).take(12),
            pendingInterview = c.pendingInterview || playerTopRuns >= 25 || matchWktsTaken >= 2 || wonFinal,
            worldTourCompletedIds = if (st.config.worldTourStopId != null && playerWon) {
                c.worldTourCompletedIds + st.config.worldTourStopId
            } else c.worldTourCompletedIds
        )
        val baseUpdated = preOffer.copy(captainOfferPending = checkCoachCaptaincyOffer(preOffer))
        val updatedCareer = promoteCareerIfEligible(baseUpdated)
        _career.value = updatedCareer

        val dateStr = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date())
        val pTeam = GameCatalog.teamById(st.config.playerTeamId)
        val oTeam = GameCatalog.teamById(st.config.opponentTeamId)
        val rec = MatchRecord(
            id = "m_${System.currentTimeMillis()}",
            dateLabel = dateStr,
            playerTeamCode = pTeam.code,
            opponentTeamCode = oTeam.code,
            playerScore = "${pInn.runs}/${pInn.wickets} (${pInn.oversText})",
            opponentScore = "${oInn.runs}/${oInn.wickets} (${oInn.oversText})",
            overs = st.config.overs,
            won = playerWon,
            tied = isTie,
            summaryEn = summaryEn,
            summaryHi = summaryHi
        )
        val updatedHistory = (listOf(rec) + _history.value).take(20)
        _history.value = updatedHistory

        viewModelScope.launch {
            storage.saveCareer(updatedCareer)
            storage.saveHistory(updatedHistory)
        }

        if (st.config.mode == MatchMode.TOURNAMENT && winnerId != null) {
            recordTournamentMatchResult(winnerId, "${pInn.runs}/${pInn.wickets} vs ${oInn.runs}/${oInn.wickets}")
        }

        stopSimLoop()
        audio.playCrowdRoar(big = true)
        audio.speak(summaryEn, summaryHi)
        _screenStack.update { it.dropLast(1) + AppScreen.MatchResult }
    }

    override fun onCleared() {
        super.onCleared()
        stopSimLoop()
        stopAuctionLoop()
        audio.release()
    }
}
