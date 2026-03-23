package org.example.githelper.actions

import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ui.Messages
import git4idea.commands.GitCommand
import org.example.githelper.settings.GitHelperSettings

class DeleteMergedBranchesAction : BaseGitAction(
    "Delete All Merged Branches",
    "Clean up local branches that have been merged"
) {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val repo = git(project).getRepository() ?: run {
            notify(project).error("No Git repository found.")
            return
        }

        runInBackground(project, "Finding merged branches...") {
            val merged = git(project).getMergedBranches(repo)
            if (merged.isEmpty()) {
                notify(project).info("No merged branches to delete.")
                return@runInBackground
            }
            ApplicationManager.getApplication().invokeLater {
                val settings = GitHelperSettings.getInstance().state
                if (settings.confirmBranchDelete) {
                    val list = merged.joinToString("\n") { "  - $it" }
                    if (Messages.showYesNoDialog(
                            project,
                            "Delete these merged branches?\n\n$list",
                            "Delete Merged Branches", Messages.getWarningIcon()
                        ) != Messages.YES
                    ) return@invokeLater
                }
                runInBackground(project, "Deleting ${merged.size} branches...") { indicator ->
                    var deleted = 0
                    merged.forEach { branch ->
                        indicator.text = "Deleting $branch..."
                        if (git(project).run(repo, GitCommand.BRANCH, "-d", branch).success()) deleted++
                    }
                    notify(project).info("Deleted $deleted/${merged.size} merged branches.")
                    repo.update()
                }
            }
        }
    }
}
