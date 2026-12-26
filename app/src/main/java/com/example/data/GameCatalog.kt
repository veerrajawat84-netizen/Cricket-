package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R

object GameCatalog {

    val skinTones = listOf(
        Color(0xFFF1C27D),
        Color(0xFFC68642),
        Color(0xFF8D5524),
        Color(0xFFE0AC69),
        Color(0xFF5C3818)
    )

    val stadiums = listOf(
        Stadium(
            id = "emerald_oval",
            nameEn = "Emerald Oval",
            nameHi = "एमरल्ड ओवल",
            cityEn = "Northpark",
            cityHi = "नॉर्थपार्क",
            bounceMultiplier = 1.0f,
            spinMultiplier = 0.95f,
            boundaryRadius = 64f,
            pitchTint = Color(0xFFD7BE8B),
            standAccent = Color(0xFF2ECC71),
            drawableRes = R.drawable.img_stadium_day
        ),
        Stadium(
            id = "twilight_arena",
            nameEn = "Crown Floodlight Arena",
            nameHi = "क्राउन फ्लडलाइट एरिना",
            cityEn = "Metro Bay",
            cityHi = "मेट्रो बे",
            bounceMultiplier = 1.08f,
            spinMultiplier = 1.05f,
            boundaryRadius = 62f,
            pitchTint = Color(0xFFCDB37C),
            standAccent = Color(0xFFF5B727),
            drawableRes = R.drawable.img_stadium_hero
        ),
        Stadium(
            id = "harbor_colosseum",
            nameEn = "Harbor Colosseum",
            nameHi = "हार्बर कोलोसियम",
            cityEn = "Coral Coast",
            cityHi = "कोरल कोस्ट",
            bounceMultiplier = 0.94f,
            spinMultiplier = 1.18f,
            boundaryRadius = 66f,
            pitchTint = Color(0xFFC9A673),
            standAccent = Color(0xFFFF7043),
            drawableRes = R.drawable.img_stadium_sunset
        )
    )

