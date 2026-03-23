package org.example.githelper.actions

import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages
import git4idea.commands.GitCommand
import org.example.githelper.settings.GitHelperSettings

class UndoLastCommitHardAction : BaseGitAction(
    "Hard Undo Last Commit (DISCARD)",
    "git reset --hard HEAD~1"
) {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val settings = GitHelperSettings.getInstance().state

        if (settings.confirmHardReset) {
            val input = Messages.showInputDialog(
                project,
                "THIS WILL PERMANENTLY DELETE ALL CHANGES in the last commit.\n\nType 'DELETE' to confirm:",
                "Hard Reset",
                Messages.getErrorIcon()
            )
            if (input != "DELETE") {
                notify(project).info("Hard reset cancelled.")
                return
            }
        }

        val repo = git(project).getRepository() ?: run {
            notify(project).error("No Git repository found.")
            return
        }

        runInBackground(project, "Hard resetting...") {
            val result = git(project).run(repo, GitCommand.RESET, "--hard", "HEAD~1")
            if (result.success()) notify(project).warn("Last commit discarded permanently.")
            else notify(project).error("Failed: ${result.errorOutputAsJoinedString}")
            repo.update()
        }
    }
}
