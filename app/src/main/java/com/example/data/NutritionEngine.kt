package com.example.data

import com.example.model.*
import java.util.Locale
import kotlin.math.roundToInt

object NutritionEngine {

    fun calculateTargets(
        profile: AthleteProfile,
        load: TrainingLoadType,
        delayMinutes: Int
    ): MetabolicTargets {
        val leanMassKg = profile.weightKg * (1.0 - profile.bodyFatPct / 100.0)
        // Katch-McArdle BMR for lean elite athletes
        val bmr = (370.0 + 21.6 * leanMassKg).roundToInt()

        val styleFactor = profile.playingStyle.carbMultiplier
        val surfaceCarbBoost = if (load == TrainingLoadType.MATCH_DAY || load == TrainingLoadType.DOUBLE_SESSION) {
            profile.courtSurface.carbBoost
        } else {
            profile.courtSurface.carbBoost * 0.45
        }

        val carbsGKg = ((load.carbsGKgBase * styleFactor) + surfaceCarbBoost).coerceIn(2.8, 10.2)
        val proteinGKg = load.proteinGKg
        val fatsGKg = load.fatsGKg

        val carbsGrams = (carbsGKg * profile.weightKg).roundToInt()
        val proteinGrams = (proteinGKg * profile.weightKg).roundToInt()
        val fatsGrams = (fatsGKg * profile.weightKg).roundToInt()

        val targetKcal = (carbsGrams * 4) + (proteinGrams * 4) + (fatsGrams * 9)
        val tdee = (bmr + profile.neatKcal + (targetKcal - bmr - profile.neatKcal).coerceAtLeast(350))

        // Thermal & Sweat adjustment
        val tempMultiplier = when {
            profile.ambientTempC >= 30 -> 1.18
            profile.ambientTempC >= 25 -> 1.08
            else -> 1.00
        }
        val sodiumMgPerHour = (profile.sweatProfile.sodiumMgPerLiter * profile.courtSurface.thermalFactor * tempMultiplier * 0.78).roundToInt()
        val fluidMlPerHour = (profile.sweatProfile.fluidLitersPerHour * 1000.0 * profile.courtSurface.thermalFactor * tempMultiplier * 0.85).roundToInt()
        val baseDailyFluid = (profile.weightKg * 0.038) + (if (load == TrainingLoadType.MATCH_DAY || load == TrainingLoadType.DOUBLE_SESSION) 1.6 else 0.9)
        val fluidLitersPerDay = ((baseDailyFluid * tempMultiplier) * 10.0).roundToInt() / 10.0

        val readiness = when (load) {
            TrainingLoadType.MATCH_DAY -> if (delayMinutes > 45) 91 else 96
            TrainingLoadType.DOUBLE_SESSION -> 89
            TrainingLoadType.SINGLE_TECHNICAL -> 92
            TrainingLoadType.REST_ACTIVE_RECOVERY -> 98
            TrainingLoadType.TRAVEL_TOURNAMENT -> 87
        }

        val curve = listOf(
            GlycogenPoint("D-1 AM", 74f),
            GlycogenPoint("D-1 PM", 92f),
            GlycogenPoint("T-4h", 96f, isActivePhase = load == TrainingLoadType.MATCH_DAY),
            GlycogenPoint("T-60m", if (delayMinutes > 0) 93f else 98f),
            GlycogenPoint("3° Set", if (profile.courtSurface == CourtSurface.RED_CLAY) 64f else 71f),
            GlycogenPoint("Post+30", 84f)
        )

        return MetabolicTargets(
            bmrKcal = bmr,
            tdeeKcal = tdee,
            targetKcal = targetKcal,
            carbsGKg = (carbsGKg * 10.0).roundToInt() / 10.0,
            proteinGKg = proteinGKg,
            fatsGKg = fatsGKg,
            carbsGrams = carbsGrams,
            proteinGrams = proteinGrams,
            fatsGrams = fatsGrams,
            sodiumMgPerHour = sodiumMgPerHour,
            fluidLitersPerDay = fluidLitersPerDay,
            fluidMlPerHour = fluidMlPerHour,
            glycogenReadinessPct = readiness,
            fiberCapGrams = profile.giSensitivity.maxFiberMatchDayG,
            glycogenCurve = curve
        )
    }

