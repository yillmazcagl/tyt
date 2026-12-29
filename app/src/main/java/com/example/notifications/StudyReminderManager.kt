package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

data class StudyReminderSlot(
    val requestCode: Int,
    val hour: Int,
    val minute: Int,
    val timeLabel: String,
    val title: String,
    val message: String
)

object StudyReminderManager {

    private const val PREFS_NAME = "yilmaz_tyt_reminders_prefs"
    private const val KEY_ENABLED = "reminders_enabled"

    val dailySlots: List<StudyReminderSlot> = listOf(
        StudyReminderSlot(
            requestCode = 5001,
            hour = 9,
            minute = 30,
            timeLabel = "09:30",
            title = "1. Blok Başlıyor · Paragraf + Problem",
            message = "20 paragraf + 20 problem rutini ile güne enerjik başla!"
        ),
        StudyReminderSlot(
            requestCode = 5002,
            hour = 10,
            minute = 55,
            timeLabel = "10:55",
            title = "2. Blok · Türkçe Zamanı",
            message = "2 saat konu anlatımı ve 30 dk Türkçe soru çözümü seni bekliyor."
        ),
        StudyReminderSlot(
            requestCode = 5003,
            hour = 14,
            minute = 35,
            timeLabel = "14:35",
            title = "3. Blok · Matematik (Video + Soru)",
            message = "Önce kamp videosu, ardından 45 soru çözümü ile netleri yükselt!"
        ),
        StudyReminderSlot(
            requestCode = 5004,
            hour = 17,
            minute = 5,
            timeLabel = "17:05",
            title = "4. Blok · Yoğun Soru Çözümü",
            message = "3 farklı test ve kendi ham sorularınla günü 18:00'de güçlü bitir!"
        )
    )

    fun isEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_ENABLED, false)
    }

    fun setRemindersEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        if (enabled) {
            scheduleAllDailyReminders(context)
        } else {
            cancelAllDailyReminders(context)
        }
    }

    fun scheduleAllDailyReminders(context: Context) {
        StudyReminderReceiver.ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()

        dailySlots.forEach { slot ->
            val triggerCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, slot.hour)
                set(Calendar.MINUTE, slot.minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= now) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            val pendingIntent = buildPendingIntent(context, slot)
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerCal.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        }
    }

    fun cancelAllDailyReminders(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        dailySlots.forEach { slot ->
            alarmManager.cancel(buildPendingIntent(context, slot))
        }
    }

    fun sendTestNotification(context: Context): Boolean {
        return StudyReminderReceiver.postStudyNotification(
            context = context,
            title = "Yılmaz TYT · Bildirimler Aktif",
            message = "Günlük 4 blok çalışma hatırlatıcıların hazır (09:30, 10:55, 14:35, 17:05). Başarılar!",
            notificationId = 5099
        )
    }

    private fun buildPendingIntent(context: Context, slot: StudyReminderSlot): PendingIntent {
        val intent = Intent(context, StudyReminderReceiver::class.java).apply {
            putExtra(StudyReminderReceiver.EXTRA_TITLE, slot.title)
            putExtra(StudyReminderReceiver.EXTRA_MESSAGE, slot.message)
            putExtra(StudyReminderReceiver.EXTRA_NOTIFICATION_ID, slot.requestCode)
        }
        return PendingIntent.getBroadcast(
            context,
            slot.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
