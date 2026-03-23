package org.example.githelper.actions

import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.vfs.VirtualFile
import git4idea.commands.GitCommand
import git4idea.repo.GitRepository
import org.example.githelper.settings.GitHelperSettings

class RemoveFromLastCommitAction : BaseGitAction(
    "Remove File from Last Commit",
    "Unstage file, amend commit, optionally force push"
) {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE) ?: run {
            notify(project).warn("No file selected. Right-click a file to use this action.")
            return
        }
        val repo = git(project).getRepositoryForFile(file) ?: run {
            notify(project).error("No Git repository found for this file.")
            return
        }
        val relativePath = relativePath(repo.root, file) ?: run {
            notify(project).error("Cannot resolve file path.")
            return
        }

        if (Messages.showYesNoDialog(
                project,
                "Remove '$relativePath' from the last commit?\n\n1. Unstage the file\n2. Amend the commit\n3. Optionally force push",
                "Remove from Last Commit", Messages.getWarningIcon()
            ) != Messages.YES
        ) return

        runInBackground(project, "Removing file from last commit...") { indicator ->
            indicator.text = "Checking history..."
            val isInitial = !git(project).hasParentCommit(repo)

            indicator.text = "Unstaging file..."
            val unstageResult = if (isInitial) {
                git(project).run(repo, GitCommand.RM, "--cached", relativePath)
            } else {
                git(project).run(repo, GitCommand.RESET, "HEAD~1", "--", relativePath)
            }
            if (!unstageResult.success()) {
                notify(project).error("Unstage failed: ${unstageResult.errorOutputAsJoinedString}")
                return@runInBackground
            }

            indicator.text = "Amending commit..."
            val amend = git(project).run(repo, GitCommand.COMMIT, "--amend", "--no-edit", "--allow-empty")
            if (!amend.success()) {
                notify(project).error("Amend failed: ${amend.errorOutputAsJoinedString}")
                return@runInBackground
            }

            notify(project).info("'$relativePath' removed from last commit.")
            repo.update()

            ApplicationManager.getApplication().invokeLater {
                offerForcePush(project, repo)
            }
        }
    }

    private fun offerForcePush(project: com.intellij.openapi.project.Project, repo: GitRepository) {
        val settings = GitHelperSettings.getInstance().state
        if (settings.confirmForcePush) {
            if (Messages.showYesNoDialog(
                    project, "Force push to update remote?",
                    "Force Push?", Messages.getWarningIcon()
                ) != Messages.YES
            ) return
        }
        runInBackground(project, "Force pushing...") {
            val branch = git(project).getCurrentBranch(repo) ?: run {
                notify(project).error("Detached HEAD.")
                return@runInBackground
            }
            val flag = if (settings.useForcePushWithLease) "--force-with-lease" else "--force"
            val result = git(project).run(repo, GitCommand.PUSH, flag, "origin", branch)
            if (result.success()) notify(project).info("Force pushed successfully.")
            else notify(project).error("Push failed: ${result.errorOutputAsJoinedString}")
            repo.update()
        }
    }

    private fun relativePath(root: VirtualFile, file: VirtualFile): String? {
        return if (file.path.startsWith(root.path))
            file.path.removePrefix(root.path).removePrefix("/")
        else null
    }
}
