package org.example.githelper.actions

import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages
import git4idea.commands.GitCommand

class MoveChangesToNewBranchAction : BaseGitAction(
    "Move Changes to New Branch",
    "Create new branch preserving uncommitted changes"
) {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val repo = git(project).getRepository() ?: run {
            notify(project).error("No Git repository found.")
            return
        }

        val branchName = Messages.showInputDialog(
            project, "New branch name:", "Move Changes to New Branch",
            Messages.getQuestionIcon()
        )
        if (branchName.isNullOrBlank()) return
        if (branchName.contains(" ") || branchName.contains("..")) {
            notify(project).warn("Invalid branch name.")
            return
        }

        runInBackground(project, "Creating branch '$branchName'...") {
            val result = git(project).run(repo, GitCommand.CHECKOUT, "-b", branchName)
            if (result.success()) notify(project).info("Switched to new branch '$branchName'. Changes preserved.")
            else notify(project).error("Failed: ${result.errorOutputAsJoinedString}")
            repo.update()
        }
    }
}
