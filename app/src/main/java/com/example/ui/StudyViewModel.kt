package com.example.ui

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.DailyProgress
import com.example.data.SmartNote
import com.example.data.StudyRepository
import com.example.data.StudySession
import com.example.data.TopicProgress
import com.example.data.TrialExam
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

sealed interface StreamState<out T> {
    data object Loading : StreamState<Nothing>
    data class Success<T>(val data: T) : StreamState<T>
    data class Error(val message: String) : StreamState<Nothing>
}

enum class StopwatchMode(
    val label: String,
    val shortLabel: String,
    val targetSeconds: Int
) {
    CHRONO("Kronometre", "Serbest", 0),
    POMODORO_25("Pomodoro 25 dk", "25 dk", 25 * 60),
    BLOCK_50("Blok 50 dk", "50 dk", 50 * 60),
    TYT_EXAM("TYT Deneme 165 dk", "165 dk", 165 * 60)
}

data class StopwatchLap(
    val index: Int,
    val totalMillis: Long,
    val splitMillis: Long
)

data class StopwatchUiState(
    val running: Boolean = false,
    val elapsedMillis: Long = 0L,
    val selectedSubject: String = "Matematik",
    val mode: StopwatchMode = StopwatchMode.CHRONO,
    val laps: List<StopwatchLap> = emptyList(),
    val saving: Boolean = false
) {
    val elapsedSeconds: Int get() = (elapsedMillis / 1000L).toInt()
}

