package com.devrhythm

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.project.Project

/**
 * Tools-menu action for opening DevRhythm information.
 * It also asks the IDE to restore/update the widget when possible.
 */
class DevRhythmAboutAction : AnAction(
    "About DevRhythm",
    "Show information about DevRhythm",
    null
) {
    override fun actionPerformed(e: AnActionEvent) {
        val project: Project = e.getData(CommonDataKeys.PROJECT) ?: return
        DevRhythmStatusBarRestorer.tryRestore(project)
        DevRhythmInfoBalloon.show(project, titleText = "About DevRhythm")
    }
}
