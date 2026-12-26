package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.data.AppLanguage
import com.example.data.AppScreen
import com.example.data.MatchMode
import com.example.data.stringsFor
import com.example.engine.MatchViewModel
import com.example.ui.game.MatchScreen
import com.example.ui.screens.*
import com.example.ui.theme.RealCricketTheme
import com.example.ui.theme.TurfDeep

class MainActivity : ComponentActivity() {
    private val viewModel: MatchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureImmersiveBars()
        setContent {
            RealCricketTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = TurfDeep) {
                    RealCricketApp(viewModel)
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) configureImmersiveBars()
    }

    private fun configureImmersiveBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
    }
}

@Composable
fun RealCricketApp(viewModel: MatchViewModel) {
    val stack by viewModel.screenStack.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val career by viewModel.career.collectAsState()
    val history by viewModel.history.collectAsState()
    val tournament by viewModel.tournament.collectAsState()
    val config by viewModel.matchConfig.collectAsState()
    val matchState by viewModel.matchState.collectAsState()
    val selectedDirTeam by viewModel.selectedDirectoryTeamId.collectAsState()
    val auction by viewModel.auction.collectAsState()

    val current = stack.last()
    val strings = stringsFor(settings.language)
    val isHindi = settings.language == AppLanguage.HINDI

    BackHandler(enabled = stack.size > 1) {
        if (current == AppScreen.MatchPlay && !matchState.isPaused) {
            viewModel.togglePause()
        } else {
            viewModel.popBack()
        }
    }

    Crossfade(targetState = current, label = "screen_crossfade") { screen ->
        when (screen) {
            AppScreen.MainMenu -> MainMenuScreen(
                strings = strings,
                settings = settings,
                career = career,
                onQuickMatch = { viewModel.navigateTo(AppScreen.MatchSetup(false)) },
                onTournament = { viewModel.navigateTo(AppScreen.Tournament) },
                onCareer = { viewModel.navigateTo(AppScreen.Career) },
                onCreateCareer = { viewModel.navigateTo(AppScreen.CreateCareer) },
                onPractice = { viewModel.navigateTo(AppScreen.Practice) },
                onTeams = { viewModel.navigateTo(AppScreen.TeamDirectory) },
                onProfile = { viewModel.navigateTo(AppScreen.Profile) },
                onSettings = { viewModel.navigateTo(AppScreen.Settings) },
                onToggleLanguage = {
                    viewModel.updateSettings {
                        it.copy(language = if (it.language == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH)
                    }
                }
            )

            is AppScreen.MatchSetup -> MatchSetupScreen(
                config = config,
                strings = strings,
                isHindi = isHindi,
                onConfigChange = { viewModel.updateMatchConfig(it) },
                onStartMatch = { viewModel.startMatch(config.copy(mode = MatchMode.QUICK_MATCH)) },
                onBack = { viewModel.popBack() }
            )

            AppScreen.TeamDirectory -> TeamDirectoryScreen(
                selectedTeamId = selectedDirTeam,
                strings = strings,
                isHindi = isHindi,
                onSelectTeam = { viewModel.selectDirectoryTeam(it) },
                onBack = { viewModel.popBack() }
            )

            AppScreen.Tournament -> TournamentScreen(
                tournament = tournament,
                strings = strings,
                isHindi = isHindi,
                defaultTeamId = config.playerTeamId,
                onCreateTournament = { teamId, overs -> viewModel.createTournament(teamId, overs) },
                onPlayNext = { viewModel.playNextTournamentMatch() },
                onBack = { viewModel.popBack() }
            )

            AppScreen.Career -> CareerScreen(
                career = career,
                strings = strings,
                isHindi = isHindi,
                matchConfig = config,
                onUpdateCareer = { viewModel.updateCareerProfile(it) },
                onUpgradeSkill = { viewModel.upgradeSkill(it) },
                onPlayFixture = { viewModel.playCareerFixture() },
                onSimFixture = { viewModel.simulateCareerMatch() },
                onAnswerPress = { bold -> viewModel.answerPressQuestion(bold) },
                onSelectTier = { tier -> viewModel.selectCareerTier(tier) },
                onSelectCareerTeam = { teamId -> viewModel.selectCareerTeam(teamId) },
                onResetCareerToZero = { viewModel.resetCareerToZero() },
                onOpenCreateCareer = { viewModel.navigateTo(AppScreen.CreateCareer) },
                onToggleMyPlayerOnly = { viewModel.toggleMyPlayerOnly() },
                onSignSponsor = { id -> viewModel.signSponsor(id) },
                onBuyGear = { id -> viewModel.buyGear(id) },
                onOpenAuction = { viewModel.openAuction() },
                onFanCheer = { viewModel.playFanCheer() },
                onRetire = { viewModel.retirePlayer() },
                onSelectFormat = { fmt -> viewModel.selectCareerFormat(fmt) },
                onRespondCaptainOffer = { accept -> viewModel.respondToCaptainOffer(accept) },
                onDismissInterview = { viewModel.dismissPendingInterview() },
                onStartWorldTour = { stop -> viewModel.startWorldTourMatch(stop) },
                onOpenPractice = { viewModel.navigateTo(AppScreen.Practice) },
                onOpenTournament = { viewModel.navigateTo(AppScreen.Tournament) },
                onOpenTeams = { viewModel.navigateTo(AppScreen.TeamDirectory) },
                onOpenRecords = { viewModel.navigateTo(AppScreen.Profile) },
                onBack = { viewModel.popBack() }
            )

            AppScreen.CreateCareer -> CreateCareerScreen(
                isHindi = isHindi,
                onCreateCareer = { name, jersey, hand, role, style, skin, teamId, myOnly, homeState ->
                    viewModel.createOwnCareer(name, jersey, hand, role, style, skin, teamId, myOnly, homeState)
                },
                onBack = { viewModel.popBack() }
            )

            AppScreen.Auction -> AuctionScreen(
                auction = auction,
                career = career,
                isHindi = isHindi,
                bidIncrementFor = { viewModel.bidIncrementFor(it) },
                onSwitchMode = { viewModel.switchAuctionMode(it) },
                onSelectTeam = { viewModel.selectAuctionTeam(it) },
                onPlaceBid = { viewModel.placeUserBid() },
                onPass = { viewModel.passCurrentLot() },
                onNextLot = { viewModel.nextAuctionLot() },
                onPlayWithSquad = { viewModel.playWithAuctionSquad() },
                onAcceptPlayerContract = { viewModel.acceptPlayerContractAndPlay() },
                onFanCheer = { viewModel.playFanCheer() },
                onRestartAuction = { viewModel.selectAuctionTeam(auction.userTeamId) },
                onBack = { viewModel.popBack() }
            )

            AppScreen.Practice -> PracticeScreen(
                strings = strings,
                onLaunchPractice = { mode ->
                    viewModel.startMatch(config.copy(mode = mode, timeOfDay = settings.timeOfDay, difficulty = settings.difficulty))
                },
                onBack = { viewModel.popBack() }
            )

            AppScreen.Profile -> ProfileScreen(
                career = career,
                history = history,
                strings = strings,
                isHindi = isHindi,
                onBack = { viewModel.popBack() }
            )

            AppScreen.Settings -> SettingsScreen(
                settings = settings,
                strings = strings,
                onUpdateSettings = { viewModel.updateSettings(it) },
                onBack = { viewModel.popBack() }
            )

            AppScreen.MatchPlay -> MatchScreen(
                viewModel = viewModel,
                strings = strings,
                settings = settings
            )

            AppScreen.MatchResult -> MatchResultScreen(
                matchState = matchState,
                strings = strings,
                isHindi = isHindi,
                onRematch = { viewModel.startMatch(matchState.config) },
                onTournamentNext = if (matchState.config.mode == MatchMode.TOURNAMENT && tournament.active && tournament.championId == null) {
                    { viewModel.navigateTo(AppScreen.Tournament) }
                } else null,
                onNextCareerMatch = if (matchState.config.mode == MatchMode.MY_PLAYER_CAREER) {
                    { viewModel.playCareerFixture() }
                } else null,
                nextMatchLabel = "NEXT • ${career.seriesStageLabel} ►",
                onMainMenu = { viewModel.goHome() }
            )
        }
    }
}