    val teams: List<Team> = listOf(
        buildTeam(
            id = "IND_BLUE", code = "IND", nameEn = "Royal Blues", nameHi = "रॉयल ब्लूज़",
            primary = Color(0xFF1967D2), secondary = Color(0xFF0D47A1), accent = Color(0xFFFFB300),
            rating = 91, emblem = 0,
            names = listOf("V. Rathore", "R. Kulkarni", "S. Deshmukh", "K. Nair", "H. Pandya-Rao", "A. Joshi", "M. Jadeja-Dev", "J. Verma", "B. Thakur", "K. Yadav-Sen", "D. Chahar")
        ),
        buildTeam(
            id = "AUS_GOLD", code = "AUS", nameEn = "Golden Kangaroos", nameHi = "गोल्डन कंगारू",
            primary = Color(0xFFF4B400), secondary = Color(0xFF1B5E20), accent = Color(0xFF0D3B14),
            rating = 90, emblem = 1,
            names = listOf("T. Mercer", "D. Halvorsen", "M. Labusch", "S. Hawthorne", "G. Maxwell-Cole", "C. Barrett", "A. Carey-Holt", "P. Cummins-Ray", "M. Starc-Bell", "J. Hazlewood-T", "N. Lyons")
        ),
        buildTeam(
            id = "ENG_CRIM", code = "ENG", nameEn = "Crown Strikers", nameHi = "क्राउन स्ट्राइकर्स",
            primary = Color(0xFFC62828), secondary = Color(0xFF1A237E), accent = Color(0xFFECEFF1),
            rating = 88, emblem = 2,
            names = listOf("J. Ashford", "P. Saltwell", "H. Brookfield", "B. Stokesley", "L. Livingstone-K", "J. Buttler-M", "M. Ali-Ward", "C. Woakes-D", "J. Archer-H", "A. Rashid-P", "M. Wood-B")
        ),
        buildTeam(
            id = "PAK_EMER", code = "PAK", nameEn = "Crescent Greens", nameHi = "क्रीसेंट ग्रीन्स",
            primary = Color(0xFF0F7A3E), secondary = Color(0xFF084B25), accent = Color(0xFFDCE775),
            rating = 87, emblem = 3,
            names = listOf("B. Tariq", "M. Rizwan-Ali", "F. Zaman-K", "S. Masood", "I. Ahmed-N", "S. Khan-Mir", "M. Nawaz-R", "S. Afridi-B", "H. Rauf-S", "N. Shah-Q", "Z. Khan")
        ),
        buildTeam(
            id = "NZ_BLK", code = "NZL", nameEn = "Silver Kiwis", nameHi = "सिल्वर कीवीज़",
            primary = Color(0xFF263238), secondary = Color(0xFF102027), accent = Color(0xFFB0BEC5),
            rating = 86, emblem = 4,
            names = listOf("K. Williamson-J", "D. Conway-B", "R. Ravindra-K", "D. Mitchell-R", "G. Phillips-T", "M. Chapman-H", "M. Santner-L", "T. Southee-N", "T. Boult-C", "L. Ferguson-S", "I. Sodhi-M")
        ),
        buildTeam(
            id = "SA_JADE", code = "RSA", nameEn = "Proteas United", nameHi = "प्रोटियाज़ यूनाइटेड",
            primary = Color(0xFF00796B), secondary = Color(0xFF004D40), accent = Color(0xFFFDD835),
            rating = 87, emblem = 5,
            names = listOf("Q. de Vries", "A. Markram-S", "R. van der D", "H. Klaasen-P", "D. Miller-W", "T. Stubbs-K", "M. Jansen-B", "K. Rabada-N", "A. Nortje-L", "T. Shamsi-M", "L. Ngidi-R")
        ),
        buildTeam(
            id = "WI_MAR", code = "WIN", nameEn = "Island Hurricanes", nameHi = "आइलैंड हरिकेन्स",
            primary = Color(0xFF7B1FA2), secondary = Color(0xFF4A148C), accent = Color(0xFFFFCA28),
            rating = 84, emblem = 6,
            names = listOf("S. Hope-D", "B. King-J", "N. Pooran-L", "R. Powell-C", "S. Hetmyer-M", "A. Russell-G", "J. Holder-K", "A. Joseph-R", "A. Hosein-T", "O. McCoy-S", "G. Motie-B")
        ),
        buildTeam(
            id = "SL_NAVY", code = "SRL", nameEn = "Lanka Lions", nameHi = "लंका लायंस",
            primary = Color(0xFF1A237E), secondary = Color(0xFF0D47A1), accent = Color(0xFFFFD600),
            rating = 83, emblem = 7,
            names = listOf("P. Nissanka-K", "K. Mendis-S", "C. Asalanka-R", "D. de Silva-N", "K. Perera-T", "D. Shanaka-H", "W. Hasaranga-B", "M. Theekshana-P", "M. Pathirana-L", "D. Chameera-M", "A. Fernando-G")
        )
    )

