package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AppLanguage
import com.example.model.AthleteProfile
import com.example.model.AthleteUserDocument
import com.example.model.TrainingLoadType
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AthleteFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeAthleteProfile(userId: String): Flow<AthleteUserDocument?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated user mismatch." }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            AthleteUserDocument::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createAthleteProfile(
        userId: String,
        profile: AthleteProfile,
        trainingLoad: TrainingLoadType,
        language: AppLanguage
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user create." }
            validateProfileBounds(profile)
            val payload = AthleteUserDocument.buildCreatePayload(
                userId = uid,
                profile = profile,
                trainingLoad = trainingLoad,
                language = language
            )
            db.collection("users").document(uid).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(userId: String, profile: AthleteProfile): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user update." }
            validateProfileBounds(profile)
            db.collection("users").document(uid).update(
                mapOf(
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
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePartialFields(userId: String, fields: Map<String, Any>): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user partial update." }
            val payload = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAthleteProfile(userId: String): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user delete." }
            db.collection("users").document(uid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun validateProfileBounds(profile: AthleteProfile) {
        val trimmedName = profile.name.trim()
        val trimmedContext = profile.tournamentContextIt.trim()
        require(trimmedName.length in 2..60) { "Il nome atleta deve avere tra 2 e 60 caratteri." }
        require(trimmedContext.length in 2..100) { "Il contesto torneo/allenamento deve avere tra 2 e 100 caratteri." }
        require(profile.weightKg in 35f..160f) { "Peso fuori intervallo (35-160 kg)." }
        require(profile.heightCm in 130..230) { "Altezza fuori intervallo (130-230 cm)." }
        require(profile.bodyFatPct in 3f..45f) { "Massa grassa fuori intervallo (3-45%)." }
        require(profile.neatKcal in 100..2000) { "NEAT fuori intervallo (100-2000 kcal)." }
        require(profile.ambientTempC in 0..50) { "Temperatura fuori intervallo (0-50°C)." }
    }
}
