package com.devrhythm

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.StatusBar
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.openapi.wm.StatusBarWidgetFactory

class DevRhythmStatusBarWidgetFactory : StatusBarWidgetFactory {

    override fun getId(): String = DevRhythmStatusBarWidget.WIDGET_ID
    override fun getDisplayName(): String = "DevRhythm Status"

    /**
     * Widget availability control.
     *
     * The old Show / Do-not-show experiment condition has been removed.
     * Keep the widget available even if tracking is temporarily disabled, so
     * users can hide/show it again through the IDE's normal status-bar widget
     * controls and can still click it for DevRhythm information.
     */
    override fun isAvailable(project: Project): Boolean = true

    override fun createWidget(project: Project): StatusBarWidget =
        DevRhythmStatusBarWidget(project)

    override fun disposeWidget(widget: StatusBarWidget) {
        (widget as? DevRhythmStatusBarWidget)?.dispose()
    }

    override fun canBeEnabledOn(statusBar: StatusBar): Boolean = true
}