    val domesticTeams: List<Team> = listOf(
        buildTeam(
            id = "DOM_MUM", code = "MUM", nameEn = "Mumbai Lions", nameHi = "मुंबई लायंस",
            primary = Color(0xFF1E4F9C), secondary = Color(0xFF0E2A59), accent = Color(0xFFF5B727),
            rating = 76, emblem = 0,
            names = listOf("A. Rahane-R", "P. Shaw-D", "S. Iyer-M", "Y. Jaiswal-K", "S. Dube-N", "T. Kotian-S", "S. Thakur-B", "M. Awasthi", "T. Deshpande-K", "R. Dias", "H. Kulkarni")
        ),
        buildTeam(
            id = "DOM_DEL", code = "DEL", nameEn = "Delhi Mavericks", nameHi = "दिल्ली मेवरिक्स",
            primary = Color(0xFF283593), secondary = Color(0xFF1A237E), accent = Color(0xFFFF5252),
            rating = 73, emblem = 1,
            names = listOf("Y. Dhull-S", "A. Rawat-K", "H. Tyagi-M", "N. Rana-P", "L. Yadav-D", "H. Badoni", "S. Sharma-R", "I. Sharma-K", "H. Rana-V", "N. Saini-T", "K. Tiwari")
        ),
        buildTeam(
            id = "DOM_KAR", code = "KAR", nameEn = "Karnataka Sharks", nameHi = "कर्नाटक शार्क्स",
            primary = Color(0xFF8E24AA), secondary = Color(0xFF4A148C), accent = Color(0xFFFFD54F),
            rating = 75, emblem = 2,
            names = listOf("M. Agarwal-P", "D. Padikkal-R", "M. Pandey-K", "K. Nair-S", "A. Manohar-T", "S. Sharath", "V. Kaverappa", "P. Krishna-M", "K. Gowtham-H", "S. Gopal-N", "V. Vyshak")
        ),
        buildTeam(
            id = "DOM_TN", code = "TAM", nameEn = "Tamil Warriors", nameHi = "तमिल वॉरियर्स",
            primary = Color(0xFF00695C), secondary = Color(0xFF004D40), accent = Color(0xFFFFCA28),
            rating = 74, emblem = 3,
            names = listOf("N. Jagadeesan", "S. Sudharsan-K", "B. Indrajith-M", "V. Shankar-P", "S. Khan-T", "M. Ashwin-R", "R. Sai Kishore", "T. Natarajan-S", "S. Warrier", "M. Siddharth", "G. Periyasamy")
        ),
        buildTeam(
            id = "DOM_GUJ", code = "GUJ", nameEn = "Gujarat Lions", nameHi = "गुजरात लायंस",
            primary = Color(0xFFEF6C00), secondary = Color(0xFFBF360C), accent = Color(0xFFFFD54F),
            rating = 74, emblem = 4,
            names = listOf("P. Panchal-R", "U. Patel-K", "M. Hingrajia", "A. Desai-S", "H. Desai", "A. Patel-M", "C. Gaja", "S. Desai-T", "A. Nagwaswalla", "S. Vyas", "R. Bishnoi")
        ),
        buildTeam(
            id = "DOM_UP", code = "UPR", nameEn = "UP Nawabs", nameHi = "यूपी नवाब्स",
            primary = Color(0xFF0277BD), secondary = Color(0xFF01579B), accent = Color(0xFFFFEB3B),
            rating = 73, emblem = 5,
            names = listOf("A. Juyal-S", "S. Sharma-P", "R. Singh-M", "P. Garg-K", "D. Jurel-R", "S. Rizvi", "K. Sharma-N", "B. Kumar-D", "Y. Dayal-V", "A. Rajpoot", "S. Mavi-T")
        ),
        buildTeam(
            id = "DOM_BEN", code = "BEN", nameEn = "Bengal Tigers", nameHi = "बंगाल टाइगर्स",
            primary = Color(0xFFC62828), secondary = Color(0xFF4E342E), accent = Color(0xFFFFD600),
            rating = 74, emblem = 6,
            names = listOf("A. Easwaran-K", "S. Gharami", "A. Majumdar", "M. Tiwary-R", "A. Porel", "S. Ahmed-N", "A. Gharami", "M. Shami-B", "A. Deep-S", "M. Kumar-P", "I. Porel")
        ),
        buildTeam(
            id = "DOM_PUN", code = "PUN", nameEn = "Punjab Kings XI", nameHi = "पंजाब किंग्स XI",
            primary = Color(0xFFD32F2F), secondary = Color(0xFF880E4F), accent = Color(0xFFFFCA28),
            rating = 75, emblem = 7,
            names = listOf("P. Singh-R", "A. Sharma-K", "M. Singh-P", "N. Wadhera", "R. Dhawan-N", "S. Brar", "M. Markande", "A. Singh-B", "H. Brar-S", "S. Kaul", "B. Dhanda")
        )
    )

    val indianStates: List<String> = listOf(
        "Mumbai", "Delhi", "Karnataka", "Tamil Nadu", "Gujarat",
        "Uttar Pradesh", "Bengal", "Punjab", "Maharashtra",
        "Rajasthan", "Madhya Pradesh", "Hyderabad", "Bihar", "Haryana"
    )

