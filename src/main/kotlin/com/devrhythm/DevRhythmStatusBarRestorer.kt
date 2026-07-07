package com.devrhythm

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.WindowManager

/**
 * Best-effort status-bar widget restore.
 *
 * The supported user-facing way is still the IDE widget menu. This helper keeps
 * DevRhythm friendly by updating the widget if it already exists and attempting
 * to re-enable the hidden widget setting through reflection when available.
 */
object DevRhythmStatusBarRestorer {
    fun tryRestore(project: Project) {
        ApplicationManager.getApplication().invokeLater {
            runCatching {
                WindowManager.getInstance()
                    .getStatusBar(project)
                    ?.updateWidget(DevRhythmStatusBarWidget.WIDGET_ID)
            }

            // Reflection avoids a compile-time dependency on internal status-widget APIs.
            runCatching { restoreViaStatusBarWidgetsManager(project) }
        }
    }

    private fun restoreViaStatusBarWidgetsManager(project: Project) {
        val managerClass = Class.forName("com.intellij.openapi.wm.impl.status.widget.StatusBarWidgetsManager")
        val settingsClass = Class.forName("com.intellij.openapi.wm.impl.status.widget.StatusBarWidgetSettings")

        val manager = managerClass.methods.firstOrNull {
            it.name == "getInstance" && it.parameterTypes.size == 1 && it.parameterTypes[0].isAssignableFrom(Project::class.java)
        }?.invoke(null, project)
            ?: project.getService(managerClass)
            ?: return

        val factory = managerClass.methods.firstOrNull {
            it.name == "findWidgetFactory" && it.parameterTypes.size == 1 && it.parameterTypes[0] == String::class.java
        }?.invoke(manager, DevRhythmStatusBarWidget.WIDGET_ID)
            ?: managerClass.methods.firstOrNull {
                it.name == "findWidgetFactory" && it.parameterTypes.size == 2 && it.parameterTypes[0] == String::class.java
            }?.invoke(manager, DevRhythmStatusBarWidget.WIDGET_ID, true)
            ?: return

        val settings = settingsClass.methods.firstOrNull {
            it.name == "getInstance" && it.parameterTypes.isEmpty()
        }?.invoke(null) ?: return

        settingsClass.methods.firstOrNull {
            it.name == "setEnabled" && it.parameterTypes.size == 2
        }?.invoke(settings, factory, true)

        managerClass.methods.firstOrNull {
            it.name == "updateWidget" && it.parameterTypes.size == 1
        }?.invoke(manager, factory)

        WindowManager.getInstance().getStatusBar(project)?.updateWidget(DevRhythmStatusBarWidget.WIDGET_ID)
    }
}
