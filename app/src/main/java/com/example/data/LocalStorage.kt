package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.cricketDataStore: DataStore<Preferences> by preferencesDataStore(name = "real_cricket_prefs")

class LocalStorage(private val context: Context) {

    private val keySettings = stringPreferencesKey("settings_json")
    private val keyCareer = stringPreferencesKey("career_json")
    private val keyHistory = stringPreferencesKey("history_json")
    private val keyTournament = stringPreferencesKey("tournament_json")

    suspend fun loadSettings(): GameSettings {
        val raw = context.cricketDataStore.data.first()[keySettings] ?: return GameSettings()
        return runCatching {
            val o = JSONObject(raw)
            GameSettings(
                language = AppLanguage.entries.firstOrNull { it.code == o.optString("lang") } ?: AppLanguage.ENGLISH,
                difficulty = Difficulty.entries.getOrElse(o.optInt("diff", 1)) { Difficulty.MEDIUM },
                adaptiveAi = o.optBoolean("adaptive", true),
                graphics = GraphicsQuality.entries.getOrElse(o.optInt("gfx", 2)) { GraphicsQuality.HIGH },
                timeOfDay = TimeOfDay.entries.getOrElse(o.optInt("tod", 1)) { TimeOfDay.NIGHT },
                sfxEnabled = o.optBoolean("sfx", true),
                commentaryEnabled = o.optBoolean("comm", true),
                customBowlerSpeed = o.optDouble("cspeed", 1.0).toFloat().coerceIn(0.7f, 1.3f),
                customTimingWindow = o.optDouble("ctiming", 1.0).toFloat().coerceIn(0.7f, 1.4f),
                customAiAggression = o.optDouble("cai", 1.0).toFloat().coerceIn(0.6f, 1.4f)
            )
        }.getOrDefault(GameSettings())
    }

    suspend fun saveSettings(settings: GameSettings) {
        val o = JSONObject().apply {
            put("lang", settings.language.code)
            put("diff", settings.difficulty.ordinal)
            put("adaptive", settings.adaptiveAi)
            put("gfx", settings.graphics.ordinal)
            put("tod", settings.timeOfDay.ordinal)
            put("sfx", settings.sfxEnabled)
            put("comm", settings.commentaryEnabled)
            put("cspeed", settings.customBowlerSpeed.toDouble())
            put("ctiming", settings.customTimingWindow.toDouble())
            put("cai", settings.customAiAggression.toDouble())
        }
        context.cricketDataStore.edit { it[keySettings] = o.toString() }
    }