    val worldTourStops: List<WorldTourStop> = listOf(
        WorldTourStop("wt_aus_test", "AUS_GOLD", "Australia", "ऑस्ट्रेलिया", "Melbourne Cricket Ground", MatchFormat.TEST, 260, 0f),
        WorldTourStop("wt_eng_test", "ENG_CRIM", "England", "इंग्लैंड", "London Pavilion", MatchFormat.TEST, 280, 0f),
        WorldTourStop("wt_sa_odi", "SA_JADE", "South Africa", "दक्षिण अफ्रीका", "Cape Town Oval", MatchFormat.ODI, 240, 0f),
        WorldTourStop("wt_nz_t20", "NZ_BLK", "New Zealand", "न्यूज़ीलैंड", "Auckland Harbor", MatchFormat.T20, 220, 0f),
        WorldTourStop("wt_wi_t20", "WI_MAR", "West Indies", "वेस्ट इंडीज", "Barbados Bay", MatchFormat.T20, 220, 0f)
    )

    val premierT20Teams: List<Team> = listOf(
        buildTeam(
            id = "T20_MUM", code = "MTI", nameEn = "Mumbai Titans", nameHi = "मुंबई टाइटंस",
            primary = Color(0xFF0D47A1), secondary = Color(0xFF002171), accent = Color(0xFFFFB300),
            rating = 88, emblem = 0,
            names = listOf("R. Sharma-M", "I. Kishan-P", "S. Yadav-K", "T. Varma-R", "H. Pandya-N", "T. David-S", "M. Nabi-H", "J. Bumrah-K", "G. Coetzee-D", "P. Chawla-B", "A. Madhwal")
        ),
        buildTeam(
            id = "T20_CSK", code = "CMK", nameEn = "Chennai Monarchs", nameHi = "चेन्नई मोनार्क्स",
            primary = Color(0xFFFBC02D), secondary = Color(0xFF1565C0), accent = Color(0xFF0D47A1),
            rating = 89, emblem = 1,
            names = listOf("R. Gaikwad-S", "D. Conway-M", "R. Ravindra-P", "S. Dube-K", "M. Dhoni-R", "R. Jadeja-N", "D. Mitchell-T", "D. Chahar-H", "M. Pathirana-B", "M. Theekshana", "T. Deshpande")
        ),
        buildTeam(
            id = "T20_BLR", code = "BLB", nameEn = "Bengaluru Blazers", nameHi = "बेंगलुरु ब्लेज़र्स",
            primary = Color(0xFFB71C1C), secondary = Color(0xFF212121), accent = Color(0xFFFFD600),
            rating = 87, emblem = 2,
            names = listOf("V. Kohli-S", "F. du Plessis-R", "R. Patidar-K", "G. Maxwell-M", "C. Green-T", "D. Karthik-N", "M. Lomror-P", "M. Siraj-B", "Y. Dayal-H", "K. Sharma-D", "L. Ferguson-L")
        ),
        buildTeam(
            id = "T20_KKR", code = "KKN", nameEn = "Kolkata Knights", nameHi = "कोलकाता नाइट्स",
            primary = Color(0xFF4A148C), secondary = Color(0xFF260E4D), accent = Color(0xFFFFCA28),
            rating = 88, emblem = 3,
            names = listOf("S. Narine-P", "P. Salt-D", "S. Iyer-R", "V. Iyer-M", "R. Singh-K", "A. Russell-H", "R. Singh-N", "M. Starc-B", "H. Rana-T", "V. Chakravarthy", "V. Arora")
        ),
        buildTeam(
            id = "T20_SRH", code = "HSB", nameEn = "Hyderabad Sunburst", nameHi = "हैदराबाद सनबर्स्ट",
            primary = Color(0xFFE65100), secondary = Color(0xFF212121), accent = Color(0xFFFFD54F),
            rating = 86, emblem = 4,
            names = listOf("T. Head-M", "A. Sharma-K", "N. Reddy-P", "H. Klaasen-R", "A. Samad-T", "S. Ahmed-N", "P. Cummins-H", "B. Kumar-D", "T. Natarajan-M", "M. Markande", "J. Unadkat")
        ),
        buildTeam(
            id = "T20_RR", code = "JRC", nameEn = "Jaipur Royals", nameHi = "जयपुर रॉयल्स",
            primary = Color(0xFFD81B60), secondary = Color(0xFF1A237E), accent = Color(0xFFF8BBD0),
            rating = 86, emblem = 5,
            names = listOf("Y. Jaiswal-M", "J. Buttler-K", "S. Samson-R", "R. Parag-P", "S. Hetmyer-D", "D. Jurel-N", "R. Ashwin-T", "T. Boult-H", "Y. Chahal-B", "S. Sharma-M", "A. Khan")
        ),
        buildTeam(
            id = "T20_DC", code = "DDY", nameEn = "Delhi Dynamos", nameHi = "दिल्ली डायनामोज़",
            primary = Color(0xFF1565C0), secondary = Color(0xFFC62828), accent = Color(0xFF90CAF9),
            rating = 84, emblem = 6,
            names = listOf("D. Warner-K", "P. Shaw-R", "R. Pant-M", "T. Stubbs-P", "A. Patel-T", "A. Porel-N", "J. Fraser-D", "K. Yadav-H", "M. Kumar-B", "K. Ahmed-S", "I. Sharma")
        ),
        buildTeam(
            id = "T20_PBK", code = "PBL", nameEn = "Punjab Lions", nameHi = "पंजाब लायंस",
            primary = Color(0xFFC62828), secondary = Color(0xFF7F0000), accent = Color(0xFFE0E0E0),
            rating = 83, emblem = 7,
            names = listOf("S. Dhawan-K", "P. Singh-M", "J. Bairstow-R", "S. Singh-P", "L. Livingstone-D", "S. Curran-H", "J. Sharma-T", "A. Singh-B", "K. Rabada-N", "H. Brar-S", "R. Chahar")
        ),
        buildTeam(
            id = "T20_GT", code = "GFL", nameEn = "Gujarat Falcons", nameHi = "गुजरात फाल्कन्स",
            primary = Color(0xFF1B2B4B), secondary = Color(0xFF0E1729), accent = Color(0xFFD4AF37),
            rating = 85, emblem = 0,
            names = listOf("S. Gill-R", "W. Saha-M", "S. Sudharsan-K", "D. Miller-P", "R. Tewatia-T", "S. Khan-N", "R. Khan-H", "M. Shami-B", "U. Yadav-D", "M. Sharma-S", "N. Ahmad")
        ),
        buildTeam(
            id = "T20_LSG", code = "LKG", nameEn = "Lucknow Giants", nameHi = "लखनऊ जायंट्स",
            primary = Color(0xFF00838F), secondary = Color(0xFF004D5A), accent = Color(0xFFFF7043),
            rating = 84, emblem = 1,
            names = listOf("K. Rahul-M", "Q. de Kock-P", "N. Pooran-R", "M. Stoinis-K", "A. Badoni-T", "K. Pandya-N", "D. Hooda-D", "R. Bishnoi-H", "M. Yadav-B", "M. Khan-S", "N. ul-Haq")
        )
    )