class StudyViewModel(
    private val repository: StudyRepository
) : ViewModel() {

    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private val _selectedDateKey = MutableStateFlow(todayKey())
    val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

    private val _weekOffset = MutableStateFlow(0)
    val weekOffset: StateFlow<Int> = _weekOffset.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _stopwatch = MutableStateFlow(StopwatchUiState())
    val stopwatch: StateFlow<StopwatchUiState> = _stopwatch.asStateFlow()
    private var timerJob: Job? = null

    val dailyProgressState: StateFlow<StreamState<List<DailyProgress>>> =
        repository.observeDailyProgress()
            .toStreamState("Günlük görevler yüklenemedi")

    val studySessionsState: StateFlow<StreamState<List<StudySession>>> =
        repository.observeStudySessions()
            .toStreamState("Çalışma oturumları yüklenemedi")

    val trialExamsState: StateFlow<StreamState<List<TrialExam>>> =
        repository.observeTrialExams()
            .toStreamState("Deneme kayıtları yüklenemedi")

    val smartNotesState: StateFlow<StreamState<List<SmartNote>>> =
        repository.observeSmartNotes()
            .toStreamState("Akıllı defter notları yüklenemedi")

    val topicProgressState: StateFlow<StreamState<List<TopicProgress>>> =
        repository.observeTopicProgress()
            .toStreamState("Konu ilerlemesi yüklenemedi")

    private fun <T> kotlinx.coroutines.flow.Flow<T>.toStreamState(fallbackMsg: String): StateFlow<StreamState<T>> =
        this.map<T, StreamState<T>> { StreamState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(StreamState.Error(rootError.localizedMessage ?: fallbackMsg))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = StreamState.Loading
            )

    fun todayKey(): String = isoFormat.format(Calendar.getInstance().time)

    fun shiftSelectedDate(days: Int) {
        val cal = parseIsoToCalendar(_selectedDateKey.value)
        cal.add(Calendar.DAY_OF_YEAR, days)
        _selectedDateKey.value = isoFormat.format(cal.time)
    }

    fun selectDateKey(dateKey: String) {
        _selectedDateKey.value = dateKey
    }

    fun shiftWeek(deltaWeeks: Int) {
        _weekOffset.value = _weekOffset.value + deltaWeeks
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun toggleDailyTask(dateKey: String, taskId: String) {
        val currentList = (dailyProgressState.value as? StreamState.Success)?.data.orEmpty()
        val existing = currentList.firstOrNull { it.dateKey == dateKey || it.id == dateKey }
        viewModelScope.launch {
            val result = repository.toggleDailyTask(dateKey, taskId, existing)
            result.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Görev güncellenemedi."
            }
        }
    }

    fun setStopwatchSubject(subject: String) {
        _stopwatch.value = _stopwatch.value.copy(selectedSubject = subject)
    }

    fun setStopwatchMode(mode: StopwatchMode) {
        _stopwatch.value = _stopwatch.value.copy(mode = mode)
    }

    fun startTytExamTimer() {
        timerJob?.cancel()
        _stopwatch.value = StopwatchUiState(
            running = true,
            elapsedMillis = 0L,
            selectedSubject = "Genel",
            mode = StopwatchMode.TYT_EXAM,
            laps = emptyList(),
            saving = false
        )
        startTicker()
    }

    fun recordStopwatchLap() {
        val current = _stopwatch.value
        if (current.elapsedMillis <= 0L) return
        val previousTotal = current.laps.firstOrNull()?.totalMillis ?: 0L
        val split = (current.elapsedMillis - previousTotal).coerceAtLeast(0L)
        val newLap = StopwatchLap(
            index = current.laps.size + 1,
            totalMillis = current.elapsedMillis,
            splitMillis = split
        )
        _stopwatch.value = current.copy(laps = listOf(newLap) + current.laps)
    }

    fun toggleStopwatch() {
        val current = _stopwatch.value
        if (current.running) {
            timerJob?.cancel()
            _stopwatch.value = current.copy(running = false)
        } else {
            _stopwatch.value = current.copy(running = true)
            startTicker()
        }
    }

    private fun startTicker() {
        timerJob?.cancel()
        val baseElapsedMillis = _stopwatch.value.elapsedMillis
        val startedRealtime = SystemClock.elapsedRealtime()
        var targetReachedNotified = false
        timerJob = viewModelScope.launch {
            while (true) {
                delay(33L)
                val nowElapsed = baseElapsedMillis + (SystemClock.elapsedRealtime() - startedRealtime)
                val mode = _stopwatch.value.mode
                _stopwatch.value = _stopwatch.value.copy(elapsedMillis = nowElapsed)
                val targetMs = mode.targetSeconds * 1000L
                if (!targetReachedNotified && targetMs > 0L && nowElapsed >= targetMs) {
                    targetReachedNotified = true
                    _snackbarMessage.value = "${mode.label} hedef süresi tamamlandı!"
                }
            }
        }
    }

    fun resetStopwatch() {
        timerJob?.cancel()
        _stopwatch.value = _stopwatch.value.copy(
            running = false,
            elapsedMillis = 0L,
            laps = emptyList()
        )
    }

    fun saveStopwatchSession(note: String? = null) {
        val current = _stopwatch.value
        val totalSeconds = current.elapsedSeconds
        if (totalSeconds <= 0 || current.saving) return
        timerJob?.cancel()
        _stopwatch.value = current.copy(running = false, saving = true)
        viewModelScope.launch {
            val result = repository.addStudySession(
                subject = current.selectedSubject,
                durationSeconds = totalSeconds,
                dateKey = todayKey(),
                note = note
            )
            _stopwatch.value = _stopwatch.value.copy(
                saving = false,
                elapsedMillis = if (result.isSuccess) 0L else current.elapsedMillis,
                laps = if (result.isSuccess) emptyList() else current.laps
            )
            result.onSuccess {
                val mins = (totalSeconds + 59) / 60
                _snackbarMessage.value = "${current.selectedSubject} · $mins dk çalışma oturumu kaydedildi."
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Oturum kaydedilemedi."
            }
        }
    }

    fun logQuickMinutes(subject: String, minutes: Int, note: String? = null) {
        viewModelScope.launch {
            val result = repository.addStudySession(
                subject = subject,
                durationSeconds = minutes * 60,
                dateKey = todayKey(),
                note = note
            )
            result.onSuccess {
                _snackbarMessage.value = "$subject · $minutes dk çalışma eklendi."
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Çalışma eklenemedi."
            }
        }
    }

    fun addTrialExam(
        title: String,
        examType: String = "Genel",
        weakTopics: List<String> = emptyList(),
        turkceCorrect: Int,
        turkceWrong: Int,
        matCorrect: Int,
        matWrong: Int,
        sosyalCorrect: Int,
        sosyalWrong: Int,
        fenCorrect: Int,
        fenWrong: Int,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.addTrialExam(
                title = title,
                dateKey = todayKey(),
                examType = examType,
                weakTopics = weakTopics,
                turkceCorrect = turkceCorrect,
                turkceWrong = turkceWrong,
                matCorrect = matCorrect,
                matWrong = matWrong,
                sosyalCorrect = sosyalCorrect,
                sosyalWrong = sosyalWrong,
                fenCorrect = fenCorrect,
                fenWrong = fenWrong
            )
            result.onSuccess {
                _snackbarMessage.value = "$examType denemesi analize eklendi."
                onComplete()
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Deneme kaydedilemedi."
            }
        }
    }

    fun updateTrialExamWeakTopics(examId: String, weakTopics: List<String>) {
        viewModelScope.launch {
            repository.updateTrialExamWeakTopics(examId, weakTopics).onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Eksik konular güncellenemedi."
            }
        }
    }

    fun deleteTrialExam(examId: String) {
        viewModelScope.launch {
            val result = repository.deleteTrialExam(examId)
            result.onSuccess {
                _snackbarMessage.value = "Deneme kaydı silindi."
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Deneme silinemedi."
            }
        }
    }

    fun addSmartNote(title: String, subject: String, content: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.addSmartNote(title, subject, content)
            result.onSuccess {
                _snackbarMessage.value = "Akıllı deftere kaydedildi."
                onComplete()
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Not kaydedilemedi."
            }
        }
    }

    fun toggleSmartNotePin(note: SmartNote) {
        viewModelScope.launch {
            repository.toggleSmartNotePin(note.id, note.pinned).onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Not güncellenemedi."
            }
        }
    }

    fun deleteSmartNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteSmartNote(noteId).onSuccess {
                _snackbarMessage.value = "Not silindi."
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Not silinemedi."
            }
        }
    }

    fun toggleTopic(subjectId: String, topicIndex: Int, topicTitle: String) {
        val docId = "${subjectId}_topic_${topicIndex}"
        val currentList = (topicProgressState.value as? StreamState.Success)?.data.orEmpty()
        val existing = currentList.firstOrNull { it.id == docId }
        viewModelScope.launch {
            repository.toggleTopicCompletion(docId, subjectId, topicTitle, existing).onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Konu durumu güncellenemedi."
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    companion object {
        fun provideFactory(repository: StudyRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { StudyViewModel(repository) }
        }
    }
}

fun parseIsoToCalendar(dateKey: String): Calendar {
    val cal = Calendar.getInstance()
    val parts = dateKey.split("-")
    if (parts.size == 3) {
        val y = parts[0].toIntOrNull()
        val m = parts[1].toIntOrNull()
        val d = parts[2].toIntOrNull()
        if (y != null && m != null && d != null) {
            cal.set(Calendar.YEAR, y)
            cal.set(Calendar.MONTH, m - 1)
            cal.set(Calendar.DAY_OF_MONTH, d)
        }
    }
    return cal
}

private val TURKISH_MONTHS = arrayOf(
    "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
    "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"
)

private val TURKISH_SHORT_MONTHS = arrayOf(
    "Oca", "Şub", "Mar", "Nis", "May", "Haz",
    "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara"
)

private val TURKISH_DAYS = arrayOf(
    "Pazar", "Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi"
)

fun formatTurkishLongDate(dateKey: String): String {
    val cal = parseIsoToCalendar(dateKey)
    val day = cal.get(Calendar.DAY_OF_MONTH)
    val month = TURKISH_MONTHS[cal.get(Calendar.MONTH)]
    val dow = TURKISH_DAYS[cal.get(Calendar.DAY_OF_WEEK) - 1]
    return "$day $month $dow"
}

fun formatDotDate(dateKey: String): String {
    val cal = parseIsoToCalendar(dateKey)
    val d = cal.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
    val m = (cal.get(Calendar.MONTH) + 1).toString().padStart(2, '0')
    val y = cal.get(Calendar.YEAR)
    return "$d.$m.$y"
}

data class WeekDateInfo(
    val dateKeys: List<String>,
    val rangeLabel: String
)

fun getWeekInfo(weekOffset: Int): WeekDateInfo {
    val cal = Calendar.getInstance()
    cal.firstDayOfWeek = Calendar.MONDAY
    val dow = cal.get(Calendar.DAY_OF_WEEK)
    val daysFromMonday = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
    cal.add(Calendar.DAY_OF_YEAR, -daysFromMonday + weekOffset * 7)

    val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val keys = mutableListOf<String>()
    val startDay = cal.get(Calendar.DAY_OF_MONTH)
    val startMonth = TURKISH_SHORT_MONTHS[cal.get(Calendar.MONTH)]
    for (i in 0 until 7) {
        keys.add(isoFormat.format(cal.time))
        if (i < 6) cal.add(Calendar.DAY_OF_YEAR, 1)
    }
    val endDay = cal.get(Calendar.DAY_OF_MONTH)
    val endMonth = TURKISH_SHORT_MONTHS[cal.get(Calendar.MONTH)]
    val endYear = cal.get(Calendar.YEAR)
    val label = "$startDay $startMonth – $endDay $endMonth $endYear"
    return WeekDateInfo(keys, label)
}
