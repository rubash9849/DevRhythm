package com.devrhythm

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.popup.Balloon
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.wm.WindowManager
import com.intellij.ui.JBColor
import com.intellij.ui.awt.RelativePoint
import java.awt.Component
import java.awt.Point
import javax.swing.Box
import javax.swing.BoxLayout
import javax.swing.JLabel
import javax.swing.JPanel

/**
 * Shared DevRhythm information popup.
 * Used by the first-run welcome balloon, the status-bar click, and the Tools menu action.
 */
object DevRhythmInfoBalloon {
    fun show(project: Project, relativeTo: Component? = null, titleText: String = "About DevRhythm"): Boolean {
        return try {
            val anchor = relativeTo ?: WindowManager.getInstance().getFrame(project) ?: return false

            val panel = JPanel().apply {
                layout = BoxLayout(this, BoxLayout.Y_AXIS)
                border = javax.swing.BorderFactory.createEmptyBorder(14, 16, 14, 16)
                isOpaque = false
            }

            val title = JLabel(titleText).apply {
                font = font.deriveFont((font.style or java.awt.Font.BOLD), 18f)
                alignmentX = Component.LEFT_ALIGNMENT
            }
            panel.add(title)
            panel.add(Box.createVerticalStrut(8))

            val body = JLabel(
                "<html>" +
                        "<b>DevRhythm Status Bar</b><br>" +
                        "<span style='color:#2F9E44'>●</span> Green means active. " +
                        "<span style='color:#E03131'>●</span> Red means idle.<br><br>" +
                        "It shows your <b>total active time</b> and your " +
                        "<b>active time in the last 30 minutes</b>.<br><br>" +
                        "Activity is estimated from keystroke and mouse-click timing only. " +
                        "DevRhythm does <b>not</b> record code text, screenshots, file contents, " +
                        "or the keys you typed.<br><br>" +
                        "To hide/show it: right-click the bottom status bar → " +
                        "<b>Status Bar Widgets</b> → <b>DevRhythm Status</b>.<br>" +
                        "If it is hidden, use <b>Tools → DevRhythm → About DevRhythm</b>." +
                        "</html>"
            ).apply {
                font = font.deriveFont(13f)
                alignmentX = Component.LEFT_ALIGNMENT
            }
            panel.add(body)

            val builder = JBPopupFactory.getInstance()
                .createBalloonBuilder(panel)
                .setFillColor(JBColor.PanelBackground)
                .setHideOnClickOutside(true)
                .setHideOnKeyOutside(true)
                .setHideOnAction(true)
                .setHideOnFrameResize(false)
                .setCloseButtonEnabled(true)
                .setAnimationCycle(150)
                .setBorderColor(JBColor(0x7A8CA3, 0x7A8CA3))
                .setBorderInsets(java.awt.Insets(8, 10, 8, 10))

            val balloon: Balloon = builder.createBalloon()
            Disposer.register(project, balloon)

            val point = if (relativeTo != null) {
                RelativePoint(relativeTo, Point(relativeTo.width / 2, 0))
            } else {
                RelativePoint(anchor, Point(anchor.width - 440, anchor.height - 90))
            }

            balloon.show(point, Balloon.Position.above)
            true
        } catch (_: Throwable) {
            false
        }
    }
}
