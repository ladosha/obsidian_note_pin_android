package com.vladmas.notepinobsidian

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import java.time.Duration

/**
 * Every 15 minutes, the shortest period Android allows, puts back pins and all-day reminders the system removed
 * and reschedules alarms it dropped, by running [Reminders.refresh]. Phone makers' battery savers sometimes clear an
 * app's notifications or alarms without a trace. Android may run the check later while the phone is idle. It also
 * runs when the app opens and when Obsidian starts or comes back (the plugin's vladmas-note-pin://check link).
 */
object PeriodicCheck {
    private const val JOB_ID = 1
    private val PERIOD: Duration = Duration.ofMinutes(15)

    /** Schedules the check unless it's already scheduled, so the period isn't restarted every time. */
    fun ensureScheduled(context: Context) {
        val jobs = context.getSystemService(JobScheduler::class.java)
        if (jobs.getPendingJob(JOB_ID)?.intervalMillis == PERIOD.toMillis()) return
        val job = JobInfo.Builder(JOB_ID, ComponentName(context, PeriodicCheckService::class.java))
            .setPeriodic(PERIOD.toMillis())
            // Kept across restarts; BOOT_COMPLETED also schedules it again, in case the system drops it.
            .setPersisted(true)
            .build()
        jobs.schedule(job)
    }
}

class PeriodicCheckService : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        Reminders.refresh(this)
        return false
    }

    override fun onStopJob(params: JobParameters) = false
}