    suspend fun loadCareer(): CareerProfile {
        val raw = context.cricketDataStore.data.first()[keyCareer] ?: return CareerProfile()
        return runCatching {
            val o = JSONObject(raw)
            val achArr = o.optJSONArray("achievements") ?: JSONArray()
            val achSet = buildSet {
                for (i in 0 until achArr.length()) add(achArr.getString(i))
            }
            val formArr = o.optJSONArray("form") ?: JSONArray()
            val formList = buildList {
                for (i in 0 until formArr.length()) add(formArr.getInt(i))
            }
            val spArr = o.optJSONArray("sponsors") ?: JSONArray()
            val spSet = buildSet {
                for (i in 0 until spArr.length()) add(spArr.getString(i))
            }
            val gearArr = o.optJSONArray("gear") ?: JSONArray()
            val gearSet = buildSet {
                for (i in 0 until gearArr.length()) add(gearArr.getString(i))
            }
            CareerProfile(
                playerName = o.optString("name", "Rookie Star"),
                jerseyNumber = o.optInt("jersey", 18),
                role = PlayerRole.entries.getOrElse(o.optInt("role", 1)) { PlayerRole.ALL_ROUNDER },
                bowlerStyle = BowlerStyle.entries.getOrElse(o.optInt("bstyle", 0)) { BowlerStyle.FAST },
                skinToneIndex = o.optInt("skin", 1),
                teamId = o.optString("team", "DOM_MUM"),
                skillPower = o.optInt("power", 54),
                skillTiming = o.optInt("timing", 56),
                skillSpeed = o.optInt("speed", 54),
                skillAccuracy = o.optInt("accuracy", 54),
                xpPoints = o.optInt("xp", 2),
                matchesPlayed = o.optInt("mp", 0),
                matchesWon = o.optInt("mw", 0),
                totalRuns = o.optInt("runs", 0),
                totalWickets = o.optInt("wkts", 0),
                highestScore = o.optInt("hs", 0),
                totalSixes = o.optInt("sixes", 0),
                totalFours = o.optInt("fours", 0),
                tournamentsWon = o.optInt("cups", 0),
                unlockedAchievements = achSet,
                coins = o.optInt("coins", 100),
                longestSixMeters = o.optInt("lsix", 0),
                seasonNumber = o.optInt("season", 1),
                pressAnsweredCount = o.optInt("press", 0),
                formScores = formList,
                currentTier = CareerTier.entries.getOrElse(o.optInt("tier", 0)) { CareerTier.CLUB_CRICKET },
                activeTier = CareerTier.entries.getOrElse(o.optInt("atier", 0)) { CareerTier.CLUB_CRICKET },
                age = o.optInt("age", 13),
                contractSalaryCr = o.optDouble("csal", 0.02).toFloat(),
                totalSalaryEarnedCr = o.optDouble("tsal", 0.0).toFloat(),
                contractTeamId = o.optString("cteam").takeIf { it.isNotEmpty() },
                isRetired = o.optBoolean("retired", false),
                isMyPlayerOnly = true,
                battingHand = o.optString("bhand", "RIGHT"),
                activeContractTitle = o.optString("ctitle", "Club Kit Stipend"),
                signedSponsorIds = spSet,
                ownedGearIds = gearSet,
                totalEarningsCoins = o.optInt("tearn", 0),
                homeState = o.optString("hstate", "Mumbai"),
                leadershipRole = LeadershipRole.entries.getOrElse(o.optInt("lead", 0)) { LeadershipRole.PLAYER },
                selectedFormat = MatchFormat.entries.getOrElse(o.optInt("fmt", 0)) { MatchFormat.T20 },
                seriesRound = o.optInt("sround", 0),
                seriesWins = o.optInt("swins", 0),
                testRuns = o.optInt("truns", 0),
                odiRuns = o.optInt("oruns", 0),
                t20Runs = o.optInt("t20r", 0),
                testWickets = o.optInt("twkts", 0),
                odiWickets = o.optInt("owkts", 0),
                t20Wickets = o.optInt("t20w", 0),
                newsFeed = buildList {
                    val na = o.optJSONArray("news") ?: JSONArray()
                    for (i in 0 until na.length()) add(na.optString(i))
                },
                worldTourCompletedIds = buildSet {
                    val wa = o.optJSONArray("wtour") ?: JSONArray()
                    for (i in 0 until wa.length()) add(wa.optString(i))
                }
            )
        }.getOrDefault(CareerProfile())
    }

    suspend fun saveCareer(c: CareerProfile) {
        val achArr = JSONArray()
        c.unlockedAchievements.forEach { achArr.put(it) }
        val formArr = JSONArray()
        c.formScores.takeLast(5).forEach { formArr.put(it) }
        val spArr = JSONArray()
        c.signedSponsorIds.forEach { spArr.put(it) }
        val gearArr = JSONArray()
        c.ownedGearIds.forEach { gearArr.put(it) }
        val newsArr = JSONArray()
        c.newsFeed.take(10).forEach { newsArr.put(it) }
        val wtArr = JSONArray()
        c.worldTourCompletedIds.forEach { wtArr.put(it) }
        val o = JSONObject().apply {
            put("name", c.playerName)
            put("jersey", c.jerseyNumber)
            put("role", c.role.ordinal)
            put("bstyle", c.bowlerStyle.ordinal)
            put("skin", c.skinToneIndex)
            put("team", c.teamId)
            put("power", c.skillPower)
            put("timing", c.skillTiming)
            put("speed", c.skillSpeed)
            put("accuracy", c.skillAccuracy)
            put("xp", c.xpPoints)
            put("mp", c.matchesPlayed)
            put("mw", c.matchesWon)
            put("runs", c.totalRuns)
            put("wkts", c.totalWickets)
            put("hs", c.highestScore)
            put("sixes", c.totalSixes)
            put("fours", c.totalFours)
            put("cups", c.tournamentsWon)
            put("achievements", achArr)
            put("coins", c.coins)
            put("lsix", c.longestSixMeters)
            put("season", c.seasonNumber)
            put("press", c.pressAnsweredCount)
            put("form", formArr)
            put("tier", c.currentTier.ordinal)
            put("atier", c.activeTier.ordinal)
            put("age", c.age)
            put("csal", c.contractSalaryCr.toDouble())
            put("tsal", c.totalSalaryEarnedCr.toDouble())
            put("cteam", c.contractTeamId ?: "")
            put("retired", c.isRetired)
            put("myplayer", c.isMyPlayerOnly)
            put("bhand", c.battingHand)
            put("ctitle", c.activeContractTitle)
            put("sponsors", spArr)
            put("gear", gearArr)
            put("tearn", c.totalEarningsCoins)
            put("hstate", c.homeState)
            put("lead", c.leadershipRole.ordinal)
            put("fmt", c.selectedFormat.ordinal)
            put("sround", c.seriesRound)
            put("swins", c.seriesWins)
            put("truns", c.testRuns)
            put("oruns", c.odiRuns)
            put("t20r", c.t20Runs)
            put("twkts", c.testWickets)
            put("owkts", c.odiWickets)
            put("t20w", c.t20Wickets)
            put("news", newsArr)
            put("wtour", wtArr)
        }
        context.cricketDataStore.edit { it[keyCareer] = o.toString() }
    }

