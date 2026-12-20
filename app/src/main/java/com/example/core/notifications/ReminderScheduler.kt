package com.example.core.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.core.data.local.AppSettingsEntity
import java.util.Calendar

object ReminderChannels {
    const val CHANNEL_ID = "rescue_12_reminders"
    const val ID_STUDY = 1001
    const val ID_TASKS = 1002
    const val ID_BEDTIME = 1003
    const val EXTRA_ID = "reminder_id"
    const val EXTRA_TITLE = "reminder_title"
    const val EXTRA_BODY = "reminder_body"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "12-Day Rescue Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily study sessions, unfinished tasks, and bedtime reminders"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderChannels.ensureChannel(context)
        val id = intent.getIntExtra(ReminderChannels.EXTRA_ID, ReminderChannels.ID_STUDY)
        val title = intent.getStringExtra(ReminderChannels.EXTRA_TITLE) ?: "12-Day Rescue"
        val body = intent.getStringExtra(ReminderChannels.EXTRA_BODY) ?: "Time to focus."

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            id,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, ReminderChannels.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        try {
            manager.notify(id, notification)
        } catch (_: SecurityException) {
            // Permission not granted on API 33+; fail silently
        }
    }
}

object ReminderScheduler {

    fun syncAll(context: Context, settings: AppSettingsEntity, isArabic: Boolean) {
        ReminderChannels.ensureChannel(context)
        if (settings.notifyStudySessions) {
            scheduleDaily(
                context = context,
                id = ReminderChannels.ID_STUDY,
                hour = settings.studyReminderHour,
                minute = settings.studyReminderMinute,
                title = if (isArabic) "وقت الجلسة الدراسية" else "Study session time",
                body = if (isArabic) "ابدأ جلستك اليومية الآن ضمن تحدي 12 يوماً." else "Start your scheduled focus session now."
            )
        } else {
            cancel(context, ReminderChannels.ID_STUDY)
        }

        if (settings.notifyUnfinishedTasks) {
            scheduleDaily(
                context = context,
                id = ReminderChannels.ID_TASKS,
                hour = settings.tasksReminderHour,
                minute = settings.tasksReminderMinute,
                title = if (isArabic) "تذكير بالمهام المتبقية" else "Unfinished tasks reminder",
                body = if (isArabic) "راجع مهامك غير المكتملة وأعد جدولتها قبل نهاية اليوم." else "Review unfinished tasks before the day ends."
            )
        } else {
            cancel(context, ReminderChannels.ID_TASKS)
        }

        if (settings.notifyBedtime) {
            scheduleDaily(
                context = context,
                id = ReminderChannels.ID_BEDTIME,
                hour = settings.bedtimeHour,
                minute = settings.bedtimeMinute,
                title = if (isArabic) "وقت النوم والاستعداد للغد" else "Bedtime reminder",
                body = if (isArabic) "سجّل يومياتك سريعاً ونم مبكراً لتستيقظ بتركيز." else "Log your quick journal note and rest well."
            )
        } else {
            cancel(context, ReminderChannels.ID_BEDTIME)
        }
    }

    private fun scheduleDaily(
        context: Context,
        id: Int,
        hour: Int,
        minute: Int,
        title: String,
        body: String
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderChannels.EXTRA_ID, id)
            putExtra(ReminderChannels.EXTRA_TITLE, title)
            putExtra(ReminderChannels.EXTRA_BODY, body)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pending
        )
    }

    private fun cancel(context: Context, id: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pending)
    }
}
