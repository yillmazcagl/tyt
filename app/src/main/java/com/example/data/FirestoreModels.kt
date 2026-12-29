package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class DailyProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val completedTaskIds: List<String> = emptyList(),
    val completedCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudySession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "Genel",
    val durationMinutes: Int = 1,
    val durationSeconds: Int = 60,
    val dateKey: String = "",
    val note: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TrialExam(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val dateKey: String = "",
    val examType: String = "",
    val weakTopics: List<String> = emptyList(),
    val turkceCorrect: Int = 0,
    val turkceWrong: Int = 0,
    val matCorrect: Int = 0,
    val matWrong: Int = 0,
    val sosyalCorrect: Int = 0,
    val sosyalWrong: Int = 0,
    val fenCorrect: Int = 0,
    val fenWrong: Int = 0,
    val totalNet: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val turkceNet: Double get() = turkceCorrect - (turkceWrong * 0.25)
    val matNet: Double get() = matCorrect - (matWrong * 0.25)
    val sosyalNet: Double get() = sosyalCorrect - (sosyalWrong * 0.25)
    val fenNet: Double get() = fenCorrect - (fenWrong * 0.25)

    val resolvedExamType: String
        get() {
            if (examType.isNotBlank()) return examType
            val nonZero = buildList {
                if (turkceCorrect + turkceWrong > 0) add("Türkçe")
                if (matCorrect + matWrong > 0) add("Matematik")
                if (sosyalCorrect + sosyalWrong > 0) add("Sosyal")
                if (fenCorrect + fenWrong > 0) add("Fen")
            }
            return if (nonZero.size == 1) nonZero.first() else "Genel"
        }
}

@Keep
@IgnoreExtraProperties
data class SmartNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "Genel",
    val content: String = "",
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TopicProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subjectId: String = "",
    val topicTitle: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
