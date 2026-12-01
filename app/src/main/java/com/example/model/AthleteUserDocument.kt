package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class AthleteUserDocument(
    val userId: String = "",
    val name: String = "",
    val tournamentContext: String = "",
    val weightKg: Double = 70.0,
    val heightCm: Long = 178L,
    val bodyFatPct: Double = 11.0,
    val neatKcal: Long = 480L,
    val ambientTempC: Long = 24L,
    val playingStyle: String = PlayingStyle.AGGRESSIVE_BASELINER.name,
    val courtSurface: String = CourtSurface.RED_CLAY.name,
    val sweatProfile: String = SweatProfile.MODERATE.name,
    val giSensitivity: String = GiSensitivity.MODERATE.name,
    val matchHour: Long = 15L,
    val matchMinute: Long = 30L,
    val sleepHour: Long = 23L,
    val sleepMinute: Long = 0L,
    val trainingLoad: String = TrainingLoadType.SINGLE_TECHNICAL.name,
    val language: String = AppLanguage.IT.name,
    val delayMinutes: Long = 0L,
    val checkedMealIds: List<String> = emptyList(),
    val swappedMealIds: List<String> = emptyList(),
    val checkedSupplementIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toProfile(): AthleteProfile = AthleteProfile(
        name = name,
        tournamentContextIt = tournamentContext,
        tournamentContextEn = tournamentContext,
        weightKg = weightKg.toFloat().coerceIn(35f, 160f),
        heightCm = heightCm.toInt().coerceIn(130, 230),
        bodyFatPct = bodyFatPct.toFloat().coerceIn(3f, 45f),
        neatKcal = neatKcal.toInt().coerceIn(100, 2000),
        ambientTempC = ambientTempC.toInt().coerceIn(0, 50),
        playingStyle = safeEnum(playingStyle, PlayingStyle.AGGRESSIVE_BASELINER),
        courtSurface = safeEnum(courtSurface, CourtSurface.RED_CLAY),
        sweatProfile = safeEnum(sweatProfile, SweatProfile.MODERATE),
        giSensitivity = safeEnum(giSensitivity, GiSensitivity.MODERATE),
        matchHour = matchHour.toInt().coerceIn(0, 23),
        matchMinute = matchMinute.toInt().coerceIn(0, 59),
        sleepHour = sleepHour.toInt().coerceIn(0, 23),
        sleepMinute = sleepMinute.toInt().coerceIn(0, 59)
    )

    fun resolvedTrainingLoad(): TrainingLoadType =
        safeEnum(trainingLoad, TrainingLoadType.SINGLE_TECHNICAL)

    fun resolvedLanguage(): AppLanguage =
        safeEnum(language, AppLanguage.IT)

    fun resolvedDelayMinutes(): Int =
        delayMinutes.toInt().let { if (it in setOf(0, 45, 90, 120)) it else 0 }

    companion object {
        private inline fun <reified T : Enum<T>> safeEnum(raw: String, fallback: T): T =
            enumValues<T>().firstOrNull { it.name == raw } ?: fallback

        fun buildCreatePayload(
            userId: String,
            profile: AthleteProfile,
            trainingLoad: TrainingLoadType,
            language: AppLanguage
        ): Map<String, Any> = mapOf(
            "userId" to userId,
            "name" to profile.name.trim(),
            "tournamentContext" to profile.tournamentContextIt.trim(),
            "weightKg" to profile.weightKg.toDouble(),
            "heightCm" to profile.heightCm,
            "bodyFatPct" to profile.bodyFatPct.toDouble(),
            "neatKcal" to profile.neatKcal,
            "ambientTempC" to profile.ambientTempC,
            "playingStyle" to profile.playingStyle.name,
            "courtSurface" to profile.courtSurface.name,
            "sweatProfile" to profile.sweatProfile.name,
            "giSensitivity" to profile.giSensitivity.name,
            "matchHour" to profile.matchHour,
            "matchMinute" to profile.matchMinute,
            "sleepHour" to profile.sleepHour,
            "sleepMinute" to profile.sleepMinute,
            "trainingLoad" to trainingLoad.name,
            "language" to language.name,
            "delayMinutes" to 0,
            "checkedMealIds" to emptyList<String>(),
            "swappedMealIds" to emptyList<String>(),
            "checkedSupplementIds" to emptyList<String>(),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}