    fun formatClock(totalMinutesFromMidnight: Int): String {
        val wrapped = ((totalMinutesFromMidnight % 1440) + 1440) % 1440
        val h = wrapped / 60
        val m = wrapped % 60
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    fun computeDelayBridge(profile: AthleteProfile, delayMinutes: Int): DelayBridgeProtocol {
        val matchStartMin = profile.matchHour * 60 + profile.matchMinute
        val effectiveStart = matchStartMin + delayMinutes
        val caffeineMin = effectiveStart - 50
        val bridgeCarbs = when {
            delayMinutes == 0 -> 0
            delayMinutes <= 45 -> 20
            delayMinutes <= 90 -> 35
            else -> 50
        }
        val effectiveClock = formatClock(effectiveStart)
        val caffeineClock = formatClock(caffeineMin)

        val noteIt = when (delayMinutes) {
            0 -> "Finestra ottimale confermata. Assumi la dose di caffeina alle $caffeineClock (T-50m) con 150 ml d'acqua."
            45 -> "Pioggia +45m: sposta la caffeina alle $caffeineClock per evitare il picco prematuro. Micro-ricarica da 20g CHO (1 galletta + miele) per stabilizzare la glicemia."
            90 -> "Pioggia +90m: trattieni la caffeina fino alle $caffeineClock. Inserisci 35g CHO rapidi frazionati (maltodestrine + mezzo gel isotonico) e 250 ml elettroliti."
            else -> "Ritardo +2h: ricalcola finestra pre-match. Micro-spuntino da 50g CHO a basso residuo (riso bianco soffiato + banana matura) e posticipa caffeina alle $caffeineClock."
        }
        val noteEn = when (delayMinutes) {
            0 -> "Optimal window locked. Take caffeine dose at $caffeineClock (T-50m) with 150 ml water."
            45 -> "Rain delay +45m: shift caffeine to $caffeineClock to prevent early peak. Micro top-up: 20g fast carbs (rice cake + honey) to stabilize blood glucose."
            90 -> "Rain delay +90m: hold caffeine until $caffeineClock. Take 35g split carbs (maltodextrin + half isotonic gel) with 250 ml electrolytes."
            else -> "Delay +2h: pre-match window shifted. 50g low-residue carbs (puffed white rice + ripe banana) and delay caffeine to $caffeineClock."
        }

        return DelayBridgeProtocol(
            delayMinutes = delayMinutes,
            effectiveMatchTime = effectiveClock,
            caffeineHoldTime = caffeineClock,
            bridgeCarbGrams = bridgeCarbs,
            bridgeNoteIt = noteIt,
            bridgeNoteEn = noteEn
        )
    }

    fun buildIsotonicFormula(profile: AthleteProfile): IsotonicBottleFormula {
        val flaskVolume = 500
        // 6.5% - 7.5% carbohydrate concentration for optimal SGLT1/GLUT5 gastric emptying
        val concentration = when (profile.giSensitivity) {
            GiSensitivity.HIGH -> 6.0
            GiSensitivity.MODERATE -> 6.8
            GiSensitivity.LOW -> 7.4
        }
        val carbsG = ((flaskVolume * concentration) / 100.0).roundToInt()
        val sodiumMg = (profile.sweatProfile.sodiumMgPerLiter * 0.55).roundToInt()
        val seaSaltGrams = ((sodiumMg / 393.0) * 10.0).roundToInt() / 10.0 // ~393 mg Na per 1g NaCl
        val osmolality = (245 + (carbsG * 1.1) + (sodiumMg * 0.04)).roundToInt()

        val carbSourceIt = if (profile.giSensitivity == GiSensitivity.HIGH) {
            "Ciclodestrine (HBCD) ${carbsG}g · rapporto 1:0.8 glucosio:fruttosio"
        } else {
            "Maltodestrine ${(carbsG * 0.65).roundToInt()}g + Miele d'Acacia ${(carbsG * 0.35).roundToInt()}g"
        }
        val carbSourceEn = if (profile.giSensitivity == GiSensitivity.HIGH) {
            "Cluster Dextrin (HBCD) ${carbsG}g · 1:0.8 glucose:fructose ratio"
        } else {
            "Maltodextrin ${(carbsG * 0.65).roundToInt()}g + Acacia Honey ${(carbsG * 0.35).roundToInt()}g"
        }

        val changeoverIt = "Ogni 2 cambi campo: 150–180 ml borraccia isotonica (${(carbsG * 0.34).roundToInt()}g CHO + ${(sodiumMg * 0.34).roundToInt()}mg Na) + gel da 22g ogni 40 min su ${profile.courtSurface.labelIt}."
        val changeoverEn = "Every 2 changeovers: 150–180 ml isotonic flask (${(carbsG * 0.34).roundToInt()}g CHO + ${(sodiumMg * 0.34).roundToInt()}mg Na) + 22g carb gel every 40 min on ${profile.courtSurface.labelEn}."

        return IsotonicBottleFormula(
            flaskVolumeMl = flaskVolume,
            waterMl = flaskVolume,
            carbsGrams = carbsG,
            carbSourceIt = carbSourceIt,
            carbSourceEn = carbSourceEn,
            sodiumMg = sodiumMg,
            seaSaltGrams = seaSaltGrams,
            osmolalityMOsmKg = osmolality,
            concentrationPct = concentration,
            changeoverStrategyIt = changeoverIt,
            changeoverStrategyEn = changeoverEn
        )
    }

    fun buildDailyPeriodizedMeals(
        profile: AthleteProfile,
        load: TrainingLoadType,
        targets: MetabolicTargets
    ): List<MealPlanItem> {
        val w = profile.weightKg
        val isLowFodmap = profile.giSensitivity != GiSensitivity.LOW

        val bCarbs = (targets.carbsGrams * 0.24).roundToInt()
        val bPro = (targets.proteinGrams * 0.22).roundToInt()
        val bFat = (targets.fatsGrams * 0.25).roundToInt()

        val lCarbs = (targets.carbsGrams * 0.32).roundToInt()
        val lPro = (targets.proteinGrams * 0.30).roundToInt()
        val lFat = (targets.fatsGrams * 0.28).roundToInt()

        val pCarbs = (targets.carbsGrams * 0.20).roundToInt()
        val pPro = (targets.proteinGrams * 0.18).roundToInt()
        val pFat = (targets.fatsGrams * 0.12).roundToInt()

        val dCarbs = (targets.carbsGrams - bCarbs - lCarbs - pCarbs).coerceAtLeast(30)
        val dPro = (targets.proteinGrams - bPro - lPro - pPro).coerceAtLeast(25)
        val dFat = (targets.fatsGrams - bFat - lFat - pFat).coerceAtLeast(10)

        val morningRiceOrOatsIt = if (load == TrainingLoadType.MATCH_DAY || isLowFodmap) {
            "Crema di riso ${(bCarbs * 1.15).roundToInt()}g, albume ${(bPro * 6.5).roundToInt()}ml + 1 uovo intero, miele ${(w * 0.25).roundToInt()}g, mirtilli 60g"
        } else {
            "Fiocchi d'avena senza glutine ${(bCarbs * 1.3).roundToInt()}g, yogurt greco 0% 180g, miele 18g, noci 15g"
        }
        val morningRiceOrOatsEn = if (load == TrainingLoadType.MATCH_DAY || isLowFodmap) {
            "Rice cream ${(bCarbs * 1.15).roundToInt()}g, egg whites ${(bPro * 6.5).roundToInt()}ml + 1 whole egg, honey ${(w * 0.25).roundToInt()}g, blueberries 60g"
        } else {
            "Gluten-free rolled oats ${(bCarbs * 1.3).roundToInt()}g, 0% Greek yogurt 180g, honey 18g, walnuts 15g"
        }

        return listOf(
            MealPlanItem(
                id = "daily_breakfast",
                slotLabelIt = "COLAZIONE METABOLICA",
                slotLabelEn = "METABOLIC BREAKFAST",
                clockTime = "07:30",
                titleIt = if (load == TrainingLoadType.REST_ACTIVE_RECOVERY) "Bowl Proteica & Grassi Nobili" else "Carico Glicogeno Epatico Mattutino",
                titleEn = if (load == TrainingLoadType.REST_ACTIVE_RECOVERY) "Protein & Healthy Lipid Bowl" else "Morning Hepatic Glycogen Load",
                foodsIt = morningRiceOrOatsIt,
                foodsEn = morningRiceOrOatsEn,
                swapTitleIt = "Pancake di Riso & Whey Isolate",
                swapTitleEn = "Rice Flour Pancakes & Whey Isolate",
                swapFoodsIt = "Farina di riso ${(bCarbs * 1.1).roundToInt()}g, Whey Isolate ${(bPro * 1.1).roundToInt()}g, sciroppo d'acero 20g, banana matura 100g",
                swapFoodsEn = "Rice flour ${(bCarbs * 1.1).roundToInt()}g, Whey Isolate ${(bPro * 1.1).roundToInt()}g, maple syrup 20g, ripe banana 100g",
                carbsG = bCarbs,
                proteinG = bPro,
                fatsG = bFat,
                kcal = bCarbs * 4 + bPro * 4 + bFat * 9,
                biochemNoteIt = "Ripristino del glicogeno epatico post-digiuno notturno con minimo impegno gastrico.",
                biochemNoteEn = "Post-overnight fast liver glycogen restoration with minimal gastric residue.",
                isLowFodmapSafe = true
            ),
            MealPlanItem(
                id = "daily_lunch",
                slotLabelIt = "PRANZO DI CARICO",
                slotLabelEn = "PERFORMANCE LUNCH",
                clockTime = "12:15",
                titleIt = "Riso Basmati Bianco & Pollo Magro",
                titleEn = "White Basmati Rice & Lean Poultry",
                foodsIt = "Riso Basmati pesato a crudo ${(lCarbs * 1.25).roundToInt()}g, petto di pollo ai ferri ${(lPro * 4.2).roundToInt()}g, zucchine sbucciate 120g, olio EVO ${(lFat * 0.9).roundToInt()}g",
                foodsEn = "Dry white Basmati rice ${(lCarbs * 1.25).roundToInt()}g, grilled chicken breast ${(lPro * 4.2).roundToInt()}g, peeled zucchini 120g, EVOO ${(lFat * 0.9).roundToInt()}g",
                swapTitleIt = "Patate Dolci & Filetto di Merluzzo",
                swapTitleEn = "Sweet Potatoes & Cod Fillet",
                swapFoodsIt = "Patate dolci pelate ${(lCarbs * 4.5).roundToInt()}g, merluzzo al vapore ${(lPro * 4.8).roundToInt()}g, olio EVO ${(lFat * 0.9).roundToInt()}g, succo di limone",
                swapFoodsEn = "Peeled sweet potatoes ${(lCarbs * 4.5).roundToInt()}g, steamed cod ${(lPro * 4.8).roundToInt()}g, EVOO ${(lFat * 0.9).roundToInt()}g, lemon juice",
                carbsG = lCarbs,
                proteinG = lPro,
                fatsG = lFat,
                kcal = lCarbs * 4 + lPro * 4 + lFat * 9,
                biochemNoteIt = "Amido ad alta digeribilità + leucina biodisponibile per attivazione mTORC1 senza rallentare il transito.",
                biochemNoteEn = "High-digestibility starch + bioavailable leucine for mTORC1 activation with fast gastric clearance.",
                isLowFodmapSafe = true
            ),
            MealPlanItem(
                id = "daily_intra_post",
                slotLabelIt = "FINESTRA PERI-WORKOUT",
                slotLabelEn = "PERI-WORKOUT WINDOW",
                clockTime = "16:30",
                titleIt = "Recovery Shake & Maltodestrine Rapide",
                titleEn = "Recovery Shake & Rapid Maltodextrin",
                foodsIt = "Whey Isolate ${(pPro * 1.25).roundToInt()}g, destrine cicliche / maltodestrine ${pCarbs}g, sale marino iodato 1.2g in 450ml acqua",
                foodsEn = "Whey Isolate ${(pPro * 1.25).roundToInt()}g, cyclic dextrin / maltodextrin ${pCarbs}g, iodized sea salt 1.2g in 450ml water",
                swapTitleIt = "Gallette di Riso, Miele & Bresaola Magra",
                swapTitleEn = "Rice Cakes, Honey & Lean Bresaola",
                swapFoodsIt = "Gallette di riso bianco ${(pCarbs * 1.1).roundToInt()}g, miele millefiori 25g, bresaola punta d'anca ${(pPro * 3.1).roundToInt()}g",
                swapFoodsEn = "White rice cakes ${(pCarbs * 1.1).roundToInt()}g, wildflower honey 25g, lean bresaola ${(pPro * 3.1).roundToInt()}g",
                carbsG = pCarbs,
                proteinG = pPro,
                fatsG = pFat,
                kcal = pCarbs * 4 + pPro * 4 + pFat * 9,
                biochemNoteIt = "Sfrutta la traslocazione GLUT4 insulino-indipendente nei 30 minuti post-campo per massimizzare la risintesi.",
                biochemNoteEn = "Captures insulin-independent GLUT4 translocation within 30 min post-court to maximize glycogen resynthesis.",
                isLowFodmapSafe = true
            ),
            MealPlanItem(
                id = "daily_dinner",
                slotLabelIt = "CENA RIGENERATIVA",
                slotLabelEn = "REGENERATIVE DINNER",
                clockTime = "20:15",
                titleIt = "Salmone Selvaggio / Orata & Riso Venere",
                titleEn = "Wild Salmon / Sea Bream & Black Rice",
                foodsIt = "Filetto di orata o salmone ${(dPro * 4.5).roundToInt()}g, riso jasmine o patate al vapore ${(dCarbs * 1.2).roundToInt()}g, spinacino baby, olio EVO ${(dFat * 0.7).roundToInt()}g",
                foodsEn = "Sea bream or wild salmon ${(dPro * 4.5).roundToInt()}g, jasmine rice or steamed potatoes ${(dCarbs * 1.2).roundToInt()}g, baby spinach, EVOO ${(dFat * 0.7).roundToInt()}g",
                swapTitleIt = "Tagliata di Tacchino & Gnocchi di Patate",
                swapTitleEn = "Turkey Breast & Potato Gnocchi",
                swapFoodsIt = "Fesa di tacchino ${(dPro * 4.2).roundToInt()}g, gnocchi di patate ${(dCarbs * 2.8).roundToInt()}g con filo d'olio EVO e curcuma",
                swapFoodsEn = "Turkey breast ${(dPro * 4.2).roundToInt()}g, potato gnocchi ${(dCarbs * 2.8).roundToInt()}g with EVOO drizzle and turmeric",
                carbsG = dCarbs,
                proteinG = dPro,
                fatsG = dFat,
                kcal = dCarbs * 4 + dPro * 4 + dFat * 9,
                biochemNoteIt = "Apporto di acidi grassi Omega-3 e triptofano serale per ottimizzare il sonno profondo e il recupero tissutale.",
                biochemNoteEn = "Omega-3 fatty acids and evening tryptophan to support deep sleep architecture and tissue repair.",
                isLowFodmapSafe = isLowFodmap
            )
        )
    }

    fun buildMatchTimelineMeals(
        profile: AthleteProfile,
        delayMinutes: Int
    ): List<MealPlanItem> {
        val w = profile.weightKg
        val matchStartMin = profile.matchHour * 60 + profile.matchMinute + delayMinutes
        val lowFiberRule = profile.giSensitivity != GiSensitivity.LOW

        val t4h = formatClock(matchStartMin - 240)
        val t2h = formatClock(matchStartMin - 120)
        val t60m = formatClock(matchStartMin - 60)
        val inMatch = formatClock(matchStartMin)
        val post30 = formatClock(matchStartMin + 135) // avg 2h15m match

        val d1Carbs = (w * 8.2).roundToInt()
        val t4Carbs = (w * 2.2).roundToInt()
        val t4Pro = (w * 0.4).roundToInt()
        val t2Carbs = (w * 1.0).roundToInt()
        val t60Carbs = (w * 0.45).roundToInt()
        val postCarbs = (w * 1.2).roundToInt()
        val postPro = (w * 0.45).roundToInt()

        return listOf(
            MealPlanItem(
                id = "match_d1",
                slotLabelIt = "D-1 SUPERCOMPENSAZIONE",
                slotLabelEn = "D-1 SUPERCOMPENSATION",
                clockTime = "D-1 · 20:00",
                titleIt = "Carbo-Loading Low-Fiber (Saturazione Glicogeno)",
                titleEn = "Low-Fiber Carbo-Loading (Glycogen Saturation)",
                foodsIt = "Target giornaliero ${d1Carbs}g CHO (${String.format(Locale.US, "%.1f", 8.2)} g/kg): cena con pasta bianca o riso arborio ${(w * 2.1).roundToInt()}g, pollo 150g, zero legumi e zero verdure fibrose.",
                foodsEn = "Daily target ${d1Carbs}g CHO (${String.format(Locale.US, "%.1f", 8.2)} g/kg): dinner with white pasta or arborio rice ${(w * 2.1).roundToInt()}g, chicken 150g, zero legumes or fibrous greens.",
                swapTitleIt = "Risotto allo Zafferano & Merluzzo",
                swapTitleEn = "Saffron Risotto & White Cod",
                swapFoodsIt = "Riso Carnaroli ${(w * 2.2).roundToInt()}g con brodo leggero e zafferano, merluzzo 170g, 1 cucchiaio olio EVO a crudo",
                swapFoodsEn = "Carnaroli rice ${(w * 2.2).roundToInt()}g with light broth & saffron, white cod 170g, 1 tbsp raw EVOO",
                carbsG = (w * 2.2).roundToInt(),
                proteinG = 34,
                fatsG = 11,
                kcal = ((w * 2.2).roundToInt() * 4) + (34 * 4) + (11 * 9),
                biochemNoteIt = "Riduzione scorie nelle 18h pre-gara per svuotamento colico leggero e massima idratazione intracellulare (3g H2O/g glicogeno).",
                biochemNoteEn = "18h low-residue protocol for light gut weight and maximal intracellular water storage (3g H2O/g glycogen).",
                isLowFodmapSafe = true,
                stage = MatchTimelineStage.D_MINUS_1
            ),
            MealPlanItem(
                id = "match_t4h",
                slotLabelIt = "T-4H PASTO PRE-MATCH",
                slotLabelEn = "T-4H PRE-MATCH MEAL",
                clockTime = t4h,
                titleIt = "Riso Basmati, Pollo & Sodio Pre-Load",
                titleEn = "White Basmati, Chicken & Sodium Pre-Load",
                foodsIt = "Riso bianco ${(t4Carbs * 1.25).roundToInt()}g, petto di pollo ${(t4Pro * 4.2).roundToInt()}g, sale marino 1.5g, 500 ml acqua elettrolitica.",
                foodsEn = "White rice ${(t4Carbs * 1.25).roundToInt()}g, chicken breast ${(t4Pro * 4.2).roundToInt()}g, sea salt 1.5g, 500 ml electrolyte water.",
                swapTitleIt = "Toast di Pane Bianco, Albume & Marmellata",
                swapTitleEn = "White Toast, Egg Whites & Jam",
                swapFoodsIt = "Pane bianco tostato ${(t4Carbs * 1.7).roundToInt()}g, albume 220ml, confettura di fragole senza semi 40g, prosciutto sgrassato 50g",
                swapFoodsEn = "Toasted white bread ${(t4Carbs * 1.7).roundToInt()}g, egg whites 220ml, seedless strawberry jam 40g, lean ham 50g",
                carbsG = t4Carbs,
                proteinG = t4Pro,
                fatsG = 8,
                kcal = t4Carbs * 4 + t4Pro * 4 + 72,
                biochemNoteIt = "Pasto principale pre-match completato 4h prima per azzerare il flusso ematico splancnico prima del riscaldamento.",
                biochemNoteEn = "Main pre-match meal cleared 4h out so splanchnic blood flow normalizes prior to warm-up.",
                isLowFodmapSafe = true,
                stage = MatchTimelineStage.T_MINUS_4H
            ),
            MealPlanItem(
                id = "match_t2h",
                slotLabelIt = "T-2H TOP-UP LEGGERO",
                slotLabelEn = "T-2H LIGHT TOP-UP",
                clockTime = t2h,
                titleIt = "Banana Matura, Gallette & Miele",
                titleEn = "Ripe Banana, Rice Cakes & Honey",
                foodsIt = if (lowFiberRule) "3 gallette di riso bianco + miele d'acacia 25g + 1/2 banana molto matura + 250 ml acqua" else "1 banana matura + 3 gallette di riso + miele 25g + 300 ml acqua",
                foodsEn = if (lowFiberRule) "3 plain white rice cakes + 25g acacia honey + 1/2 very ripe banana + 250 ml water" else "1 ripe banana + 3 rice cakes + 25g honey + 300 ml water",
                swapTitleIt = "Porridge Rapido di Crema di Riso",
                swapTitleEn = "Quick Rice Cream Porridge",
                swapFoodsIt = "Crema di riso istantanea ${(t2Carbs * 1.1).roundToInt()}g in acqua calda, miele 20g, pizzico di sale",
                swapFoodsEn = "Instant rice cream ${(t2Carbs * 1.1).roundToInt()}g in warm water, honey 20g, pinch of sea salt",
                carbsG = t2Carbs,
                proteinG = 4,
                fatsG = 1,
                kcal = t2Carbs * 4 + 25,
                biochemNoteIt = "Rabbocco epatico a medio-alto IG con scorie quasi nulle per prevenire ipoglicemia reattiva all'ingresso in campo.",
                biochemNoteEn = "Low-residue hepatic refill preventing rebound hypoglycemia upon court entry.",
                isLowFodmapSafe = true,
                stage = MatchTimelineStage.T_MINUS_2H
            ),
            MealPlanItem(
                id = "match_t60m",
                slotLabelIt = "T-60M / T-50M PRIMER",
                slotLabelEn = "T-60M / T-50M PRIMER",
                clockTime = t60m,
                titleIt = "Caffeina ${(w * 3.5).roundToInt()}mg + Iper-Idratazione Sodio",
                titleEn = "Caffeine ${(w * 3.5).roundToInt()}mg + Sodium Hyper-Hydration",
                foodsIt = "Gel isotonico ${t60Carbs}g + Caffeina anidra ${(w * 3.5).roundToInt()}mg (3.5 mg/kg) + 350 ml acqua con 600mg sodio.",
                foodsEn = "Isotonic gel ${t60Carbs}g + Anhydrous caffeine ${(w * 3.5).roundToInt()}mg (3.5 mg/kg) + 350 ml water with 600mg sodium.",
                swapTitleIt = "Doppio Espresso + Dattero / Gel Maltodestrina",
                swapTitleEn = "Double Espresso + Maltodextrin Gel",
                swapFoodsIt = "Doppio espresso (~160mg) + sorso citrullina + gel 30g maltodestrine in 300 ml acqua salata",
                swapFoodsEn = "Double espresso (~160mg) + citrulline + 30g maltodextrin gel in 300 ml salted water",
                carbsG = t60Carbs,
                proteinG = 0,
                fatsG = 0,
                kcal = t60Carbs * 4,
                biochemNoteIt = "Picco plasmatico di caffeina sincronizzato con l'inizio del 1° set; espansione del volume plasmatico pre-sforzo.",
                biochemNoteEn = "Caffeine plasma peak aligned with Set 1 first serve; pre-match plasma volume expansion.",
                isLowFodmapSafe = true,
                stage = MatchTimelineStage.T_MINUS_60M
            ),
            MealPlanItem(
                id = "match_live",
                slotLabelIt = "IN-MATCH · CAMBI CAMPO",
                slotLabelEn = "IN-MATCH · CHANGEOVERS",
                clockTime = inMatch,
                titleIt = "Protocollo Borraccia Isotonica + Gel",
                titleEn = "Isotonic Flask + Gel Protocol",
                foodsIt = "Target 60–75 g/h CHO su ${profile.courtSurface.labelIt}: 170 ml borraccia ogni 2 cambi campo + 1 gel isotonico da 25g ogni 40 min.",
                foodsEn = "Target 60–75 g/h CHO on ${profile.courtSurface.labelEn}: 170 ml flask every 2 changeovers + 1x 25g isotonic gel every 40 min.",
                swapTitleIt = "Borraccia Cluster Dextrin + Banana Morbida",
                swapTitleEn = "Cluster Dextrin Flask + Soft Banana",
                swapFoodsIt = "200 ml mix ciclodestrine 7% ogni 2 cambi campo + 1/2 banana al termine di ogni set",
                swapFoodsEn = "200 ml 7% cluster dextrin mix every 2 changeovers + 1/2 banana at end of each set",
                carbsG = 70,
                proteinG = 0,
                fatsG = 0,
                kcal = 280,
                biochemNoteIt = "Doppio trasportatore SGLT1 + GLUT5 per assorbire fino a 75g/h senza distress gastrico da corsa laterale.",
                biochemNoteEn = "Dual SGLT1 + GLUT5 transport enabling up to 75g/h oxidation without lateral sprint GI distress.",
                isLowFodmapSafe = true,
                stage = MatchTimelineStage.IN_MATCH
            ),
            MealPlanItem(
                id = "match_post",
                slotLabelIt = "POST-MATCH +30M",
                slotLabelEn = "POST-MATCH +30M",
                clockTime = post30,
                titleIt = "Reintegro Rapido 1.2 g/kg CHO + Leucina",
                titleEn = "Rapid Refill 1.2 g/kg CHO + Leucine",
                foodsIt = "Whey Isolate ${postPro}g + Maltodestrine ${postCarbs}g + 5g Creatina + 700ml acqua con 800mg sodio.",
                foodsEn = "Whey Isolate ${postPro}g + Maltodextrin ${postCarbs}g + 5g Creatine + 700ml water with 800mg sodium.",
                swapTitleIt = "Riso Soffiato, Yogurt Greco & Amarene",
                swapTitleEn = "Puffed Rice, Greek Yogurt & Tart Cherry",
                swapFoodsIt = "Succo di amarena Montmorency 250ml, yogurt greco 0% 200g, riso soffiato 70g, miele 30g",
                swapFoodsEn = "Montmorency tart cherry juice 250ml, 0% Greek yogurt 200g, puffed rice 70g, honey 30g",
                carbsG = postCarbs,
                proteinG = postPro,
                fatsG = 2,
                kcal = postCarbs * 4 + postPro * 4 + 18,
                biochemNoteIt = "Ripristina il 150% del fluido perso col sudore e accelera il recupero per il turno successivo del torneo.",
                biochemNoteEn = "Restores 150% of sweat fluid losses and accelerates turn-around for next tournament round.",
                isLowFodmapSafe = true,
                stage = MatchTimelineStage.POST_MATCH
            )
        )
    }

    fun buildSupplementStack(
        profile: AthleteProfile,
        delayMinutes: Int
    ): List<SupplementItem> {
        val w = profile.weightKg
        val effectiveMatchMin = profile.matchHour * 60 + profile.matchMinute + delayMinutes
        val sleepMin = profile.sleepHour * 60 + profile.sleepMinute
        val caffeineMin = effectiveMatchMin - 50
        val caffeineClock = formatClock(caffeineMin)
        val betaClock = formatClock(effectiveMatchMin - 45)
        val citrullineClock = formatClock(effectiveMatchMin - 60)
        val electrolytePreClock = formatClock(effectiveMatchMin - 90)
        val sleepPrepClock = formatClock(sleepMin - 45)

        val adjustedSleepMin = if (sleepMin < caffeineMin) sleepMin + 1440 else sleepMin
        val hoursBeforeSleep = (adjustedSleepMin - caffeineMin) / 60.0
        val caffeineConflictIt = if (hoursBeforeSleep < 8.0) {
            "Allerta Sonno: dose alle $caffeineClock dista solo ${String.format(Locale.US, "%.1f", hoursBeforeSleep)}h dal sonno (${formatClock(sleepMin)}). Riduci a 2 mg/kg o usa risciacquo orale."
        } else null
        val caffeineConflictEn = if (hoursBeforeSleep < 8.0) {
            "Sleep Conflict: $caffeineClock dose is only ${String.format(Locale.US, "%.1f", hoursBeforeSleep)}h before sleep (${formatClock(sleepMin)}). Reduce to 2 mg/kg or use mouth rinse."
        } else null

        val caffeineMg = (w * 3.5).roundToInt()

        return listOf(
            // Daily Foundation
            SupplementItem(
                id = "supp_creatine",
                category = SupplementCategory.DAILY_FOUNDATION,
                nameIt = "Creatina Monoidrato Creapure®",
                nameEn = "Creatine Monohydrate Creapure®",
                dosageText = "5.0 g",
                exactClockTime = "13:00",
                timingRuleIt = "Post-pranzo o nello shake post-campo con carboidrati (captazione Na+/insulina-mediata).",
                timingRuleEn = "Post-lunch or in post-court shake with carbs (insulin/Na+-mediated uptake).",
                certificationBadge = "Informed-Sport · WADA Safe"
            ),
            SupplementItem(
                id = "supp_lysine_eaa",
                category = SupplementCategory.DAILY_FOUNDATION,
                nameIt = "L-Lisina + EAA Complesso",
                nameEn = "L-Lysine + EAA Complex",
                dosageText = "8.0 g",
                exactClockTime = "10:30",
                timingRuleIt = "Lontano dai pasti principali o pre-sessione per sintesi del collagene tendineo.",
                timingRuleEn = "Between meals or pre-session to support tendon collagen synthesis.",
                certificationBadge = "NSF Certified · WADA Safe"
            ),
            SupplementItem(
                id = "supp_omega3",
                category = SupplementCategory.DAILY_FOUNDATION,
                nameIt = "Omega-3 Ultra EPA/DHA (IFOS)",
                nameEn = "Omega-3 Ultra EPA/DHA (IFOS)",
                dosageText = "2.4 g (EPA+DHA)",
                exactClockTime = "20:15",
                timingRuleIt = "Con la cena per assorbimento lipidico ottimale e controllo infiammatorio articolare.",
                timingRuleEn = "With dinner for optimal lipid absorption and joint inflammation modulation.",
                certificationBadge = "Informed-Sport · IFOS 5★"
            ),
            SupplementItem(
                id = "supp_vitd3",
                category = SupplementCategory.DAILY_FOUNDATION,
                nameIt = "Vitamina D3 + K2 (MK-7)",
                nameEn = "Vitamin D3 + K2 (MK-7)",
                dosageText = "4000 UI + 100 mcg",
                exactClockTime = "07:45",
                timingRuleIt = "A colazione con grassi; supporta funzione neuromuscolare e densità ossea.",
                timingRuleEn = "At breakfast with fats; supports neuromuscular output and bone density.",
                certificationBadge = "Informed-Choice · WADA Safe"
            ),
            SupplementItem(
                id = "supp_magnesium",
                category = SupplementCategory.DAILY_FOUNDATION,
                nameIt = "Magnesio Bisglicinato Chelato",
                nameEn = "Magnesium Bisglycinate Chelate",
                dosageText = "350 mg",
                exactClockTime = sleepPrepClock,
                timingRuleIt = "45 min prima dei cicli di sonno (5x90 min) per rilassamento neuromuscolare.",
                timingRuleEn = "45 min before sleep cycles (5x90 min) for neuromuscular relaxation.",
                certificationBadge = "NSF Certified · WADA Safe"
            ),

            // Acute Pre/In-Match
            SupplementItem(
                id = "supp_caffeine",
                category = SupplementCategory.ACUTE_MATCH,
                nameIt = "Caffeina Anidra Farmaceutica",
                nameEn = "Pharmaceutical Anhydrous Caffeine",
                dosageText = "$caffeineMg mg (3.5 mg/kg)",
                exactClockTime = caffeineClock,
                timingRuleIt = "T-50 min prima dell'inizio effettivo del match. Sincronizzato automaticamente con ritardi pioggia.",
                timingRuleEn = "T-50 min before effective match start. Auto-synced with rain delays.",
                certificationBadge = "Informed-Sport · WADA Safe",
                conflictWarningIt = caffeineConflictIt,
                conflictWarningEn = caffeineConflictEn
            ),
            SupplementItem(
                id = "supp_beta_alanine",
                category = SupplementCategory.ACUTE_MATCH,
                nameIt = "Beta-Alanina Carnosyn®",
                nameEn = "Beta-Alanine Carnosyn®",
                dosageText = "3.2 g (sustained-release)",
                exactClockTime = betaClock,
                timingRuleIt = "T-45 min pre-match in compresse a rilascio prolungato per evitare parestesia in campo.",
                timingRuleEn = "T-45 min pre-match sustained-release tabs to buffer H+ without paresthesia.",
                certificationBadge = "NSF Certified · WADA Safe"
            ),
            SupplementItem(
                id = "supp_citrulline",
                category = SupplementCategory.ACUTE_MATCH,
                nameIt = "L-Citrullina Malato (2:1)",
                nameEn = "L-Citrulline Malate (2:1)",
                dosageText = "6.0 g",
                exactClockTime = citrullineClock,
                timingRuleIt = "T-60 min pre-match per vasodilatazione NO-mediata e smaltimento ammoniaca negli scambi lunghi.",
                timingRuleEn = "T-60 min pre-match for NO-mediated vasodilation and ammonia clearance.",
                certificationBadge = "Informed-Sport · WADA Safe",
                conflictWarningIt = if (profile.giSensitivity == GiSensitivity.HIGH) "Sensibilità GI Alta: suddividi in 2 dosi o assumi con 300 ml acqua per evitare acidità." else null,
                conflictWarningEn = if (profile.giSensitivity == GiSensitivity.HIGH) "High GI Sensitivity: split dose or dilute in 300 ml water to prevent gastric acidity." else null
            ),
            SupplementItem(
                id = "supp_electrolytes",
                category = SupplementCategory.ACUTE_MATCH,
                nameIt = "Elettroliti Iper-Sodio Pre-Load",
                nameEn = "Hyper-Sodium Pre-Load Electrolytes",
                dosageText = "${(profile.sweatProfile.sodiumMgPerLiter * 0.85).roundToInt()} mg Na + 200 mg K",
                exactClockTime = electrolytePreClock,
                timingRuleIt = "T-90 min pre-match in 450 ml acqua fresca per pre-espansione plasmatica su ${profile.courtSurface.labelIt}.",
                timingRuleEn = "T-90 min pre-match in 450 ml chilled water for plasma pre-expansion on ${profile.courtSurface.labelEn}.",
                certificationBadge = "Informed-Sport · WADA Safe"
            )
        )
    }
}