    val achievements = listOf(
        Achievement("first_win", "First Victory", "पहली जीत", "Win your first match", "अपना पहला मैच जीतें", 2),
        Achievement("big_hitter", "Six Machine", "छक्का मशीन", "Hit 5 career sixes", "करियर में 5 छक्के लगाएं", 3),
        Achievement("half_century", "Half Century", "अर्धशतक", "Score 50+ total runs", "कुल 50+ रन बनाएं", 3),
        Achievement("wicket_taker", "Strike Bowler", "विकेट टेकर", "Take 5 career wickets", "करियर में 5 विकेट लें", 3),
        Achievement("champion", "Cup Champion", "कप चैंपियन", "Win a Knockout Tournament", "नॉकआउट टूर्नामेंट जीतें", 6)
    )

    val sponsorCatalog: List<SponsorDeal> = listOf(
        SponsorDeal("sp_bat", "WillowCraft Bats", "Bat Sticker", "बैट स्टिकर", 0, 0, 120, 20, 0.15f),
        SponsorDeal("sp_shoe", "ApexStride Spikes", "Footwear", "स्पोर्ट्स शूज़", 1, 20, 180, 30, 0.35f),
        SponsorDeal("sp_drink", "VoltHydrate", "Energy Drink", "एनर्जी ड्रिंक", 3, 95, 280, 45, 0.75f),
        SponsorDeal("sp_apparel", "MetroWear Kits", "Apparel Brand", "जर्सी ब्रांड", 5, 210, 420, 65, 1.80f),
        SponsorDeal("sp_watch", "ChronoX Pro", "Luxury Watch", "घड़ी ब्रांड", 7, 370, 650, 95, 4.50f),
        SponsorDeal("sp_global", "StarPeak Global", "Global Icon", "ग्लोबल ब्रांड", 9, 600, 1100, 150, 10.00f)
    )