    suspend fun loadHistory(): List<MatchRecord> {
        val raw = context.cricketDataStore.data.first()[keyHistory] ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        MatchRecord(
                            id = o.optString("id"),
                            dateLabel = o.optString("date"),
                            playerTeamCode = o.optString("pCode"),
                            opponentTeamCode = o.optString("oCode"),
                            playerScore = o.optString("pScore"),
                            opponentScore = o.optString("oScore"),
                            overs = o.optInt("overs", 5),
                            won = o.optBoolean("won", false),
                            tied = o.optBoolean("tied", false),
                            summaryEn = o.optString("sumEn"),
                            summaryHi = o.optString("sumHi")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    suspend fun saveHistory(history: List<MatchRecord>) {
        val arr = JSONArray()
        history.take(20).forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("date", r.dateLabel)
                    put("pCode", r.playerTeamCode)
                    put("oCode", r.opponentTeamCode)
                    put("pScore", r.playerScore)
                    put("oScore", r.opponentScore)
                    put("overs", r.overs)
                    put("won", r.won)
                    put("tied", r.tied)
                    put("sumEn", r.summaryEn)
                    put("sumHi", r.summaryHi)
                }
            )
        }
        context.cricketDataStore.edit { it[keyHistory] = arr.toString() }
    }

    suspend fun loadTournament(): TournamentState {
        val raw = context.cricketDataStore.data.first()[keyTournament] ?: return TournamentState()
        return runCatching {
            val o = JSONObject(raw)
            val arr = o.optJSONArray("fixtures") ?: JSONArray()
            val fixtures = buildList {
                for (i in 0 until arr.length()) {
                    val f = arr.getJSONObject(i)
                    add(
                        TournamentFixture(
                            round = f.optInt("r"),
                            slot = f.optInt("s"),
                            teamAId = f.optString("a"),
                            teamBId = f.optString("b"),
                            winnerId = f.optString("w").takeIf { it.isNotEmpty() },
                            scoreLine = f.optString("line")
                        )
                    )
                }
            }
            TournamentState(
                active = o.optBoolean("active", false),
                playerTeamId = o.optString("pt", "IND_BLUE"),
                oversPerMatch = o.optInt("ov", 5),
                currentRound = o.optInt("cr", 0),
                fixtures = fixtures,
                championId = o.optString("ch").takeIf { it.isNotEmpty() }
            )
        }.getOrDefault(TournamentState())
    }

    suspend fun saveTournament(t: TournamentState) {
        val arr = JSONArray()
        t.fixtures.forEach { f ->
            arr.put(
                JSONObject().apply {
                    put("r", f.round)
                    put("s", f.slot)
                    put("a", f.teamAId)
                    put("b", f.teamBId)
                    put("w", f.winnerId ?: "")
                    put("line", f.scoreLine)
                }
            )
        }
        val o = JSONObject().apply {
            put("active", t.active)
            put("pt", t.playerTeamId)
            put("ov", t.oversPerMatch)
            put("cr", t.currentRound)
            put("fixtures", arr)
            put("ch", t.championId ?: "")
        }
        context.cricketDataStore.edit { it[keyTournament] = o.toString() }
    }
}
