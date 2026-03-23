package org.example.githelper.actions

import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages
import git4idea.commands.GitCommand

class UndoLastCommitSoftAction : BaseGitAction(
    "Undo Last Commit (Keep Changes)",
    "git reset --soft HEAD~1"
) {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        if (Messages.showYesNoDialog(
                project,
                "Undo the last commit? All changes will remain staged.",
                "Undo Last Commit", Messages.getQuestionIcon()
            ) != Messages.YES
        ) return

        val repo = git(project).getRepository() ?: run {
            notify(project).error("No Git repository found.")
            return
        }

        runInBackground(project, "Undoing last commit...") {
            val result = git(project).run(repo, GitCommand.RESET, "--soft", "HEAD~1")
            if (result.success()) notify(project).info("Last commit undone. Changes are staged.")
            else notify(project).error("Failed: ${result.errorOutputAsJoinedString}")
            repo.update()
        }
    }
}
