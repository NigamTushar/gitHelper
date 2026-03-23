package org.example.githelper.actions

import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages
import git4idea.commands.GitCommand
import org.example.githelper.ui.FileSelectionDialog

class PartialStashAction : BaseGitAction(
    "Partial Stash (Selected Files)",
    "Stash only selected modified files"
) {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val repo = git(project).getRepository() ?: run {
            notify(project).error("No Git repository found.")
            return
        }

        val modifiedFiles = git(project).getModifiedFiles(repo)
        if (modifiedFiles.isEmpty()) {
            notify(project).info("No modified files to stash.")
            return
        }

        val dialog = FileSelectionDialog(project, modifiedFiles, "Select Files to Stash")
        if (!dialog.showAndGet()) return

        val selected = dialog.getSelectedFiles()
        if (selected.isEmpty()) {
            notify(project).warn("No files selected.")
            return
        }

        val message = Messages.showInputDialog(
            project, "Stash message (optional):", "Partial Stash",
            Messages.getQuestionIcon(), "", null
        )

        runInBackground(project, "Stashing ${selected.size} files...") {
            val params = mutableListOf("push")
            if (!message.isNullOrBlank()) params.addAll(listOf("-m", message))
            params.add("--")
            params.addAll(selected)
            val result = git(project).run(repo, GitCommand.STASH, *params.toTypedArray())
            if (result.success()) notify(project).info("Stashed ${selected.size} files.")
            else notify(project).error("Stash failed: ${result.errorOutputAsJoinedString}")
            repo.update()
        }
    }
}
