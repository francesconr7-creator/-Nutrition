package com.example.model

enum class AppLanguage { IT, EN }

enum class AppTab(val testTag: String) {
    DASHBOARD("nav_dashboard"),
    MATCH_PROTOCOL("nav_match"),
    SUPPLEMENT_STACK("nav_stack"),
    PROFILE("nav_profile")
}

enum class PlayingStyle(
    val labelIt: String,
    val labelEn: String,
    val carbMultiplier: Double,
    val descIt: String,
    val descEn: String
) {
    AGGRESSIVE_BASELINER(
        labelIt = "Attaccante da Fondo",
        labelEn = "Aggressive Baseliner",
        carbMultiplier = 1.06,
        descIt = "Picchi anaerobici alattacidi + scambi ad alta intensità",
        descEn = "Anaerobic power bursts + high-velocity baseline rallies"
    ),
    COUNTERPUNCHER(
        labelIt = "Regolarista / Grinder",
        labelEn = "Counterpuncher / Grinder",
        carbMultiplier = 1.12,
        descIt = "Elevatissima richiesta glicolitica e resistenza su scambi lunghi",
        descEn = "High glycolytic turnover and extended rally endurance"
    ),
    SERVE_AND_VOLLEY(
        labelIt = "Serve & Volley",
        labelEn = "Serve & Volley",
        carbMultiplier = 1.00,
        descIt = "Esplosività neuromuscolare e recupero rapido tra i punti",
        descEn = "Neuromuscular explosiveness and rapid ATP-PCr recovery"
    )
}

enum class CourtSurface(
    val labelIt: String,
    val labelEn: String,
    val thermalFactor: Double,
    val carbBoost: Double
) {
    RED_CLAY("Terra Rossa", "Red Clay", 1.14, 0.7),
    OUTDOOR_HARD("Cemento Outdoor", "Outdoor Hard", 1.10, 0.4),
    INDOOR_HARD("Cemento Indoor", "Indoor Hard", 1.02, 0.1),
    GRASS("Erba", "Grass", 1.04, 0.0)
}

enum class SweatProfile(
    val labelIt: String,
    val labelEn: String,
    val sodiumMgPerLiter: Int,
    val fluidLitersPerHour: Double
) {
    LOW("Basso Sodio", "Low Sweat", 500, 0.85),
    MODERATE("Moderato", "Moderate", 780, 1.15),
    SALTY("Salty Sweater", "Salty Sweater", 1180, 1.45)
}

enum class GiSensitivity(
    val labelIt: String,
    val labelEn: String,
    val maxFiberMatchDayG: Int
) {
    LOW("Bassa", "Low", 24),
    MODERATE("Moderata", "Moderate", 14),
    HIGH("Alta (Protocollo Low-FODMAP)", "High (Low-FODMAP)", 8)
}

enum class TrainingLoadType(
    val labelIt: String,
    val labelEn: String,
    val shortIt: String,
    val shortEn: String,
    val carbsGKgBase: Double,
    val proteinGKg: Double,
    val fatsGKg: Double,
    val rpeTarget: String,
    val focusIt: String,
    val focusEn: String
) {
    REST_ACTIVE_RECOVERY(
        labelIt = "Giorno di Riposo / Scarico Attivo",
        labelEn = "Rest / Active Recovery",
        shortIt = "Scarico",
        shortEn = "Rest",
        carbsGKgBase = 3.2,
        proteinGKg = 2.0,
        fatsGKg = 1.15,
        rpeTarget = "RPE 2–3",
        focusIt = "Riparazione cellulare, modulazione infiammatoria, basso carico glicemico",
        focusEn = "Cellular repair, inflammation control, controlled glycemic load"
    ),
    SINGLE_TECHNICAL(
        labelIt = "Sessione Singola Tecnica / Tattica",
        labelEn = "Single Technical / Tactical Session",
        shortIt = "Singola",
        shortEn = "Single",
        carbsGKgBase = 5.0,
        proteinGKg = 2.1,
        fatsGKg = 0.95,
        rpeTarget = "RPE 5–6",
        focusIt = "Periodizzazione glucidica mirata intorno alle 2h di campo",
        focusEn = "Targeted carbohydrate periodization around 2h on-court block"
    ),
    DOUBLE_SESSION(
        labelIt = "Doppia Sessione (Tennis + Atletica)",
        labelEn = "Double Session (Tennis + S&C)",
        shortIt = "Doppia",
        shortEn = "Double",
        carbsGKgBase = 7.2,
        proteinGKg = 2.2,
        fatsGKg = 0.85,
        rpeTarget = "RPE 8–9",
        focusIt = "Alto turnover del glicogeno con carboidrati intra-workout e finestra rapida",
        focusEn = "High glycogen turnover with intra-workout carbs and rapid refuel"
    ),
    MATCH_DAY(
        labelIt = "Match Day (Singolare / Doppio)",
        labelEn = "Match Day (Singles / Doubles)",
        shortIt = "Match Day",
        shortEn = "Match Day",
        carbsGKgBase = 8.4,
        proteinGKg = 1.9,
        fatsGKg = 0.70,
        rpeTarget = "RPE 9–10",
        focusIt = "Massima disponibilità di glicogeno epatico e muscolare, zero scorie GI",
        focusEn = "Peak muscle & liver glycogen availability, zero GI residue"
    ),
    TRAVEL_TOURNAMENT(
        labelIt = "Viaggio / Trasferta Torneo",
        labelEn = "Tournament Travel Day",
        shortIt = "Trasferta",
        shortEn = "Travel",
        carbsGKgBase = 4.0,
        proteinGKg = 2.0,
        fatsGKg = 1.00,
        rpeTarget = "RPE 3–4",
        focusIt = "Pasti anti-infiammatori, supporto circadiano e digeribilità in volo",
        focusEn = "Anti-inflammatory meals, circadian alignment & gut-light travel fuel"
    )
}

