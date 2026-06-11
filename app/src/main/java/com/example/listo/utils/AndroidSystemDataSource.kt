package com.example.listo.utils

import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import android.provider.CalendarContract
import java.util.Locale

class AndroidSystemDataSource(private val context: Context) {

    /**
     * Executes intent launches based on instructions received from the Gemini agent.
     */
    fun createSystemEvent(type: String, title: String, datetime: String): String {
        return try {
            when (type.uppercase(Locale.ROOT)) {
                "ALARM" -> setAlarm(title, datetime)
                "CALENDAR" -> addCalendarEvent(title, datetime)
                else -> "Error: Unknown event type '$type'. Must be ALARM or CALENDAR."
            }
        } catch (e: Exception) {
            "Error creating system event: ${e.message}"
        }
    }

    // Fires the Alarm Clock system intent
    private fun setAlarm(message: String, timeStr: String): String {
        try {
            val parts = timeStr.split(":")
            val hour = parts[0].toInt()
            val minute = parts[1].toInt()

            val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_MESSAGE, message)
                putExtra(AlarmClock.EXTRA_HOUR, hour)
                putExtra(AlarmClock.EXTRA_MINUTES, minute)
                putExtra(AlarmClock.EXTRA_SKIP_UI, true) // Saves alarm silently without opening UI
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            return "SUCCESS: Alarm set for $timeStr with message '$message'."
        } catch (e: Exception) {
            val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_MESSAGE, message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            return "Opened Alarm UI for '$message'. Note: specify time in HH:mm for automatic setting."
        }
    }

    // Fires the Calendar Contract insertion intent
    private fun addCalendarEvent(title: String, dateTimeStr: String): String {
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return "SUCCESS: Opened Calendar to create event '$title'."
    }
}
