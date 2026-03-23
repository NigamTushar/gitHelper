package org.example.githelper.actions

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages

class AboutAction : AnAction("About Git Helper", "Show plugin info", null) {
    override fun actionPerformed(e: AnActionEvent) {
        Messages.showInfoMessage(
            e.project,
            "Git Helper v2.0.0\n10 advanced Git shortcuts.",
            "About Git Helper"
        )
    }
}
