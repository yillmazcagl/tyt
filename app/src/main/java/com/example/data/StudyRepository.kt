package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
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
import kotlin.math.roundToInt

class StudyRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Firestore erişimi için Google ile giriş yapılmalıdır.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeDailyProgress(): Flow<List<DailyProgress>> = observeUserSubcollection(
        subcollection = "dailyProgress",
        clazz = DailyProgress::class.java
    )

    fun observeStudySessions(): Flow<List<StudySession>> = observeUserSubcollection(
        subcollection = "studySessions",
        clazz = StudySession::class.java
    )

    fun observeTrialExams(): Flow<List<TrialExam>> = observeUserSubcollection(
        subcollection = "trialExams",
        clazz = TrialExam::class.java
    )

    fun observeSmartNotes(): Flow<List<SmartNote>> = observeUserSubcollection(
        subcollection = "smartNotes",
        clazz = SmartNote::class.java
    )

    fun observeTopicProgress(): Flow<List<TopicProgress>> = observeUserSubcollection(
        subcollection = "topicProgress",
        clazz = TopicProgress::class.java
    )

    private fun <T> observeUserSubcollection(
        subcollection: String,
        clazz: Class<T>
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/$subcollection"
        emitAll(
            userDoc(uid).collection(subcollection)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleDailyTask(
        dateKey: String,
        taskId: String,
        existingProgress: DailyProgress?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/dailyProgress/$dateKey"
        return try {
            val uid = requireUserId()
            require(dateKey.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))) { "Geçersiz tarih formatı" }
            val currentSet = existingProgress?.completedTaskIds?.toMutableSet() ?: mutableSetOf()
            if (currentSet.contains(taskId)) {
                currentSet.remove(taskId)
            } else if (currentSet.size < 30) {
                currentSet.add(taskId)
            }
            val updatedList = currentSet.toList()
            val docRef = userDoc(uid).collection("dailyProgress").document(dateKey)
            docPath = docRef.path

            if (existingProgress == null) {
                val payload = mapOf(
                    "userId" to uid,
                    "dateKey" to dateKey,
                    "completedTaskIds" to updatedList,
                    "completedCount" to updatedList.size,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val payload = mapOf(
                    "completedTaskIds" to updatedList,
                    "completedCount" to updatedList.size,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existingProgress == null) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addStudySession(
        subject: String,
        durationSeconds: Int,
        dateKey: String,
        note: String?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/studySessions"
        return try {
            val uid = requireUserId()
            val cleanSubject = subject.trim().take(60).ifEmpty { "Genel" }
            val safeSeconds = durationSeconds.coerceIn(1, 36000)
            val safeMinutes = ((safeSeconds + 59) / 60).coerceIn(1, 600)
            val docRef = userDoc(uid).collection("studySessions").document()
            docPath = docRef.path

            val rawMap = mutableMapOf<String, Any?>(
                "userId" to uid,
                "subject" to cleanSubject,
                "durationMinutes" to safeMinutes,
                "durationSeconds" to safeSeconds,
                "dateKey" to dateKey,
                "note" to note?.trim()?.take(300)?.takeIf { it.isNotEmpty() },
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(rawMap.filterValues { it != null }).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addTrialExam(
        title: String,
        dateKey: String,
        examType: String = "Genel",
        weakTopics: List<String> = emptyList(),
        turkceCorrect: Int,
        turkceWrong: Int,
        matCorrect: Int,
        matWrong: Int,
        sosyalCorrect: Int,
        sosyalWrong: Int,
        fenCorrect: Int,
        fenWrong: Int
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/trialExams"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(100)
            require(cleanTitle.isNotEmpty()) { "Deneme adı boş olamaz." }
            val cleanType = examType.trim().take(30).ifEmpty { "Genel" }
            val cleanWeakTopics = weakTopics
                .map { it.trim().take(80) }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(40)
            require(turkceCorrect in 0..40 && turkceWrong in 0..40 && turkceCorrect + turkceWrong <= 40) {
                "Türkçe doğru ve yanlış toplamı en fazla 40 olabilir."
            }
            require(matCorrect in 0..40 && matWrong in 0..40 && matCorrect + matWrong <= 40) {
                "Matematik doğru ve yanlış toplamı en fazla 40 olabilir."
            }
            require(sosyalCorrect in 0..20 && sosyalWrong in 0..20 && sosyalCorrect + sosyalWrong <= 20) {
                "Sosyal doğru ve yanlış toplamı en fazla 20 olabilir."
            }
            require(fenCorrect in 0..20 && fenWrong in 0..20 && fenCorrect + fenWrong <= 20) {
                "Fen doğru ve yanlış toplamı en fazla 20 olabilir."
            }

            val rawNet = (turkceCorrect - turkceWrong * 0.25) +
                (matCorrect - matWrong * 0.25) +
                (sosyalCorrect - sosyalWrong * 0.25) +
                (fenCorrect - fenWrong * 0.25)
            val roundedNet = (rawNet * 100.0).roundToInt() / 100.0

            val docRef = userDoc(uid).collection("trialExams").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "dateKey" to dateKey,
                "examType" to cleanType,
                "weakTopics" to cleanWeakTopics,
                "turkceCorrect" to turkceCorrect,
                "turkceWrong" to turkceWrong,
                "matCorrect" to matCorrect,
                "matWrong" to matWrong,
                "sosyalCorrect" to sosyalCorrect,
                "sosyalWrong" to sosyalWrong,
                "fenCorrect" to fenCorrect,
                "fenWrong" to fenWrong,
                "totalNet" to roundedNet,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateTrialExamWeakTopics(
        examId: String,
        weakTopics: List<String>
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/trialExams/$examId"
        return try {
            val uid = requireUserId()
            require(examId.isNotBlank())
            val cleanWeakTopics = weakTopics
                .map { it.trim().take(80) }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(40)
            val docRef = userDoc(uid).collection("trialExams").document(examId)
            docPath = docRef.path
            docRef.update("weakTopics", cleanWeakTopics).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTrialExam(examId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/trialExams/$examId"
        return try {
            val uid = requireUserId()
            require(examId.isNotBlank())
            val docRef = userDoc(uid).collection("trialExams").document(examId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addSmartNote(title: String, subject: String, content: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/smartNotes"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            val cleanSubject = subject.trim().take(60).ifEmpty { "Genel" }
            val cleanContent = content.trim().take(5000)
            require(cleanTitle.isNotEmpty() && cleanContent.isNotEmpty()) { "Not başlığı ve içeriği gerekli." }

            val docRef = userDoc(uid).collection("smartNotes").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "subject" to cleanSubject,
                "content" to cleanContent,
                "pinned" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleSmartNotePin(noteId: String, currentPinned: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/smartNotes/$noteId"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("smartNotes").document(noteId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "pinned" to !currentPinned,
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

    suspend fun deleteSmartNote(noteId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/smartNotes/$noteId"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("smartNotes").document(noteId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleTopicCompletion(
        topicDocId: String,
        subjectId: String,
        topicTitle: String,
        existingTopic: TopicProgress?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/topicProgress/$topicDocId"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("topicProgress").document(topicDocId)
            docPath = docRef.path
            val nextValue = !(existingTopic?.completed ?: false)
            if (existingTopic == null) {
                val payload = mapOf(
                    "userId" to uid,
                    "subjectId" to subjectId.take(40),
                    "topicTitle" to topicTitle.take(120),
                    "completed" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "completed" to nextValue,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existingTopic == null) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
