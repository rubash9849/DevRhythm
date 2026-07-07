package com.devrhythm

import com.intellij.util.messages.Topic

/**
 * Per-second tick broadcast from IdleTracker, used by status-bar widget.
 *
 * Note: isIdle reflects the current inactivity threshold (5 minutes).
 * last30ActiveMs is computed by IdleTracker, not by the UI widget, so it
 * survives status-bar hide/show and widget recreation.
 */
interface DevRhythmEvents {
    companion object {
        val TOPIC: Topic<DevRhythmEvents> =
            Topic.create("DevRhythmEvents", DevRhythmEvents::class.java)
    }

    /**
     * @param totalProjectMs total project time (ms) including CSV history + this session
     * @param totalActiveMs total active time (ms), CSV history + live (only after session is armed)
     * @param last30ActiveMs active time (ms) in the previous 30 minutes, using strict closed-gap logic
     * @param isIdle whether we're currently idle based on the 5-minute inactivity threshold
     */
    fun onTick(totalProjectMs: Long, totalActiveMs: Long, last30ActiveMs: Long, isIdle: Boolean)
}
