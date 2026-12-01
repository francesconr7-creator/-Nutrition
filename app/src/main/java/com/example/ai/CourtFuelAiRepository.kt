package com.example.ai

import com.example.data.NutritionEngine
import com.example.model.*
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

class CourtFuelAiRepository {

    private val model by lazy {
        Firebase.ai.generativeModel(modelName = "gemini-3.8-flash")
    }

    fun streamPerformanceGuidance(
        mode: AiPromptMode,
        profile: AthleteProfile,
        load: TrainingLoadType,
        targets: MetabolicTargets,
        delayMinutes: Int,
        language: AppLanguage,
        customUserQuery: String? = null
    ): Flow<String> = flow {
        val systemPrompt = buildClinicalSystemPrompt(mode, language)
        val contextBlock = buildAthleteContextPayload(profile, load, targets, delayMinutes, language)
        val taskInstruction = when (mode) {
            AiPromptMode.MATCH_D1_PROTOCOL ->
                if (language == AppLanguage.IT) {
                    "Genera il protocollo minuto-per-minuto D-1 e Match Day con grammature esatte, borracce cambio campo e gestione dell'eventuale ritardo."
                } else {
                    "Generate the minute-by-minute D-1 and Match Day protocol with exact food weights, changeover flasks, and delay adjustments."
                }
            AiPromptMode.TRAINING_LOAD_ADJUSTER ->
                if (language == AppLanguage.IT) {
                    "Rimodula istantaneamente i macronutrienti e i pasti odierni in base al carico selezionato, specificando grammature esatte e razionale biochimico."
                } else {
                    "Recalibrate today's macronutrients and meals for the active training load with exact gram weights and biochemical rationale."
                }
            AiPromptMode.SUPPLEMENT_OPTIMIZER ->
                if (language == AppLanguage.IT) {
                    "Ottimizza lo stack cronico vs acuto da gara, calcola gli orari esatti rispetto a match e sonno (cicli da 90 min) e segnala conflitti di assorbimento o riposo."
                } else {
                    "Optimize chronic vs acute match supplement stack, compute exact clock timings relative to match and 90-min sleep cycles, and flag sleep/GI conflicts."
                }
            AiPromptMode.FREE_CONSULTATION ->
                customUserQuery?.takeIf { it.isNotBlank() }
                    ?: if (language == AppLanguage.IT) "Valuta la mia prontezza glicogenica attuale." else "Evaluate my current glycogen readiness."
        }

        val fullPrompt = buildString {
            appendLine(systemPrompt)
            appendLine()
            appendLine("--- TELEMETRIA ATLETA IN TEMPO REALE ---")
            appendLine(contextBlock)
            appendLine()
            appendLine("--- RICHIESTA OPERATIVA ---")
            appendLine(taskInstruction)
            if (!customUserQuery.isNullOrBlank() && mode != AiPromptMode.FREE_CONSULTATION) {
                appendLine("Nota aggiuntiva atleta/coach: $customUserQuery")
            }
        }

        val accumulated = StringBuilder()
        withTimeout(60_000L) {
            model.generateContentStream(content { text(fullPrompt) }).collect { chunk ->
                val chunkText = chunk.text.orEmpty()
                if (chunkText.isNotEmpty()) {
                    accumulated.append(chunkText)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("Empty response returned from Gemini 3.8 Flash.")
        }
    }

    private fun buildClinicalSystemPrompt(mode: AiPromptMode, language: AppLanguage): String {
        val langDirective = if (language == AppLanguage.IT) {
            "Rispondi esclusivamente in italiano tecnico-clinico elegante."
        } else {
            "Respond exclusively in sleek, clinical English sports-science prose."
        }

        val corePrompt = when (mode) {
            AiPromptMode.MATCH_D1_PROTOCOL ->
                "Sei il Head Performance Nutritionist di un team ATP/WTA. Genera un protocollo nutrizionale minuto per minuto per un tennista professionista basato su peso, superficie di gioco, orario del match e sensibilità gastrointestinale. Calcola i carboidrati in g/kg, l'osmolalità delle borracce per i cambi campo (6-8% carboidrati + 500-700mg sodio/L) e riduci scorie e fibre nelle 18 ore precedenti al match. Usa un tono clinico, diretto, orientato alla massima resa atletica, senza consigli generici da dieta commerciale."
            AiPromptMode.TRAINING_LOAD_ADJUSTER ->
                "Analizza il carico di allenamento odierno del tennista (durata, intensità RPE, temperatura esterna, superficie) e rimodula istantaneamente i macronutrienti e i pasti della giornata. Specifica esatte grammature degli alimenti (es. riso basmati, patate dolci, petto di pollo, miele, maltodestrine) e giustifica brevemente ogni scelta in chiave biochimica (risintesi del glicogeno, sintesi proteica miofibrillare, idratazione intracellulare)."
            AiPromptMode.SUPPLEMENT_OPTIMIZER ->
                "Ottimizza lo stack di integratori dell'atleta separando l'integrazione cronica (creatina, lisina, micronutrienti) da quella acuta da gara (caffeina, tamponi, elettroliti). Calcola gli orari esatti in base all'orario del match e del sonno (cicli da 90 min), segnalando eventuali interferenze con il riposo o l'assorbimento gastrico."
            AiPromptMode.FREE_CONSULTATION ->
                "Sei il Head Performance Nutritionist di un team ATP/WTA (Court Fuel Pro). Rispondi con precisione biochimica, grammature esatte in g/kg, dosaggi di sodio e caffeina basati sui dati dell'atleta, tono clinico e diretto."
        }
        return "$corePrompt\n$langDirective"
    }

    private fun buildAthleteContextPayload(
        profile: AthleteProfile,
        load: TrainingLoadType,
        targets: MetabolicTargets,
        delayMinutes: Int,
        language: AppLanguage
    ): String {
        val matchTime = NutritionEngine.formatClock(profile.matchHour * 60 + profile.matchMinute)
        val effectiveMatchTime = NutritionEngine.formatClock(profile.matchHour * 60 + profile.matchMinute + delayMinutes)
        val sleepTime = NutritionEngine.formatClock(profile.sleepHour * 60 + profile.sleepMinute)
        return """
            Atleta: ${profile.name} (${profile.weightKg} kg, ${profile.heightCm} cm, ${profile.bodyFatPct}% BF, BMR ${targets.bmrKcal} kcal, NEAT ${profile.neatKcal} kcal)
            Stile di gioco: ${profile.playingStyle.labelIt}
            Superficie: ${profile.courtSurface.labelIt} | Temperatura: ${profile.ambientTempC}°C
            Profilo Sudorazione: ${profile.sweatProfile.labelIt} (${targets.sodiumMgPerHour} mg Na/h, ${targets.fluidMlPerHour} ml/h)
            Sensibilità GI: ${profile.giSensitivity.labelIt} (max fibre pre-match ${targets.fiberCapGrams}g)
            Carico Giornaliero: ${load.labelIt} (${load.rpeTarget})
            Target Macro Calcolati: ${targets.targetKcal} kcal | CHO ${targets.carbsGrams}g (${targets.carbsGKg} g/kg) | PRO ${targets.proteinGrams}g (${targets.proteinGKg} g/kg) | FAT ${targets.fatsGrams}g (${targets.fatsGKg} g/kg)
            Orario Match Nominale: $matchTime | Ritardo Pioggia: +${delayMinutes} min | Inizio Effettivo: $effectiveMatchTime
            Orario Sonno Target: $sleepTime
            Lingua UI: ${language.name}
        """.trimIndent()
    }
}
