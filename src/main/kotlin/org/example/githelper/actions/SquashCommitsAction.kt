package org.example.githelper.actions

import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages
import git4idea.commands.GitCommand
import org.example.githelper.settings.GitHelperSettings

class SquashCommitsAction : BaseGitAction(
    "Squash Last N Commits",
    "Combine recent commits into one"
) {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val repo = git(project).getRepository() ?: run {
            notify(project).error("No Git repository found.")
            return
        }
        val defaults = GitHelperSettings.getInstance().state

        val countStr = Messages.showInputDialog(
            project,
            "How many recent commits to squash?",
            "Squash Commits",
            Messages.getQuestionIcon(),
            defaults.defaultSquashCount.toString(),
            null
        ) ?: return

        val count = countStr.toIntOrNull()
        if (count == null || count < 2) {
            notify(project).warn("Enter a number >= 2.")
            return
        }

        val commits = git(project).getCommitLog(repo, count)
        if (commits.size < count) {
            notify(project).warn("Only ${commits.size} commits available.")
            return
        }

        val preview = commits.joinToString("\n") { "${it.first} ${it.second}" }
        val message = Messages.showMultilineInputDialog(
            project,
            "These commits will be squashed:\n\n$preview\n\nEnter new commit message:",
            "Squash $count Commits",
            "Squashed $count commits",
            Messages.getQuestionIcon(),
            null
        ) ?: return

        runInBackground(project, "Squashing $count commits...") { indicator ->
            indicator.text = "Resetting..."
            val reset = git(project).run(repo, GitCommand.RESET, "--soft", "HEAD~$count")
            if (!reset.success()) {
                notify(project).error("Reset failed: ${reset.errorOutputAsJoinedString}")
                return@runInBackground
            }
            indicator.text = "Committing..."
            val commit = git(project).run(repo, GitCommand.COMMIT, "-m", message)
            if (commit.success()) notify(project).info("Squashed $count commits successfully.")
            else notify(project).error("Commit failed: ${commit.errorOutputAsJoinedString}")
            repo.update()
        }
    }
}
