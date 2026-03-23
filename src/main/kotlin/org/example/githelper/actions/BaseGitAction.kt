package org.example.githelper.actions

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import org.example.githelper.service.GitCommandService
import org.example.githelper.service.NotificationService

abstract class BaseGitAction : AnAction {

    constructor() : super()
    constructor(text: String, description: String) : super(text, description, null)

    override fun getActionUpdateThread() = ActionUpdateThread.BGT

    protected fun git(project: Project) = GitCommandService.getInstance(project)
    protected fun notify(project: Project) = NotificationService.getInstance(project)

    protected fun runInBackground(project: Project, title: String, action: (ProgressIndicator) -> Unit) {
        ProgressManager.getInstance().run(object : Task.Backgroundable(project, title, true) {
            override fun run(indicator: ProgressIndicator) {
                try {
                    action(indicator)
                } catch (e: Exception) {
                    notify(project).error("Operation failed: ${e.message}")
                }
            }
        })
    }
}
