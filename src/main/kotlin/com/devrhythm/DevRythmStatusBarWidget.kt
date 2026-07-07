package com.devrhythm

import com.intellij.openapi.Disposable
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.popup.Balloon
import com.intellij.openapi.wm.CustomStatusBarWidget
import com.intellij.openapi.wm.StatusBar
import com.intellij.util.messages.MessageBusConnection
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.Timer
import kotlin.math.max

/**
 * Status bar widget:
 *  - Shows idle by default before any input.
 *  - Displays total active time and active time in the previous 30 minutes.
 *  - The previous-30-minute value is now computed by IdleTracker, not the widget,
 *    so it survives status-bar hide/show and widget recreation.
 *  - Remains clickable for About/Info.
 */
class DevRhythmStatusBarWidget(private val project: Project) :
    CustomStatusBarWidget, Disposable {

    companion object {
        const val WIDGET_ID: String = "DevRhythmStatusBarWidget"

        // Activity threshold used for blink interval display behavior.
        private const val BREAK_THRESHOLD_MS = 300_000L     // 5 minutes

        // Blinking animation.
        private const val BLINK_DELAY_MS = 500              // 500ms on/off cycle
        private const val BLINK_COUNT_MAX = 10              // 10 blinks total
    }

    private var statusBar: StatusBar? = null
    private var conn: MessageBusConnection? = null
    private val label = JLabel("")
    private var lastText: String = label.text
    private var aboutBalloon: Balloon? = null

    private var lastTotalActiveMs: Long = 0L
    private var last30ActiveMs: Long = 0L
    private var lastIsIdle: Boolean = true

    // Guard timer keeps an explanatory label visible if tracking is disabled.
    private var guardTimer: Timer? = null

    // Blinking state.
    private var idleStartTime: Long? = null
    private var blinkTimer: Timer? = null
    private var blinkCount: Int = 0
    private var isBlinkVisible: Boolean = true
    private var lastBlinkIntervalIndex: Int = 0

    init {
        label.toolTipText = "DevRhythm Status — click for info"
        label.cursor = java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR)
        label.addMouseListener(object : MouseAdapter() {
            override fun mouseClicked(e: MouseEvent) {
                showAboutBalloon()
            }
        })
    }

    override fun ID(): String = WIDGET_ID

    override fun install(statusBar: StatusBar) {
        this.statusBar = statusBar

        conn = project.messageBus.connect(this).also { c ->
            c.subscribe(
                DevRhythmEvents.TOPIC,
                object : DevRhythmEvents {
                    override fun onTick(
                        totalProjectMs: Long,
                        totalActiveMs: Long,
                        last30ActiveMs: Long,
                        isIdle: Boolean
                    ) {
                        // If tracking is disabled, keep the widget visible and clickable
                        // so users can still reopen DevRhythm info / show-hide controls.
                        if (project.getUserData(IdleToolWindowFactory.DISABLED_KEY) == true) {
                            showDisabledLabel()
                            return
                        }

                        this@DevRhythmStatusBarWidget.lastTotalActiveMs = totalActiveMs
                        this@DevRhythmStatusBarWidget.last30ActiveMs = last30ActiveMs.coerceAtLeast(0L)

                        handleIdleStateChange(isIdle)
                        lastIsIdle = isIdle

                        updateLabel()
                    }
                }
            )
        }

        guardTimer = Timer(1000) {
            if (project.getUserData(IdleToolWindowFactory.DISABLED_KEY) == true) {
                showDisabledLabel()
            }
        }.apply { isRepeats = true; start() }
    }

    override fun getComponent(): JComponent = label

    override fun dispose() {
        conn?.disconnect()
        conn = null
        guardTimer?.stop()
        guardTimer = null
        stopBlinking()
        aboutBalloon?.hide()
        aboutBalloon = null
        lastTotalActiveMs = 0L
        last30ActiveMs = 0L
        lastIsIdle = true
    }

    private fun handleIdleStateChange(isIdle: Boolean) {
        val nowMs = System.currentTimeMillis()

        if (isIdle) {
            if (idleStartTime == null) {
                idleStartTime = nowMs
                lastBlinkIntervalIndex = 0
            } else {
                val idleDurationMs = nowMs - idleStartTime!!
                val currentIntervalIndex = (idleDurationMs / BREAK_THRESHOLD_MS).toInt()

                if (currentIntervalIndex > lastBlinkIntervalIndex && currentIntervalIndex > 0) {
                    lastBlinkIntervalIndex = currentIntervalIndex
                    startBlinking()
                }
            }
        } else {
            resetBlinkState()
        }
    }

    private fun startBlinking() {
        stopBlinking()

        blinkCount = 0
        isBlinkVisible = true

        blinkTimer = Timer(BLINK_DELAY_MS) {
            if (blinkCount < BLINK_COUNT_MAX * 2) {
                isBlinkVisible = !isBlinkVisible
                blinkCount++
                updateLabel()
            } else {
                stopBlinking()
                isBlinkVisible = true
                updateLabel()
            }
        }.apply {
            isRepeats = true
            start()
        }
    }

    private fun stopBlinking() {
        blinkTimer?.stop()
        blinkTimer = null
        blinkCount = 0
        isBlinkVisible = true
    }

    private fun resetBlinkState() {
        stopBlinking()
        idleStartTime = null
        lastBlinkIntervalIndex = 0
        isBlinkVisible = true
    }

    private fun showAboutBalloon() {
        DevRhythmStatusBarRestorer.tryRestore(project)
        DevRhythmInfoBalloon.show(project, label, "About DevRhythm")
    }

    private fun showDisabledLabel() {
        resetBlinkState()
        last30ActiveMs = 0L

        val newText = "<html><span style='color:gray'>●</span> DevRhythm disabled — click for info</html>"
        if (newText != lastText) {
            label.text = newText
            lastText = newText
            statusBar?.updateWidget(WIDGET_ID)
        }
    }

    private fun updateLabel() {
        val dot = if (lastIsIdle) {
            if (blinkTimer != null && !isBlinkVisible) {
                "<span style='color:red'>○</span>"
            } else {
                "<span style='color:red'>●</span>"
            }
        } else {
            "<span style='color:green'>●</span>"
        }

        val activeText = formatHmRounded(lastTotalActiveMs)
        val last30Text = "(${formatMinutesRounded((last30ActiveMs / 1000L).toInt())} of last 30 mins)"
        val newText = "<html>$dot Active Time: $activeText $last30Text</html>"

        if (newText != lastText) {
            label.text = newText
            lastText = newText
            statusBar?.updateWidget(WIDGET_ID)
        }
    }

    /**
     * Format total active time (ms) as minutes-only (hours if needed), rounded to nearest minute.
     */
    private fun formatHmRounded(ms: Long): String {
        val totalSec = max(0, (ms / 1000).toInt())
        val roundedMin = (totalSec + 30) / 60
        val h = roundedMin / 60
        val m = roundedMin % 60
        return if (h > 0) String.format("%dh %02dmin", h, m) else String.format("%dmin", m)
    }

    /**
     * Format a seconds count as rounded minutes (and hours if needed).
     */
    private fun formatMinutesRounded(totalSeconds: Int): String {
        if (totalSeconds <= 0) return "0min"
        val roundedMin = (totalSeconds + 30) / 60
        val h = roundedMin / 60
        val m = roundedMin % 60
        return if (h > 0) String.format("%dh %02dmin", h, m) else String.format("%dmin", m)
    }
}