    val gearCatalog: List<GearItem> = listOf(
        GearItem("gear_bat1", "Kashmir Willow", "कश्मीर विलो बैट", "BAT", 120, powerBoost = 3, timingBoost = 2),
        GearItem("gear_bat2", "Pro English Willow", "प्रो इंग्लिश विलो", "BAT", 280, powerBoost = 6, timingBoost = 5),
        GearItem("gear_helmet", "Titanium Grille Helmet", "टाइटेनियम हेलमेट", "SAFETY", 160, timingBoost = 4, accuracyBoost = 2),
        GearItem("gear_spikes", "AeroGrip Spikes", "एयरोग्रिप स्पाइक्स", "SHOES", 190, speedBoost = 6, accuracyBoost = 2),
        GearItem("gear_power", "Strength Coach", "फिटनेस कोच", "COACH", 240, powerBoost = 5, speedBoost = 4),
        GearItem("gear_guru", "Master Timing Mentor", "टाइमिंग गुरु", "COACH", 320, timingBoost = 6, accuracyBoost = 5)
    )

    fun teamsForTier(tier: CareerTier): List<Team> = when (tier) {
        CareerTier.CLUB_CRICKET,
        CareerTier.UNDER_14,
        CareerTier.UNDER_15,
        CareerTier.UNDER_19,
        CareerTier.STATE_SENIOR,
        CareerTier.RANJI_TROPHY -> domesticTeams
        CareerTier.U19_IPL,
        CareerTier.PREMIER_T20_LEAGUE -> premierT20Teams
        CareerTier.INDIA_A,
        CareerTier.NATIONAL_TEAM -> teams
    }

    fun teamById(id: String): Team =
        (teams + domesticTeams + premierT20Teams).firstOrNull { it.id == id } ?: domesticTeams.first()

    fun stadiumById(id: String): Stadium = stadiums.firstOrNull { it.id == id } ?: stadiums.first()