enum class MatchTimelineStage(
    val code: String,
    val labelIt: String,
    val labelEn: String
) {
    D_MINUS_1("D-1", "D-1 Carbo-Load", "D-1 Carbo-Load"),
    T_MINUS_4H("T-4h", "T-4h Pre-Match", "T-4h Pre-Match"),
    T_MINUS_2H("T-2h", "T-2h Leggero", "T-2h Light Fuel"),
    T_MINUS_60M("T-60m", "T-60m Primer", "T-60m Primer"),
    IN_MATCH("LIVE", "Cambio Campo", "Changeovers"),
    POST_MATCH("POST", "Post +30m", "Post +30m")
}

enum class SupplementCategory {
    DAILY_FOUNDATION,
    ACUTE_MATCH
}

enum class AiPromptMode(val titleIt: String, val titleEn: String) {
    MATCH_D1_PROTOCOL("Protocollo Match & D-1", "Match & D-1 Protocol"),
    TRAINING_LOAD_ADJUSTER("Rimodula Carico Odierno", "Dynamic Load Adjuster"),
    SUPPLEMENT_OPTIMIZER("Stack & Timing WADA", "Stack & WADA Optimizer"),
    FREE_CONSULTATION("Consulenza Diretta", "Direct Nutritionist")
}

data class AthleteProfile(
    val name: String = "",
    val tournamentContextIt: String = "",
    val tournamentContextEn: String = "",
    val weightKg: Float = 72.0f,
    val heightCm: Int = 180,
    val bodyFatPct: Float = 11.0f,
    val neatKcal: Int = 480,
    val ambientTempC: Int = 24,
    val playingStyle: PlayingStyle = PlayingStyle.AGGRESSIVE_BASELINER,
    val courtSurface: CourtSurface = CourtSurface.RED_CLAY,
    val sweatProfile: SweatProfile = SweatProfile.SALTY,
    val giSensitivity: GiSensitivity = GiSensitivity.MODERATE,
    val matchHour: Int = 15,
    val matchMinute: Int = 30,
    val sleepHour: Int = 23,
    val sleepMinute: Int = 0
)

data class GlycogenPoint(
    val label: String,
    val readinessPct: Float,
    val isActivePhase: Boolean = false
)

data class MetabolicTargets(
    val bmrKcal: Int,
    val tdeeKcal: Int,
    val targetKcal: Int,
    val carbsGKg: Double,
    val proteinGKg: Double,
    val fatsGKg: Double,
    val carbsGrams: Int,
    val proteinGrams: Int,
    val fatsGrams: Int,
    val sodiumMgPerHour: Int,
    val fluidLitersPerDay: Double,
    val fluidMlPerHour: Int,
    val glycogenReadinessPct: Int,
    val fiberCapGrams: Int,
    val glycogenCurve: List<GlycogenPoint>
)

data class MealPlanItem(
    val id: String,
    val slotLabelIt: String,
    val slotLabelEn: String,
    val clockTime: String,
    val titleIt: String,
    val titleEn: String,
    val foodsIt: String,
    val foodsEn: String,
    val swapTitleIt: String,
    val swapTitleEn: String,
    val swapFoodsIt: String,
    val swapFoodsEn: String,
    val carbsG: Int,
    val proteinG: Int,
    val fatsG: Int,
    val kcal: Int,
    val biochemNoteIt: String,
    val biochemNoteEn: String,
    val isLowFodmapSafe: Boolean,
    val stage: MatchTimelineStage? = null
)

data class IsotonicBottleFormula(
    val flaskVolumeMl: Int,
    val waterMl: Int,
    val carbsGrams: Int,
    val carbSourceIt: String,
    val carbSourceEn: String,
    val sodiumMg: Int,
    val seaSaltGrams: Double,
    val osmolalityMOsmKg: Int,
    val concentrationPct: Double,
    val changeoverStrategyIt: String,
    val changeoverStrategyEn: String
)

data class DelayBridgeProtocol(
    val delayMinutes: Int,
    val effectiveMatchTime: String,
    val caffeineHoldTime: String,
    val bridgeCarbGrams: Int,
    val bridgeNoteIt: String,
    val bridgeNoteEn: String
)

data class SupplementItem(
    val id: String,
    val category: SupplementCategory,
    val nameIt: String,
    val nameEn: String,
    val dosageText: String,
    val exactClockTime: String,
    val timingRuleIt: String,
    val timingRuleEn: String,
    val certificationBadge: String,
    val conflictWarningIt: String? = null,
    val conflictWarningEn: String? = null
)
