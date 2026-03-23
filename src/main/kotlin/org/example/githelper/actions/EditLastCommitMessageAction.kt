package org.example.githelper.actions

import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ui.Messages
import git4idea.commands.GitCommand
import org.example.githelper.settings.GitHelperSettings

class EditLastCommitMessageAction : BaseGitAction(
    "Edit Last Commit Message",
    "Amend commit message and optionally force push"
) {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val repo = git(project).getRepository() ?: run {
            notify(project).error("No Git repository found.")
            return
        }

        runInBackground(project, "Loading commit message...") {
            val logResult = git(project).run(repo, GitCommand.LOG, "-1", "--format=%B")
            val currentMsg = if (logResult.success()) logResult.output.joinToString("\n").trim() else ""

            ApplicationManager.getApplication().invokeLater {
                val newMsg = Messages.showMultilineInputDialog(
                    project, "Edit commit message:", "Edit Last Commit Message",
                    currentMsg, Messages.getQuestionIcon(), null
                ) ?: return@invokeLater

                if (newMsg.isBlank()) {
                    notify(project).warn("Commit message cannot be empty.")
                    return@invokeLater
                }

                runInBackground(project, "Amending commit message...") {
                    val amend = git(project).run(repo, GitCommand.COMMIT, "--amend", "-m", newMsg)
                    if (!amend.success()) {
                        notify(project).error("Amend failed: ${amend.errorOutputAsJoinedString}")
                        return@runInBackground
                    }
                    notify(project).info("Commit message updated.")
                    repo.update()

                    ApplicationManager.getApplication().invokeLater {
                        val settings = GitHelperSettings.getInstance().state
                        if (settings.confirmForcePush) {
                            if (Messages.showYesNoDialog(
                                    project, "Force push to update remote?",
                                    "Force Push?", Messages.getWarningIcon()
                                ) != Messages.YES
                            ) return@invokeLater
                        }
                        runInBackground(project, "Force pushing...") {
                            val branch = git(project).getCurrentBranch(repo) ?: run {
                                notify(project).error("Detached HEAD.")
                                return@runInBackground
                            }
                            val flag = if (settings.useForcePushWithLease) "--force-with-lease" else "--force"
                            val push = git(project).run(repo, GitCommand.PUSH, flag, "origin", branch)
                            if (push.success()) notify(project).info("Force pushed.")
                            else notify(project).error("Push failed: ${push.errorOutputAsJoinedString}")
                            repo.update()
                        }
                    }
                }
            }
        }
    }
}