    fun buildAuctionPool(): List<AuctionPlayer> = listOf(
        // Marquee Tier (₹2.0 Cr base)
        AuctionPlayer("auc_1", "Aarav Kulkarni", PlayerRole.BATSMAN, BowlerStyle.MEDIUM, 94, 2.0f),
        AuctionPlayer("auc_2", "Kabir Malhotra", PlayerRole.BOWLER, BowlerStyle.FAST, 93, 2.0f),
        AuctionPlayer("auc_3", "Vikramaditya Rao", PlayerRole.ALL_ROUNDER, BowlerStyle.FAST, 92, 2.0f),
        AuctionPlayer("auc_4", "Rohan Deshmukh", PlayerRole.BATSMAN, BowlerStyle.SPIN, 91, 2.0f),
        AuctionPlayer("auc_5", "Marcus Reid", PlayerRole.ALL_ROUNDER, BowlerStyle.FAST, 92, 2.0f, isOverseas = true),
        AuctionPlayer("auc_6", "Devansh Nair", PlayerRole.WICKET_KEEPER, BowlerStyle.MEDIUM, 90, 2.0f),
        // Star Indian & Overseas (₹1.5 Cr base)
        AuctionPlayer("auc_7", "Siddharth Menon", PlayerRole.BOWLER, BowlerStyle.SPIN, 89, 1.5f),
        AuctionPlayer("auc_8", "Liam Brooks", PlayerRole.BOWLER, BowlerStyle.FAST, 90, 1.5f, isOverseas = true),
        AuctionPlayer("auc_9", "Pranav Chatterjee", PlayerRole.BATSMAN, BowlerStyle.SPIN, 88, 1.5f),
        AuctionPlayer("auc_10", "Tariq Mahmood", PlayerRole.BOWLER, BowlerStyle.SPIN, 89, 1.5f, isOverseas = true),
        AuctionPlayer("auc_11", "Harshvardhan Gill", PlayerRole.BATSMAN, BowlerStyle.MEDIUM, 87, 1.5f),
        AuctionPlayer("auc_12", "Chris Hartley", PlayerRole.WICKET_KEEPER, BowlerStyle.MEDIUM, 88, 1.5f, isOverseas = true),
        // Capped Domestic & Impact All-Rounders (₹1.0 Cr base)
        AuctionPlayer("auc_13", "Arjun Rathore", PlayerRole.ALL_ROUNDER, BowlerStyle.SPIN, 86, 1.0f),
        AuctionPlayer("auc_14", "Kunal Bhosale", PlayerRole.BOWLER, BowlerStyle.FAST, 85, 1.0f),
        AuctionPlayer("auc_15", "Neeraj Tiwari", PlayerRole.BATSMAN, BowlerStyle.MEDIUM, 84, 1.0f),
        AuctionPlayer("auc_16", "Ben Gallagher", PlayerRole.ALL_ROUNDER, BowlerStyle.MEDIUM, 86, 1.0f, isOverseas = true),
        AuctionPlayer("auc_17", "Yuvraj Shetty", PlayerRole.WICKET_KEEPER, BowlerStyle.MEDIUM, 83, 1.0f),
        AuctionPlayer("auc_18", "Aditya Verma", PlayerRole.BOWLER, BowlerStyle.SPIN, 85, 1.0f),
        // Uncapped Rising Gems (₹0.5 Cr base)
        AuctionPlayer("auc_19", "Ishaan Joshi", PlayerRole.BATSMAN, BowlerStyle.SPIN, 81, 0.5f),
        AuctionPlayer("auc_20", "Manav Kapoor", PlayerRole.BOWLER, BowlerStyle.FAST, 82, 0.5f),
        AuctionPlayer("auc_21", "Samarth Thakur", PlayerRole.ALL_ROUNDER, BowlerStyle.FAST, 80, 0.5f),
        AuctionPlayer("auc_22", "Nikhil Reddy", PlayerRole.BATSMAN, BowlerStyle.MEDIUM, 79, 0.5f),
        AuctionPlayer("auc_23", "Sameer Qureshi", PlayerRole.BOWLER, BowlerStyle.SPIN, 81, 0.5f),
        AuctionPlayer("auc_24", "Daniel Cross", PlayerRole.ALL_ROUNDER, BowlerStyle.FAST, 83, 0.5f, isOverseas = true)
    )

    private fun buildTeam(
        id: String,
        code: String,
        nameEn: String,
        nameHi: String,
        primary: Color,
        secondary: Color,
        accent: Color,
        rating: Int,
        emblem: Int,
        names: List<String>
    ): Team {
        val squad = names.mapIndexed { idx, name ->
            val role = when (idx) {
                0, 1, 2, 3 -> PlayerRole.BATSMAN
                4 -> PlayerRole.WICKET_KEEPER
                5, 6 -> PlayerRole.ALL_ROUNDER
                else -> PlayerRole.BOWLER
            }
            val style = when (idx) {
                7, 8 -> BowlerStyle.FAST
                9 -> BowlerStyle.SPIN
                else -> if (idx % 2 == 0) BowlerStyle.MEDIUM else BowlerStyle.SPIN
            }
            val batBase = when (role) {
                PlayerRole.BATSMAN -> rating + 2 - idx
                PlayerRole.WICKET_KEEPER -> rating - 1
                PlayerRole.ALL_ROUNDER -> rating - 4
                PlayerRole.BOWLER -> rating - 22
            }.coerceIn(48, 96)
            val bowlBase = when (role) {
                PlayerRole.BOWLER -> rating + 2 - (idx - 7)
                PlayerRole.ALL_ROUNDER -> rating - 3
                else -> rating - 28
            }.coerceIn(42, 95)
            Player(
                id = "${id}_p$idx",
                name = name,
                jerseyNumber = listOf(18, 45, 7, 10, 1, 33, 8, 93, 24, 19, 11)[idx],
                role = role,
                bowlerStyle = style,
                batRating = batBase,
                bowlRating = bowlBase,
                fieldRating = (rating - (idx % 6)).coerceIn(60, 94),
                skinTone = skinTones[(idx + emblem) % skinTones.size]
            )
        }
        return Team(id, code, nameEn, nameHi, primary, secondary, accent, rating, emblem, squad)
    }
}
